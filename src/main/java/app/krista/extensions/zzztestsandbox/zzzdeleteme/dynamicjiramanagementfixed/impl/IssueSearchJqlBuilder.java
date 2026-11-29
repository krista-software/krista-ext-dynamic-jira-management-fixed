package app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.impl;

import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.search.JqlFieldMappings;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.search.JqlQueryBuilder;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.search.core.FieldMappingRegistry;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Builds the JQL string for the Search Jira Issues (JQL) catalog request from its structured, named
 * filter inputs — never from raw user-supplied JQL text, so a filter value can never inject extra JQL
 * clauses (every literal goes through {@link JqlQueryBuilder#quote(String)}; ORDER BY field names are
 * restricted to the field-mapping registry, never passed through raw).
 */
public final class IssueSearchJqlBuilder {

    private static final FieldMappingRegistry REGISTRY = JqlFieldMappings.build();

    private IssueSearchJqlBuilder() {}

    public static String build(String projectKey, String issueKey, String status, String reporterAccountId,
                                String assigneeAccountId, String priority, String issueType, List<String> labels,
                                List<String> components, Long createdAfter, Long createdBefore, Long updatedAfter,
                                Long updatedBefore, Long dueDate, String resolution, String textSearch,
                                String sortBy, String sortDirection) {
        List<String> clauses = new ArrayList<>();
        addEquals(clauses, "project", projectKey);
        addEquals(clauses, "key", issueKey);
        addEquals(clauses, "status", status);
        addEquals(clauses, "reporter", reporterAccountId);
        addEquals(clauses, "assignee", assigneeAccountId);
        addEquals(clauses, "priority", priority);
        addEquals(clauses, "issuetype", issueType);
        addIn(clauses, "labels", labels);
        addIn(clauses, "component", components);
        addDateCompare(clauses, "created", ">=", createdAfter);
        addDateCompare(clauses, "created", "<=", createdBefore);
        addDateCompare(clauses, "updated", ">=", updatedAfter);
        addDateCompare(clauses, "updated", "<=", updatedBefore);
        addDateCompare(clauses, "duedate", "=", dueDate);
        addResolution(clauses, resolution);
        if (textSearch != null && !textSearch.isBlank()) {
            clauses.add("text ~ " + JqlQueryBuilder.quote(textSearch.trim()));
        }

        String jql = String.join(" AND ", clauses);
        String orderBy = buildOrderBy(sortBy, sortDirection);
        if (!orderBy.isEmpty()) {
            jql = jql.isEmpty() ? orderBy : jql + " " + orderBy;
        }
        return jql;
    }

    private static void addEquals(List<String> clauses, String field, String value) {
        if (value != null && !value.isBlank()) {
            clauses.add(field + " = " + JqlQueryBuilder.quote(value.trim()));
        }
    }

    private static void addIn(List<String> clauses, String field, List<String> values) {
        if (values == null || values.isEmpty()) return;
        List<String> quoted = values.stream().filter(v -> v != null && !v.isBlank())
                .map(v -> JqlQueryBuilder.quote(v.trim())).toList();
        if (quoted.isEmpty()) return;
        clauses.add(quoted.size() == 1 ? field + " = " + quoted.get(0) : field + " in (" + String.join(", ", quoted) + ")");
    }

    private static void addDateCompare(List<String> clauses, String field, String operator, Long epochMillis) {
        String date = JqlQueryBuilder.toJqlDate(epochMillis);
        if (date != null) {
            clauses.add(field + " " + operator + " " + JqlQueryBuilder.quote(date));
        }
    }

    private static void addResolution(List<String> clauses, String resolution) {
        if (resolution == null || resolution.isBlank()) return;
        if ("unresolved".equalsIgnoreCase(resolution.trim())) {
            clauses.add("resolution = EMPTY");
        } else if ("resolved".equalsIgnoreCase(resolution.trim())) {
            clauses.add("resolution != EMPTY");
        } else {
            clauses.add("resolution = " + JqlQueryBuilder.quote(resolution.trim()));
        }
    }

    private static String buildOrderBy(String sortBy, String sortDirection) {
        if (sortBy == null || sortBy.isBlank()) return "";
        String jqlField = REGISTRY.orderByField(JqlFieldMappings.ISSUE, sortBy.trim());
        if (jqlField == null) return "";
        String direction = sortDirection != null && sortDirection.toLowerCase(Locale.ROOT).startsWith("asc") ? "ASC" : "DESC";
        return "ORDER BY " + jqlField + " " + direction;
    }
}
