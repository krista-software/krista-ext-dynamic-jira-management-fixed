package app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog;

import app.krista.extension.executor.ExtensionResponse;
import app.krista.extension.executor.Invoker;
import app.krista.extension.impl.anno.Attribute;
import app.krista.extension.impl.anno.CatalogRequest;
import app.krista.extension.impl.anno.Domain;
import app.krista.extension.impl.anno.Field;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.entities.Component;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.entities.Priority;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.entities.Version;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.extresp.ExtensionResponseFactory;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.extresp.TelemetryHelper;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.support.AbstractJiraArea;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.impl.transformers.ComponentTransformer;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.impl.transformers.JsonUtil;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.impl.transformers.PriorityTransformer;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.impl.transformers.VersionTransformer;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.integration.JiraApiClient;
import com.google.gson.JsonObject;

import javax.inject.Inject;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

/** Reference/lookup data used for auto-population and allowed-value validation (Section 3). */
@Domain(id = "catEntryDomain_a11bb761-5f94-4d6f-86d5-d77e9cb47046",
        name = "ZZZ Delete Me",
        ecosystemId = "catEntryEcosystem_7b848154-eb50-4796-a8c3-4fa51c868c61",
        ecosystemName = "ZZZ Test Sandbox",
        ecosystemVersion = "08ba9a5a-5911-478f-a9fb-c81419fbf5e7")
public class ProjectsMetadataArea extends AbstractJiraArea {

    @Inject
    public ProjectsMetadataArea(JiraApiClient client, TelemetryHelper telemetry, Invoker invoker) {
        super(client, telemetry, invoker);
    }

    @CatalogRequest(
            id = "localDomainRequest_7a1e2b3c-0005-4a11-9c01-000000000001",
            name = "Get Project Priorities",
            description = "Lists the priority levels configured on this Jira site.",
            area = "Projects & Metadata",
            type = CatalogRequest.Type.QUERY_SYSTEM,
            tool = true)
    @Field.Desc(name = "Priorities", type = "[ Entity(Priority) ]", required = false)
    @Field(name = "Count", type = "Number", required = false, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {})
    public ExtensionResponse getProjectPriorities(
            @Field(name = "Start At", type = "Number", required = false, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {}) Double startAt,
            @Field(name = "Max Results", type = "Number", required = false, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {}) Double maxResults) {
        return audited("GetProjectPriorities", () -> {
            long start = startAt != null ? startAt.longValue() : 0;
            int size = maxResults != null ? maxResults.intValue() : 50;
            JsonObject response = client.getObject("/priority/search?startAt=" + start + "&maxResults=" + size);
            List<Priority> priorities = PriorityTransformer.transformList(JsonUtil.getArrayOrNull(response, "values"));
            Map<String, Object> out = out();
            out.put("Priorities", priorities);
            out.put("Count", (double) priorities.size());
            return ExtensionResponseFactory.ok(out);
        });
    }

    @CatalogRequest(
            id = "localDomainRequest_7a1e2b3c-0005-4a11-9c01-000000000002",
            name = "Get Project Components",
            description = "Lists the components configured on a Jira project.",
            area = "Projects & Metadata",
            type = CatalogRequest.Type.QUERY_SYSTEM,
            tool = true)
    @Field.Desc(name = "Components", type = "[ Entity(Component) ]", required = false)
    @Field(name = "Count", type = "Number", required = false, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {})
    public ExtensionResponse getProjectComponents(
            @Field.Text(name = "Project Key", required = true, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {}) String projectKey) {
        return audited("GetProjectComponents", () -> {
            if (projectKey == null || projectKey.isBlank()) throw new IllegalArgumentException("Project Key is required.");
            List<Component> components = ComponentTransformer.transformList(client.getArray("/project/" + enc(projectKey.trim()) + "/components"));
            Map<String, Object> out = out();
            out.put("Components", components);
            out.put("Count", (double) components.size());
            return ExtensionResponseFactory.ok(out);
        });
    }

    @CatalogRequest(
            id = "localDomainRequest_7a1e2b3c-0005-4a11-9c01-000000000003",
            name = "Get Project Versions",
            description = "Lists the fix versions/releases configured on a Jira project.",
            area = "Projects & Metadata",
            type = CatalogRequest.Type.QUERY_SYSTEM,
            tool = true)
    @Field.Desc(name = "Versions", type = "[ Entity(Version) ]", required = false)
    @Field(name = "Count", type = "Number", required = false, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {})
    public ExtensionResponse getProjectVersions(
            @Field.Text(name = "Project Key", required = true, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {}) String projectKey) {
        return audited("GetProjectVersions", () -> {
            if (projectKey == null || projectKey.isBlank()) throw new IllegalArgumentException("Project Key is required.");
            List<Version> versions = VersionTransformer.transformList(client.getArray("/project/" + enc(projectKey.trim()) + "/versions"));
            Map<String, Object> out = out();
            out.put("Versions", versions);
            out.put("Count", (double) versions.size());
            return ExtensionResponseFactory.ok(out);
        });
    }

    private static String enc(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }
}
