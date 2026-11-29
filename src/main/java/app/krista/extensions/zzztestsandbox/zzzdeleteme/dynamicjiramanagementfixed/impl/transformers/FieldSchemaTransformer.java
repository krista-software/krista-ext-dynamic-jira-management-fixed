package app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.impl.transformers;

import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.entities.FieldSchema;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.List;

import static app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.impl.transformers.JsonUtil.*;

/**
 * Maps one discovered field definition — from either the create-metadata endpoint (fieldId present on
 * the JSON itself) or the edit-metadata endpoint (fieldId is only known as the map key, passed in) —
 * into a FieldSchema entity.
 */
public final class FieldSchemaTransformer {
    private FieldSchemaTransformer() {}

    public static FieldSchema transform(String fieldId, JsonObject json) {
        if (json == null) return null;
        FieldSchema f = new FieldSchema();
        f.fieldId = fieldId != null ? fieldId : getStringOrNull(json, "fieldId");
        f.fieldName = getStringOrNull(json, "name");
        f.required = getBoolOrNull(json, "required");
        JsonObject schema = getObjectOrNull(json, "schema");
        f.fieldType = schema == null ? null : getStringOrNull(schema, "type");
        f.customFieldType = schema == null ? null : getStringOrNull(schema, "custom");
        f.customField = f.customFieldType != null;
        Boolean hasDefault = getBoolOrNull(json, "hasDefaultValue");
        f.hasDefaultValue = hasDefault != null ? hasDefault : json.has("defaultValue") && !json.get("defaultValue").isJsonNull();
        f.defaultValue = json.has("defaultValue") ? toFreeForm(json.get("defaultValue")) : null;
        f.allowedValues = json.has("allowedValues") ? toFreeForm(json.get("allowedValues")) : null;
        f.description = getStringOrNull(json, "description");
        f.autoCompleteUrl = getStringOrNull(json, "autoCompleteUrl");
        f.operations = getStringListOrNull(json, "operations");
        if (f.operations == null) f.operations = new ArrayList<>();
        return f;
    }

    /** createmeta's "fields"/"values" array — each item carries its own fieldId. */
    public static List<FieldSchema> transformCreateMetaList(com.google.gson.JsonArray values) {
        List<FieldSchema> out = new ArrayList<>();
        if (values == null) return out;
        for (var el : values) {
            if (el.isJsonObject()) {
                FieldSchema f = transform(null, el.getAsJsonObject());
                if (f != null) out.add(f);
            }
        }
        return out;
    }

    /** editmeta's "fields" object — keyed by fieldId, each value is the same per-field shape. */
    public static List<FieldSchema> transformEditMetaMap(JsonObject fieldsByKey) {
        List<FieldSchema> out = new ArrayList<>();
        if (fieldsByKey == null) return out;
        for (var entry : fieldsByKey.entrySet()) {
            if (entry.getValue().isJsonObject()) {
                FieldSchema f = transform(entry.getKey(), entry.getValue().getAsJsonObject());
                if (f != null) out.add(f);
            }
        }
        return out;
    }
}
