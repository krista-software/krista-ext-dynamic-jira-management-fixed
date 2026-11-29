package app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.impl;

import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.entities.Issue;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.impl.transformers.IssueTransformer;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.integration.JiraApiClient;
import com.google.gson.JsonObject;
import org.jvnet.hk2.annotations.Service;

import javax.inject.Inject;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * The one place that calls Jira's create/read/update/delete issue endpoints and re-fetches afterward
 * so callers always get back the full, current Issue entity — shared by the Issue Management Area and
 * the Issue entity-search store, so both pathways submit requests and confirm results the same way
 * (Section 5: "never report success without confirmation from Jira").
 */
@Service
public class IssueService {

    private final JiraApiClient client;

    @Inject
    public IssueService(JiraApiClient client) {
        this.client = client;
    }

    public Issue getByKey(String issueKey) throws IOException {
        if (issueKey == null || issueKey.isBlank()) {
            throw new IllegalArgumentException("Issue Key is required.");
        }
        return IssueTransformer.transform(client.getObject("/issue/" + enc(issueKey.trim())));
    }

    /** POST /issue, then re-fetch so the returned entity reflects Jira-applied defaults. */
    public Issue createFromJiraFields(JsonObject fieldsPayload) throws IOException {
        JsonObject body = new JsonObject();
        body.add("fields", fieldsPayload);
        JsonObject created = client.postObject("/issue", body);
        String key = created.has("key") ? created.get("key").getAsString() : null;
        if (key == null || key.isBlank()) {
            throw new IllegalStateException("Jira did not return an issue key for the created issue — "
                    + "treat this as a failure, not a success.");
        }
        return getByKey(key);
    }

    /** PUT /issue/{key} (204 expected), then re-fetch so the returned entity reflects the update. */
    public Issue updateFromJiraFields(String issueKey, JsonObject fieldsPayload) throws IOException {
        if (issueKey == null || issueKey.isBlank()) {
            throw new IllegalArgumentException("Issue Key is required.");
        }
        JsonObject body = new JsonObject();
        body.add("fields", fieldsPayload);
        client.put("/issue/" + enc(issueKey.trim()), body);
        return getByKey(issueKey);
    }

    public void deleteIssue(String issueKey) throws IOException {
        if (issueKey == null || issueKey.isBlank()) {
            throw new IllegalArgumentException("Issue Key is required for deletion.");
        }
        client.delete("/issue/" + enc(issueKey.trim()));
    }

    private static String enc(String s) {
        return java.net.URLEncoder.encode(s, StandardCharsets.UTF_8);
    }
}
