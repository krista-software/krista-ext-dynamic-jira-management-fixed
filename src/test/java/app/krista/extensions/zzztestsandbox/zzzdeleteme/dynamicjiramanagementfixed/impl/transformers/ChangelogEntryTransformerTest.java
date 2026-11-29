package app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.impl.transformers;

import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.entities.ChangelogEntry;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ChangelogEntryTransformerTest {

    @Test
    void transformHistoryRecord_flattensMultipleFieldChangesIntoSeparateEntries() {
        String json = """
            {"id":"500","author":{"accountId":"acc-1","displayName":"Alice"},"created":"2024-01-15T10:30:00.000+0000",
             "items":[
               {"field":"status","fieldtype":"jira","from":"1","fromString":"To Do","to":"3","toString":"Done"},
               {"field":"assignee","fieldtype":"jira","from":"acc-2","fromString":"Bob","to":"acc-1","toString":"Alice"}
             ]}
            """;
        List<ChangelogEntry> entries = ChangelogEntryTransformer.transformHistoryRecord(JsonParser.parseString(json).getAsJsonObject());
        assertEquals(2, entries.size());
        assertEquals("500-0", entries.get(0).id);
        assertEquals("status", entries.get(0).field);
        assertEquals("500-1", entries.get(1).id);
        assertEquals("assignee", entries.get(1).field);
        assertEquals("Alice", entries.get(0).authorDisplayName);
    }

    @Test
    void transformHistoryRecord_preservesDisplayValuesAlongsideRawValues() {
        String json = """
            {"id":"501","items":[{"field":"priority","from":"1","fromString":"High","to":"2","toString":"Medium"}]}
            """;
        List<ChangelogEntry> entries = ChangelogEntryTransformer.transformHistoryRecord(JsonParser.parseString(json).getAsJsonObject());
        assertEquals("1", entries.get(0).fromValue);
        assertEquals("High", entries.get(0).fromDisplayValue);
        assertEquals("2", entries.get(0).toValue);
        assertEquals("Medium", entries.get(0).toDisplayValue);
    }

    @Test
    void transformHistoryRecord_returnsEmptyListForNullInput() {
        assertTrue(ChangelogEntryTransformer.transformHistoryRecord(null).isEmpty());
    }
}
