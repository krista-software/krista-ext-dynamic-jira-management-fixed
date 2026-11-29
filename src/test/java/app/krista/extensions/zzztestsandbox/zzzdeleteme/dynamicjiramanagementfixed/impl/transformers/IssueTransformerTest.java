package app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.impl.transformers;

import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.entities.Issue;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class IssueTransformerTest {

    private static final String SAMPLE = """
        {
          "id": "10002",
          "key": "KE-5",
          "self": "https://example.atlassian.net/rest/api/3/issue/10002",
          "fields": {
            "summary": "Fix the login bug",
            "description": {"type":"doc","version":1,"content":[{"type":"paragraph","content":[{"type":"text","text":"Steps to repro"}]}]},
            "issuetype": {"id":"10001","name":"Bug"},
            "project": {"id":"10000","key":"KE","name":"Krista Extensions"},
            "status": {"name":"To Do"},
            "priority": {"name":"High"},
            "reporter": {"accountId":"acc-1","displayName":"Alice"},
            "assignee": {"accountId":"acc-2","displayName":"Bob"},
            "labels": ["backend","urgent"],
            "components": [{"id":"1","name":"API"}],
            "fixVersions": [{"id":"2","name":"1.1"}],
            "created": "2024-01-15T10:30:00.000+0000",
            "updated": "2024-01-16T10:30:00.000+0000",
            "duedate": "2024-01-20",
            "resolution": null,
            "customfield_10011": "custom value"
          }
        }
        """;

    @Test
    void transform_mapsCoreFields() {
        Issue issue = IssueTransformer.transform(JsonParser.parseString(SAMPLE).getAsJsonObject());
        assertEquals("10002", issue.id);
        assertEquals("KE-5", issue.key);
        assertEquals("https://example.atlassian.net/browse/KE-5", issue.url);
        assertEquals("KE", issue.projectKey);
        assertEquals("Bug", issue.issueType);
        assertEquals("Fix the login bug", issue.summary);
        assertEquals("To Do", issue.status);
        assertEquals("High", issue.priority);
        assertEquals("acc-1", issue.reporterAccountId);
        assertEquals("Alice", issue.reporterDisplayName);
        assertEquals("acc-2", issue.assigneeAccountId);
        assertEquals("Bob", issue.assigneeDisplayName);
    }

    @Test
    void transform_rendersAdfDescriptionToPlainText() {
        Issue issue = IssueTransformer.transform(JsonParser.parseString(SAMPLE).getAsJsonObject());
        assertEquals("Steps to repro", issue.description);
    }

    @Test
    void transform_mapsListsAndDates() {
        Issue issue = IssueTransformer.transform(JsonParser.parseString(SAMPLE).getAsJsonObject());
        assertEquals(2, issue.labels.size());
        assertEquals(1, issue.components.size());
        assertEquals("API", issue.components.get(0).get("Name"));
        assertNotNull(issue.created);
        assertNotNull(issue.dueDate);
    }

    @Test
    void transform_putsUnmodeledCustomFieldsIntoCustomFieldsBag() {
        Issue issue = IssueTransformer.transform(JsonParser.parseString(SAMPLE).getAsJsonObject());
        assertNotNull(issue.customFields);
    }

    @Test
    void transform_returnsNullForNullInput() {
        assertNull(IssueTransformer.transform(null));
    }

    @Test
    void transformList_neverReturnsNull() {
        assertNotNull(IssueTransformer.transformList(null));
        assertTrue(IssueTransformer.transformList(null).isEmpty());
    }
}
