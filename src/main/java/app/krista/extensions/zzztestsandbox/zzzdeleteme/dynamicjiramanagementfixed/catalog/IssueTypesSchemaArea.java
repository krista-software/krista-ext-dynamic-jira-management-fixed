package app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog;

import app.krista.extension.executor.ExtensionResponse;
import app.krista.extension.executor.Invoker;
import app.krista.extension.impl.anno.Attribute;
import app.krista.extension.impl.anno.CatalogRequest;
import app.krista.extension.impl.anno.Domain;
import app.krista.extension.impl.anno.Field;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.entities.IssueType;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.extresp.ExtensionResponseFactory;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.extresp.TelemetryHelper;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.support.AbstractJiraArea;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.impl.transformers.IssueTypeTransformer;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.impl.transformers.JsonUtil;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.integration.JiraApiClient;
import com.google.gson.JsonObject;

import javax.inject.Inject;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Step 1 (continued): which issue types a selected project offers — Bug, Task, Story, ... */
@Domain(id = "catEntryDomain_a11bb761-5f94-4d6f-86d5-d77e9cb47046",
        name = "ZZZ Delete Me",
        ecosystemId = "catEntryEcosystem_7b848154-eb50-4796-a8c3-4fa51c868c61",
        ecosystemName = "ZZZ Test Sandbox",
        ecosystemVersion = "08ba9a5a-5911-478f-a9fb-c81419fbf5e7")
public class IssueTypesSchemaArea extends AbstractJiraArea {

    @Inject
    public IssueTypesSchemaArea(JiraApiClient client, TelemetryHelper telemetry, Invoker invoker) {
        super(client, telemetry, invoker);
    }

    @CatalogRequest(
            id = "localDomainRequest_7a1e2b3c-0006-4a11-9c01-000000000001",
            name = "Get Issue Types For Project",
            description = "Lists the issue types available on a project, so the user can choose one "
                    + "when more than one is possible before ticket creation.",
            area = "Issue Types & Schema",
            type = CatalogRequest.Type.QUERY_SYSTEM,
            tool = true)
    @Field.Desc(name = "Issue Types", type = "[ Entity(Issue Type) ]", required = false)
    @Field(name = "Count", type = "Number", required = false, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {})
    public ExtensionResponse getIssueTypesForProject(
            @Field.Text(name = "Project Key", required = true, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {}) String projectKey) {
        return audited("GetIssueTypesForProject", () -> {
            if (projectKey == null || projectKey.isBlank()) throw new IllegalArgumentException("Project Key is required.");
            List<IssueType> all = new ArrayList<>();
            long startAt = 0;
            String key = enc(projectKey.trim());
            while (true) {
                JsonObject response = client.getObject("/issue/createmeta/" + key + "/issuetypes?startAt=" + startAt + "&maxResults=50");
                var values = JsonUtil.getArrayOrNull(response, "values");
                List<IssueType> page = IssueTypeTransformer.transformList(values);
                all.addAll(page);
                if (page.size() < 50) break;
                startAt += page.size();
            }
            Map<String, Object> out = out();
            out.put("Issue Types", all);
            out.put("Count", (double) all.size());
            return ExtensionResponseFactory.ok(out);
        });
    }

    private static String enc(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }
}
