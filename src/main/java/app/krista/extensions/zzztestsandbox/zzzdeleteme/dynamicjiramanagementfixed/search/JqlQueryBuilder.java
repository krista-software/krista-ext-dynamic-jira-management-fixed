package app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.search;

import app.krista.extension.executor.QueryClause;
import app.krista.extension.executor.SearchCondition;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.search.core.FieldMapping;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.search.core.FieldMappingRegistry;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.search.core.FieldType;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Translates KME {@link SearchCondition}s (generic entity search) AND the Search Jira Issues (JQL)
 * catalog request's own named filters into JQL clause fragments. One escaping/quoting implementation
 * shared by both callers so injection defense lives in exactly one place.
 *
 * Unknown fields and unsupported operators are skipped and reported in {@link BuildResult#droppedFields()}
 * — search degrades, never throws (per the entity-search-implementation skill's non-negotiable rules).
 */
public final class JqlQueryBuilder {

    private static final DateTimeFormatter JQL_DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd").withZone(ZoneOffset.UTC);

    private final FieldMappingRegistry registry;

    public JqlQueryBuilder(FieldMappingRegistry registry) {
        this.registry = registry;
    }

    public BuildResult build(String entityKey, List<SearchCondition> conditions) {
        List<String> parts = new ArrayList<>();
        List<String> dropped = new ArrayList<>();
        Map<String, List<String>> eqGroups = new LinkedHashMap<>();

        if (conditions != null) {
            for (SearchCondition sc : conditions) {
                if (sc.getOperator() == SearchCondition.Operator.orderby) {
                    continue; // handled by orderBy()
                }
                Object operand = sc.getOperand();
                if (operand == null) continue;
                String value = String.valueOf(operand).trim();
                if (value.isEmpty()) continue;

                FieldMapping m = registry.forEntity(entityKey, sc.getFieldName());
                if (m == null) {
                    dropped.add(sc.getFieldName());
                    continue;
                }
                String clause = clauseFor(m, sc.getOperator(), value, eqGroups);
                if (clause != null) {
                    parts.add(clause);
                } else if (!isGrouped(m, sc.getOperator())) {
                    dropped.add(sc.getFieldName());
                }
            }
        }
        eqGroups.forEach((field, values) -> parts.add(values.size() == 1
                ? field + " = " + quote(values.get(0))
                : field + " in (" + String.join(", ", values.stream().map(JqlQueryBuilder::quote).toList()) + ")"));
        return new BuildResult(String.join(" AND ", parts), List.copyOf(dropped));
    }

    private String clauseFor(FieldMapping m, SearchCondition.Operator op, String value, Map<String, List<String>> eq) {
        String field = m.getJqlField();
        return switch (m.getFieldType()) {
            case TEXT -> switch (op) {
                case equals, contains, startswith, endswith -> field + " ~ " + quote(value);
                default -> null;
            };
            case EXACT, IDENTITY -> switch (op) {
                case equals -> {
                    eq.computeIfAbsent(field, k -> new ArrayList<>()).add(value);
                    yield null; // emitted as a grouped IN(...) / = afterward
                }
                default -> null;
            };
            case COMPARABLE -> isNumeric(value) ? field + " = " + value : null;
            case DATE -> {
                String date = toJqlDate(value);
                if (date == null) yield null; // non-numeric epoch -> drop (injection defense)
                yield switch (op) {
                    case gt, gte, equals -> field + " >= " + quote(date);
                    case lt, lte -> field + " <= " + quote(date);
                    default -> null;
                };
            }
        };
    }

    private boolean isGrouped(FieldMapping m, SearchCondition.Operator op) {
        return (m.getFieldType() == FieldType.EXACT || m.getFieldType() == FieldType.IDENTITY)
                && op == SearchCondition.Operator.equals;
    }

    /** Maps an orderby QueryClause to a JQL "ORDER BY field ASC|DESC" fragment, or "" if unsortable. */
    public String orderBy(String entityKey, List<QueryClause> clauses) {
        if (clauses == null) return "";
        for (QueryClause qc : clauses) {
            if (qc.getOperator() != QueryClause.Operator.orderby) continue;
            String field = registry.orderByField(entityKey, qc.getFieldName());
            if (field == null) continue;
            return "ORDER BY " + field + " " + direction(qc.getOperand());
        }
        return "";
    }

    private static String direction(Object operand) {
        String d = operand == null ? "" : String.valueOf(operand).trim().toLowerCase(Locale.ROOT);
        return d.startsWith("asc") ? "ASC" : "DESC";
    }

    private static boolean isNumeric(String v) {
        try {
            Double.parseDouble(v);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /** Krista @Field.Date operands arrive as epoch millis (possibly "1.7E12"); JQL wants a quoted date literal. */
    public static String toJqlDate(String epochMillisValue) {
        try {
            long millis = (long) Double.parseDouble(epochMillisValue);
            return JQL_DATE.format(Instant.ofEpochMilli(millis));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static String toJqlDate(Long epochMillis) {
        if (epochMillis == null) return null;
        return JQL_DATE.format(Instant.ofEpochMilli(epochMillis));
    }

    /** JQL string-literal quoting: backslash and embedded double-quotes escaped — the injection defense. */
    public static String quote(String value) {
        String escaped = value.replace("\\", "\\\\").replace("\"", "\\\"");
        return "\"" + escaped + "\"";
    }

    public record BuildResult(String jql, List<String> droppedFields) {
    }
}
