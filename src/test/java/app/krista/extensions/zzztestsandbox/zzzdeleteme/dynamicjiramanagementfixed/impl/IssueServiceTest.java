package app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.impl;

import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.entities.Issue;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.integration.JiraApiClient;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class IssueServiceTest {

    @Mock
    private JiraApiClient client;

    @Test
    void createFromJiraFields_refetchesAfterCreateSoDefaultsAreReflected() throws Exception {
        JsonObject createResponse = JsonParser.parseString("{\"id\":\"10002\",\"key\":\"KE-5\"}").getAsJsonObject();
        JsonObject fullIssue = JsonParser.parseString("""
            {"id":"10002","key":"KE-5","self":"https://example.atlassian.net/rest/api/3/issue/10002",
             "fields":{"summary":"Fix bug"}}
            """).getAsJsonObject();
        when(client.postObject(eq("/issue"), any())).thenReturn(createResponse);
        when(client.getObject("/issue/KE-5")).thenReturn(fullIssue);

        IssueService service = new IssueService(client);
        JsonObject fields = new JsonObject();
        fields.addProperty("summary", "Fix bug");
        Issue issue = service.createFromJiraFields(fields);

        assertEquals("KE-5", issue.key);
        verify(client).getObject("/issue/KE-5");
    }

    @Test
    void createFromJiraFields_throwsWhenJiraOmitsTheIssueKey() throws Exception {
        when(client.postObject(eq("/issue"), any())).thenReturn(new JsonObject());
        IssueService service = new IssueService(client);
        assertThrows(IllegalStateException.class, () -> service.createFromJiraFields(new JsonObject()));
    }

    @Test
    void updateFromJiraFields_putsThenRefetches() throws Exception {
        JsonObject fullIssue = JsonParser.parseString("""
            {"id":"10002","key":"KE-5","fields":{"summary":"Updated"}}
            """).getAsJsonObject();
        when(client.getObject("/issue/KE-5")).thenReturn(fullIssue);

        IssueService service = new IssueService(client);
        JsonObject fields = new JsonObject();
        fields.addProperty("summary", "Updated");
        Issue issue = service.updateFromJiraFields("KE-5", fields);

        assertEquals("Updated", issue.summary);
        verify(client).put(eq("/issue/KE-5"), any());
    }

    @Test
    void getByKey_rejectsBlankIssueKey() {
        IssueService service = new IssueService(client);
        assertThrows(IllegalArgumentException.class, () -> service.getByKey(" "));
    }
}
