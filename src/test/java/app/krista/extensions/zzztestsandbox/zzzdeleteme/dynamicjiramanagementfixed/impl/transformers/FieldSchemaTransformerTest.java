package app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.impl.transformers;

import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.entities.FieldSchema;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FieldSchemaTransformerTest {

    @Test
    void transform_marksRequiredExactlyAsCreatemetaReports() {
        String json = """
            {"required":true,"schema":{"type":"string","system":"summary"},"name":"Summary",
             "fieldId":"summary","hasDefaultValue":false,"operations":["set"]}
            """;
        FieldSchema schema = FieldSchemaTransformer.transform(null, JsonParser.parseString(json).getAsJsonObject());
        assertEquals("summary", schema.fieldId);
        assertTrue(schema.required);
        assertEquals("string", schema.fieldType);
        assertFalse(schema.customField);
    }

    @Test
    void transform_normalizesCustomFieldType() {
        String json = """
            {"required":false,"schema":{"type":"option","custom":"com.atlassian.jira.plugin.system.customfieldtypes:select","customId":10011},
             "name":"Environment","hasDefaultValue":false}
            """;
        FieldSchema schema = FieldSchemaTransformer.transform("customfield_10011", JsonParser.parseString(json).getAsJsonObject());
        assertEquals("customfield_10011", schema.fieldId);
        assertEquals("option", schema.fieldType);
        assertTrue(schema.customField);
        assertEquals("com.atlassian.jira.plugin.system.customfieldtypes:select", schema.customFieldType);
    }

    @Test
    void transform_fillsAllowedValuesFromInlineArray() {
        String json = """
            {"required":true,"schema":{"type":"option"},"name":"Environment",
             "allowedValues":[{"id":"1","value":"Production"},{"id":"2","value":"Staging"}]}
            """;
        FieldSchema schema = FieldSchemaTransformer.transform("customfield_10020", JsonParser.parseString(json).getAsJsonObject());
        assertNotNull(schema.allowedValues);
    }

    @Test
    void transformEditMetaMap_usesMapKeyAsFieldId() {
        String json = """
            {"fields":{"summary":{"required":true,"schema":{"type":"string"},"name":"Summary"},
                       "customfield_10011":{"required":false,"schema":{"type":"option"},"name":"Environment"}}}
            """;
        var fields = FieldSchemaTransformer.transformEditMetaMap(
                JsonParser.parseString(json).getAsJsonObject().getAsJsonObject("fields"));
        assertEquals(2, fields.size());
        assertTrue(fields.stream().anyMatch(f -> "summary".equals(f.fieldId)));
        assertTrue(fields.stream().anyMatch(f -> "customfield_10011".equals(f.fieldId)));
    }

    @Test
    void transform_returnsNullForNullInput() {
        assertNull(FieldSchemaTransformer.transform("x", null));
    }
}
