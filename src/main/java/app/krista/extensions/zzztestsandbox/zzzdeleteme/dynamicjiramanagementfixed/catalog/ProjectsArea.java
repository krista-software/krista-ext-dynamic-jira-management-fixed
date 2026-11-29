package app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog;

import app.krista.extension.executor.ExtensionResponse;
import app.krista.extension.executor.Invoker;
import app.krista.extension.impl.anno.Attribute;
import app.krista.extension.impl.anno.CatalogRequest;
import app.krista.extension.impl.anno.Domain;
import app.krista.extension.impl.anno.Field;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.entities.Project;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.extresp.ExtensionResponseFactory;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.extresp.TelemetryHelper;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.support.AbstractJiraArea;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.impl.transformers.JsonUtil;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.impl.transformers.ProjectTransformer;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.integration.JiraApiClient;
import com.google.gson.JsonObject;

import javax.inject.Inject;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

/** Step 1 of dynamic schema discovery: which Jira projects can this connection see and select from. */
@Domain(id = "catEntryDomain_a11bb761-5f94-4d6f-86d5-d77e9cb47046",
        name = "ZZZ Delete Me",
        ecosystemId = "catEntryEcosystem_7b848154-eb50-4796-a8c3-4fa51c868c61",
        ecosystemName = "ZZZ Test Sandbox",
        ecosystemVersion = "08ba9a5a-5911-478f-a9fb-c81419fbf5e7")
public class ProjectsArea extends AbstractJiraArea {

    @Inject
    public ProjectsArea(JiraApiClient client, TelemetryHelper telemetry, Invoker invoker) {
        super(client, telemetry, invoker);
    }

    @CatalogRequest(
            id = "localDomainRequest_7a1e2b3c-0004-4a11-9c01-000000000001",
            name = "List Jira Projects",
            description = "Lists the Jira projects accessible to the authenticated user/connection, so "
                    + "the user can select the target project before creating a ticket.",
            area = "Projects",
            type = CatalogRequest.Type.QUERY_SYSTEM,
            tool = true)
    @Field.Desc(name = "Projects", type = "[ Entity(Project) ]", required = false)
    @Field(name = "Count", type = "Number", required = false, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {})
    @Field.Boolean(name = "Has More", required = false)
    public ExtensionResponse listJiraProjects(
            @Field.Text(name = "Search Query", required = false, attributes = {@Attribute(name = "visualWidth", value = "M")}, options = {}) String searchQuery,
            @Field(name = "Start At", type = "Number", required = false, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {}) Double startAt,
            @Field(name = "Max Results", type = "Number", required = false, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {}) Double maxResults) {
        return audited("ListJiraProjects", () -> {
            long start = startAt != null ? startAt.longValue() : 0;
            int size = maxResults != null ? maxResults.intValue() : 50;
            StringBuilder path = new StringBuilder("/project/search?startAt=").append(start).append("&maxResults=").append(size);
            if (searchQuery != null && !searchQuery.isBlank()) path.append("&query=").append(enc(searchQuery.trim()));
            JsonObject response = client.getObject(path.toString());
            List<Project> projects = ProjectTransformer.transformList(JsonUtil.getArrayOrNull(response, "values"));
            Boolean isLast = JsonUtil.getBoolOrNull(response, "isLast");
            Map<String, Object> out = out();
            out.put("Projects", projects);
            out.put("Count", (double) projects.size());
            out.put("Has More", isLast != null ? !isLast : projects.size() >= size);
            return ExtensionResponseFactory.ok(out);
        });
    }

    @CatalogRequest(
            id = "localDomainRequest_7a1e2b3c-0004-4a11-9c01-000000000002",
            name = "Get Project Details",
            description = "Returns details for one Jira project by key.",
            area = "Projects",
            type = CatalogRequest.Type.QUERY_SYSTEM,
            tool = true)
    @Field.Desc(name = "Project", type = "Entity(Project)", required = false)
    public ExtensionResponse getProjectDetails(
            @Field.Text(name = "Project Key", required = true, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {}) String projectKey) {
        return audited("GetProjectDetails", () -> {
            if (projectKey == null || projectKey.isBlank()) {
                throw new IllegalArgumentException("Project Key is required.");
            }
            Project project = ProjectTransformer.transform(client.getObject("/project/" + enc(projectKey.trim())));
            Map<String, Object> out = out();
            out.put("Project", project);
            return ExtensionResponseFactory.ok(out);
        });
    }

    private static String enc(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }
}
