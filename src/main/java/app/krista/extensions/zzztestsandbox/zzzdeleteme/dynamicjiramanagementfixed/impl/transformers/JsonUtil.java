package app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.impl.transformers;

import app.krista.model.base.FreeForm;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Reusable null-safe JSON accessors shared by every transformer. Jira ids are JSON strings already. */
public final class JsonUtil {

    private static final DateTimeFormatter JIRA_DATE_TIME =
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSZ");
    private static final DateTimeFormatter JIRA_DATE_ONLY = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private JsonUtil() {}

    public static String getStringOrNull(JsonObject j, String k) {
        return (j == null || !j.has(k) || j.get(k).isJsonNull()) ? null : j.get(k).getAsString();
    }

    public static Boolean getBoolOrNull(JsonObject j, String k) {
        return (j == null || !j.has(k) || j.get(k).isJsonNull()) ? null : j.get(k).getAsBoolean();
    }

    public static JsonObject getObjectOrNull(JsonObject j, String k) {
        return (j == null || !j.has(k) || j.get(k).isJsonNull() || !j.get(k).isJsonObject()) ? null : j.getAsJsonObject(k);
    }

    public static JsonArray getArrayOrNull(JsonObject j, String k) {
        return (j == null || !j.has(k) || j.get(k).isJsonNull() || !j.get(k).isJsonArray()) ? null : j.getAsJsonArray(k);
    }

    public static String getNestedString(JsonObject j, String obj, String field) {
        JsonObject nested = getObjectOrNull(j, obj);
        return nested == null ? null : getStringOrNull(nested, field);
    }

    /** ISO-8601 with RFC-822 offset (Jira's "yyyy-MM-dd'T'HH:mm:ss.SSSZZ") -> epoch millis. */
    public static Long getEpochMillisOrNull(JsonObject j, String k) {
        String raw = getStringOrNull(j, k);
        if (raw == null || raw.isBlank()) return null;
        try {
            return OffsetDateTime.parse(raw, JIRA_DATE_TIME).toInstant().toEpochMilli();
        } catch (Exception e) {
            try {
                return java.time.LocalDate.parse(raw, JIRA_DATE_ONLY)
                        .atStartOfDay(java.time.ZoneOffset.UTC).toInstant().toEpochMilli();
            } catch (Exception e2) {
                return null;
            }
        }
    }

    public static List<String> getStringListOrNull(JsonObject j, String k) {
        JsonArray array = getArrayOrNull(j, k);
        if (array == null) return null;
        List<String> out = new ArrayList<>();
        for (JsonElement el : array) {
            if (!el.isJsonNull()) out.add(el.getAsString());
        }
        return out;
    }

    /** Maps an array of {id, name} objects (components, fixVersions) to the inline composite list shape. */
    public static List<Map<String, Object>> getIdNameListOrNull(JsonObject j, String k) {
        JsonArray array = getArrayOrNull(j, k);
        if (array == null) return null;
        List<Map<String, Object>> out = new ArrayList<>();
        for (JsonElement el : array) {
            if (!el.isJsonObject()) continue;
            JsonObject o = el.getAsJsonObject();
            Map<String, Object> entry = new LinkedHashMap<>();
            entry.put("Id", getStringOrNull(o, "id"));
            entry.put("Name", getStringOrNull(o, "name"));
            out.add(entry);
        }
        return out;
    }

    /**
     * Wraps an arbitrary JSON value (object or array) into a FreeForm for genuinely dynamic/caller-
     * defined data (a custom field's default/allowed-value shape varies by Jira field type). Stored
     * under a single "json" key as its compact JSON string — honest and functional without guessing at
     * an unverified nested-FreeForm structuring convention.
     */
    public static FreeForm toFreeForm(JsonElement element) {
        if (element == null || element.isJsonNull()) return null;
        FreeForm freeForm = new FreeForm();
        freeForm.put("json", "Text", element.toString());
        return freeForm;
    }
}
