package app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.impl;

import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.entities.FieldSchema;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;

import java.util.List;
import java.util.Map;

/**
 * Converts a plain string value (as supplied via the "Additional Fields" composite-list input or a
 * named convenience input) into the JSON shape Jira's create/update issue API expects for that field's
 * discovered schema type — Section 5's "convert values into the expected Jira REST API formats" across
 * string/number/date/option/array/user/priority fields, without hardcoding per-project field lists.
 */
public final class JiraFieldValueCoercer {

    private JiraFieldValueCoercer() {}

    public static JsonElement coerce(FieldSchema schema, String rawValue) {
        if (rawValue == null) return null;
        String type = schema != null ? schema.fieldType : null;
        if (type == null) return new JsonPrimitive(rawValue);
        return switch (type) {
            case "number" -> coerceNumber(rawValue);
            case "date", "datetime", "string", "any" -> new JsonPrimitive(rawValue);
            case "option" -> optionRef(rawValue);
            case "priority", "user", "project", "issuetype", "resolution", "status" -> entityRef(rawValue);
            case "array" -> coerceArray(schema, rawValue);
            default -> new JsonPrimitive(rawValue);
        };
    }

    private static JsonElement coerceNumber(String rawValue) {
        try {
            return new JsonPrimitive(Double.parseDouble(rawValue));
        } catch (NumberFormatException e) {
            return new JsonPrimitive(rawValue);
        }
    }

    /** Jira accepts {"id": "..."} or {"value": "..."} for a single-select option; numeric-looking -> id. */
    private static JsonObject optionRef(String rawValue) {
        JsonObject ref = new JsonObject();
        ref.addProperty(isNumeric(rawValue) ? "id" : "value", rawValue);
        return ref;
    }

    /** Jira accepts {"id": "..."} for user/priority/project/issuetype/resolution/status references; falls
     * back to {"name"} / {"accountId"} style keys only the caller's own usage would need — kept generic. */
    private static JsonObject entityRef(String rawValue) {
        JsonObject ref = new JsonObject();
        ref.addProperty(isNumeric(rawValue) ? "id" : "name", rawValue);
        return ref;
    }

    private static JsonArray coerceArray(FieldSchema schema, String rawValue) {
        JsonArray array = new JsonArray();
        boolean itemsLooksLikeText = schema.customFieldType != null && schema.customFieldType.toLowerCase().contains("labels");
        for (String part : rawValue.split(",")) {
            String trimmed = part.trim();
            if (trimmed.isEmpty()) continue;
            array.add(itemsLooksLikeText ? new JsonPrimitive(trimmed) : optionRef(trimmed));
        }
        return array;
    }

    private static boolean isNumeric(String s) {
        if (s == null || s.isEmpty()) return false;
        for (int i = 0; i < s.length(); i++) {
            if (!Character.isDigit(s.charAt(i))) return false;
        }
        return true;
    }

    /** Reads the "Additional Fields" composite-list input ([ { Key: Text, Value: Text } ]) into a plain map. */
    public static Map<String, String> toFlatMap(List<Map<String, Object>> additionalFields) {
        Map<String, String> out = new java.util.LinkedHashMap<>();
        if (additionalFields == null) return out;
        for (Map<String, Object> entry : additionalFields) {
            if (entry == null) continue;
            Object key = entry.get("Key");
            Object value = entry.get("Value");
            if (key != null && value != null) {
                out.put(String.valueOf(key), String.valueOf(value));
            }
        }
        return out;
    }
}
