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
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.impl.IssueSearchJqlBuilder;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.impl.transformers.IssueTransformer;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.impl.transformers.JsonUtil;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.integration.JiraApiClient;
import com.google.gson.JsonObject;

import javax.inject.Inject;
import java.util.List;
import java.util.Map;

/** Section 7E: JQL-based search with dynamic filters, sorting, and pagination. */
@Domain(id = "catEntryDomain_a11bb761-5f94-4d6f-86d5-d77e9cb47046",
        name = "ZZZ Delete Me",
        ecosystemId = "catEntryEcosystem_7b848154-eb50-4796-a8c3-4fa51c868c61",
        ecosystemName = "ZZZ Test Sandbox",
        ecosystemVersion = "08ba9a5a-5911-478f-a9fb-c81419fbf5e7")
public class SearchArea extends AbstractJiraArea {

    @Inject
    public SearchArea(JiraApiClient client, TelemetryHelper telemetry, Invoker invoker) {
        super(client, telemetry, invoker);
    }

    @CatalogRequest(
            id = "localDomainRequest_7a1e2b3c-000d-4a11-9c01-000000000001",
            name = "Search Jira Issues (JQL)",
            description = "Searches for issues across projects using combinable structured filters — "
                    + "project, status, assignee, reporter, priority, issue type, labels, components, "
                    + "dates, resolution, and free text — with sorting and pagination. The JQL sent to "
                    + "Jira is always built server-side from these filters, never from raw caller text.",
            area = "Search",
            type = CatalogRequest.Type.QUERY_SYSTEM,
            tool = true)
    @Field.Desc(name = "Issues", type = "[ Entity(Issue) ]", required = false)
    @Field(name = "Count", type = "Number", required = false, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {})
    @Field.Text(name = "Next Page Token", required = false)
    @Field.Boolean(name = "Is Last", required = false)
    public ExtensionResponse searchJiraIssuesJql(
            @Field.Text(name = "Project Key", required = false, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {}) String projectKey,
            @Field.Text(name = "Issue Key", required = false, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {}) String issueKey,
            @Field.Text(name = "Status", required = false, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {}) String status,
            @Field.Text(name = "Reporter Account Id", required = false, attributes = {@Attribute(name = "visualWidth", value = "M")}, options = {}) String reporterAccountId,
            @Field.Text(name = "Assignee Account Id", required = false, attributes = {@Attribute(name = "visualWidth", value = "M")}, options = {}) String assigneeAccountId,
            @Field.Text(name = "Priority", required = false, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {}) String priority,
            @Field.Text(name = "Issue Type", required = false, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {}) String issueType,
            @Field.Desc(name = "Labels", type = "[ Text ]", required = false) List<String> labels,
            @Field.Desc(name = "Components", type = "[ Text ]", required = false) List<String> components,
            @Field.Date(name = "Created After", required = false, options = {}) Long createdAfter,
            @Field.Date(name = "Created Before", required = false, options = {}) Long createdBefore,
            @Field.Date(name = "Updated After", required = false, options = {}) Long updatedAfter,
            @Field.Date(name = "Updated Before", required = false, options = {}) Long updatedBefore,
            @Field.Date(name = "Due Date", required = false, options = {}) Long dueDate,
            @Field.Text(name = "Resolution", required = false, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {}) String resolution,
            @Field.Text(name = "Text Search", required = false, attributes = {@Attribute(name = "visualWidth", value = "L")}, options = {}) String textSearch,
            @Field.Text(name = "Sort By", required = false, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {}) String sortBy,
            @Field.PickOne(name = "Sort Direction", values = {"Ascending", "Descending"}, required = false, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {}) String sortDirection,
            @Field(name = "Max Results", type = "Number", required = false, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {}) Double maxResults,
            @Field.Text(name = "Page Token", required = false, attributes = {@Attribute(name = "visualWidth", value = "M")}, options = {}) String pageToken) {
        return audited("SearchJiraIssuesJql", () -> {
            String jql = IssueSearchJqlBuilder.build(projectKey, issueKey, status, reporterAccountId,
                    assigneeAccountId, priority, issueType, labels, components, createdAfter, createdBefore,
                    updatedAfter, updatedBefore, dueDate, resolution, textSearch, sortBy, sortDirection);

            JsonObject body = new JsonObject();
            body.addProperty("jql", jql);
            body.addProperty("maxResults", maxResults != null ? maxResults.intValue() : 50);
            if (pageToken != null && !pageToken.isBlank()) body.addProperty("nextPageToken", pageToken.trim());

            JsonObject response = client.postObject("/search/jql", body);
            List<Issue> issues = IssueTransformer.transformList(JsonUtil.getArrayOrNull(response, "issues"));
            String nextPageToken = JsonUtil.getStringOrNull(response, "nextPageToken");
            Boolean isLast = JsonUtil.getBoolOrNull(response, "isLast");

            Map<String, Object> out = out();
            out.put("Issues", issues);
            out.put("Count", (double) issues.size());
            out.put("Next Page Token", nextPageToken);
            out.put("Is Last", isLast != null ? isLast : nextPageToken == null);
            return ExtensionResponseFactory.ok(out);
        });
    }
}
