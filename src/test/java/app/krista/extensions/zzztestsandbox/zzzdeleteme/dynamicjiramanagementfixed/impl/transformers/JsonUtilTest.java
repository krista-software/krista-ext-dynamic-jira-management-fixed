package app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.impl.transformers;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class JsonUtilTest {

    @Test
    void getStringOrNull_returnsNullForMissingOrNullKey() {
        JsonObject json = JsonParser.parseString("{\"a\":\"b\",\"c\":null}").getAsJsonObject();
        assertEquals("b", JsonUtil.getStringOrNull(json, "a"));
        assertNull(JsonUtil.getStringOrNull(json, "c"));
        assertNull(JsonUtil.getStringOrNull(json, "missing"));
        assertNull(JsonUtil.getStringOrNull(null, "a"));
    }

    @Test
    void getEpochMillisOrNull_parsesJiraDateTimeFormat() {
        JsonObject json = JsonParser.parseString("{\"created\":\"2024-01-15T10:30:00.000+0000\"}").getAsJsonObject();
        Long millis = JsonUtil.getEpochMillisOrNull(json, "created");
        assertNotNull(millis);
        assertTrue(millis > 0);
    }

    @Test
    void getEpochMillisOrNull_parsesDateOnlyFormat() {
        JsonObject json = JsonParser.parseString("{\"duedate\":\"2024-01-20\"}").getAsJsonObject();
        assertNotNull(JsonUtil.getEpochMillisOrNull(json, "duedate"));
    }

    @Test
    void getEpochMillisOrNull_returnsNullForUnparseableValue() {
        JsonObject json = JsonParser.parseString("{\"created\":\"not-a-date\"}").getAsJsonObject();
        assertNull(JsonUtil.getEpochMillisOrNull(json, "created"));
    }

    @Test
    void getStringListOrNull_readsArrayOfStrings() {
        JsonObject json = JsonParser.parseString("{\"labels\":[\"a\",\"b\"]}").getAsJsonObject();
        List<String> labels = JsonUtil.getStringListOrNull(json, "labels");
        assertEquals(List.of("a", "b"), labels);
    }

    @Test
    void getIdNameListOrNull_mapsToInlineCompositeShape() {
        JsonObject json = JsonParser.parseString("{\"components\":[{\"id\":\"1\",\"name\":\"API\"}]}").getAsJsonObject();
        List<Map<String, Object>> components = JsonUtil.getIdNameListOrNull(json, "components");
        assertEquals(1, components.size());
        assertEquals("1", components.get(0).get("Id"));
        assertEquals("API", components.get(0).get("Name"));
    }

    @Test
    void toFreeForm_returnsNullForNullElement() {
        assertNull(JsonUtil.toFreeForm(null));
    }

    @Test
    void toFreeForm_wrapsArrayAsJsonString() {
        JsonArray array = JsonParser.parseString("[{\"id\":\"1\"}]").getAsJsonArray();
        assertNotNull(JsonUtil.toFreeForm(array));
    }
}
