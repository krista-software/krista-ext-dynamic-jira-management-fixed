package app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog;

import app.krista.extension.executor.ExtensionResponse;
import app.krista.extension.executor.Invoker;
import app.krista.extension.impl.anno.Attribute;
import app.krista.extension.impl.anno.CatalogRequest;
import app.krista.extension.impl.anno.Domain;
import app.krista.extension.impl.anno.Field;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.entities.Issue;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.extresp.ExtensionResponseFactory;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.extresp.TelemetryHelper;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.support.AbstractJiraArea;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.impl.IssueService;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.integration.JiraApiClient;
import com.google.gson.JsonObject;

import javax.inject.Inject;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/** Section 7D: assignment. */
@Domain(id = "catEntryDomain_a11bb761-5f94-4d6f-86d5-d77e9cb47046",
        name = "ZZZ Delete Me",
        ecosystemId = "catEntryEcosystem_7b848154-eb50-4796-a8c3-4fa51c868c61",
        ecosystemName = "ZZZ Test Sandbox",
        ecosystemVersion = "08ba9a5a-5911-478f-a9fb-c81419fbf5e7")
public class AssignmentArea extends AbstractJiraArea {

    private final IssueService issueService;

    @Inject
    public AssignmentArea(JiraApiClient client, TelemetryHelper telemetry, Invoker invoker, IssueService issueService) {
        super(client, telemetry, invoker);
        this.issueService = issueService;
    }

    @CatalogRequest(
            id = "localDomainRequest_7a1e2b3c-000c-4a11-9c01-000000000001",
            name = "Assign Or Reassign Issue",
            description = "Assigns or reassigns a Jira issue to the given account. To assign to the "
                    + "authenticated user, first call Get Current Jira User and pass that Account Id.",
            area = "Assignment",
            type = CatalogRequest.Type.CHANGE_SYSTEM,
            tool = true)
    @Field.Boolean(name = "Success", required = false)
    @Field.Desc(name = "Issue", type = "Entity(Issue)", required = false)
    public ExtensionResponse assignOrReassignIssue(
            @Field.Text(name = "Issue Key", required = true, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {}) String issueKey,
            @Field.Text(name = "Assignee Account Id", required = true, attributes = {@Attribute(name = "visualWidth", value = "M")}, options = {}) String assigneeAccountId) {
        return audited("AssignOrReassignIssue", () -> {
            if (issueKey == null || issueKey.isBlank()) throw new IllegalArgumentException("Issue Key is required.");
            if (assigneeAccountId == null || assigneeAccountId.isBlank()) throw new IllegalArgumentException("Assignee Account Id is required.");
            JsonObject body = new JsonObject();
            body.addProperty("accountId", assigneeAccountId.trim());
            client.put("/issue/" + enc(issueKey.trim()) + "/assignee", body);
            Issue issue = issueService.getByKey(issueKey);
            boolean confirmed = assigneeAccountId.trim().equals(issue.assigneeAccountId);
            Map<String, Object> out = out();
            out.put("Success", confirmed);
            out.put("Issue", issue);
            return ExtensionResponseFactory.ok(out);
        });
    }

    @CatalogRequest(
            id = "localDomainRequest_7a1e2b3c-000c-4a11-9c01-000000000002",
            name = "Unassign Issue",
            description = "Removes the current assignee from a Jira issue, where the project permits unassigned issues.",
            area = "Assignment",
            type = CatalogRequest.Type.CHANGE_SYSTEM,
            tool = true)
    @Field.Boolean(name = "Success", required = false)
    public ExtensionResponse unassignIssue(
            @Field.Text(name = "Issue Key", required = true, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {}) String issueKey) {
        return audited("UnassignIssue", () -> {
            if (issueKey == null || issueKey.isBlank()) throw new IllegalArgumentException("Issue Key is required.");
            JsonObject body = new JsonObject();
            body.add("accountId", com.google.gson.JsonNull.INSTANCE);
            client.put("/issue/" + enc(issueKey.trim()) + "/assignee", body);
            Issue issue = issueService.getByKey(issueKey);
            Map<String, Object> out = out();
            out.put("Success", issue.assigneeAccountId == null);
            return ExtensionResponseFactory.ok(out);
        });
    }

    private static String enc(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }
}
