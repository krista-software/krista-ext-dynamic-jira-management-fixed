package app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.impl;

import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.entities.FieldSchema;
import com.google.gson.JsonObject;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class JiraFieldValueCoercerTest {

    private static FieldSchema schemaOf(String fieldType, String customFieldType) {
        FieldSchema s = new FieldSchema();
        s.fieldType = fieldType;
        s.customFieldType = customFieldType;
        return s;
    }

    @Test
    void coerce_numberFieldBecomesNumericPrimitive() {
        var result = JiraFieldValueCoercer.coerce(schemaOf("number", null), "42");
        assertTrue(result.getAsJsonPrimitive().isNumber());
        assertEquals(42.0, result.getAsDouble());
    }

    @Test
    void coerce_stringFieldStaysAsPlainString() {
        var result = JiraFieldValueCoercer.coerce(schemaOf("string", null), "hello");
        assertEquals("hello", result.getAsString());
    }

    @Test
    void coerce_optionFieldWithNumericValueUsesIdRef() {
        var result = JiraFieldValueCoercer.coerce(schemaOf("option", null), "10001");
        JsonObject obj = result.getAsJsonObject();
        assertEquals("10001", obj.get("id").getAsString());
    }

    @Test
    void coerce_optionFieldWithTextValueUsesValueRef() {
        var result = JiraFieldValueCoercer.coerce(schemaOf("option", null), "Production");
        JsonObject obj = result.getAsJsonObject();
        assertEquals("Production", obj.get("value").getAsString());
    }

    @Test
    void coerce_arrayLabelsFieldBecomesPlainStringArray() {
        var result = JiraFieldValueCoercer.coerce(schemaOf("array", "labels"), "a, b, c");
        var array = result.getAsJsonArray();
        assertEquals(3, array.size());
        assertEquals("a", array.get(0).getAsString());
    }

    @Test
    void coerce_arrayMultiSelectFieldBecomesOptionRefs() {
        var result = JiraFieldValueCoercer.coerce(schemaOf("array", "multiselect"), "Red, 10002");
        var array = result.getAsJsonArray();
        assertEquals(2, array.size());
        assertEquals("Red", array.get(0).getAsJsonObject().get("value").getAsString());
        assertEquals("10002", array.get(1).getAsJsonObject().get("id").getAsString());
    }

    @Test
    void coerce_nullValueReturnsNull() {
        assertNull(JiraFieldValueCoercer.coerce(schemaOf("string", null), null));
    }

    @Test
    void toFlatMap_readsKeyValuePairsFromCompositeList() {
        Map<String, String> flat = JiraFieldValueCoercer.toFlatMap(
                List.of(Map.of("Key", "customfield_10011", "Value", "Production")));
        assertEquals("Production", flat.get("customfield_10011"));
    }

    @Test
    void toFlatMap_returnsEmptyMapForNullInput() {
        assertTrue(JiraFieldValueCoercer.toFlatMap(null).isEmpty());
    }
}
