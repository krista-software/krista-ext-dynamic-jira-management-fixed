package app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.search.core;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * The single source of truth mapping {@code entity(lower) -> field(lower) -> (jqlField, FieldType)},
 * plus a separate order-by map. Lookups are case-insensitive and return {@code null} for unknown
 * fields — callers MUST skip nulls (an unknown field is not an error; the condition is dropped).
 */
public final class FieldMappingRegistry {

    private final Map<String, Map<String, FieldMapping>> fields = new LinkedHashMap<>();
    private final Map<String, Map<String, String>> orderBy = new LinkedHashMap<>();

    public FieldMappingRegistry register(String entity, String field, String jqlField, FieldType type) {
        fields.computeIfAbsent(key(entity), k -> new LinkedHashMap<>())
                .put(key(field), new FieldMapping(jqlField, type));
        return this;
    }

    public FieldMappingRegistry registerOrderBy(String entity, String field, String jqlField) {
        orderBy.computeIfAbsent(key(entity), k -> new LinkedHashMap<>()).put(key(field), jqlField);
        return this;
    }

    public FieldMapping forEntity(String entity, String field) {
        if (entity == null || field == null) return null;
        Map<String, FieldMapping> m = fields.get(key(entity));
        return m == null ? null : m.get(key(field));
    }

    public String orderByField(String entity, String field) {
        if (entity == null || field == null) return null;
        Map<String, String> m = orderBy.get(key(entity));
        return m == null ? null : m.get(key(field));
    }

    private static String key(String s) {
        return s.toLowerCase(Locale.ROOT);
    }
}
