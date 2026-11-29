package app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog;

import app.krista.extension.executor.ExtensionResponse;
import app.krista.extension.executor.Invoker;
import app.krista.extension.impl.anno.Attribute;
import app.krista.extension.impl.anno.CatalogRequest;
import app.krista.extension.impl.anno.Domain;
import app.krista.extension.impl.anno.Field;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.entities.ChangelogEntry;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.extresp.ExtensionResponseFactory;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.extresp.TelemetryHelper;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.support.AbstractJiraArea;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.impl.transformers.ChangelogEntryTransformer;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.impl.transformers.JsonUtil;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.integration.JiraApiClient;
import com.google.gson.JsonObject;

import javax.inject.Inject;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

/** Section 7F: issue change history. */
@Domain(id = "catEntryDomain_a11bb761-5f94-4d6f-86d5-d77e9cb47046",
        name = "ZZZ Delete Me",
        ecosystemId = "catEntryEcosystem_7b848154-eb50-4796-a8c3-4fa51c868c61",
        ecosystemName = "ZZZ Test Sandbox",
        ecosystemVersion = "08ba9a5a-5911-478f-a9fb-c81419fbf5e7")
public class HistoryArea extends AbstractJiraArea {

    @Inject
    public HistoryArea(JiraApiClient client, TelemetryHelper telemetry, Invoker invoker) {
        super(client, telemetry, invoker);
    }

    @CatalogRequest(
            id = "localDomainRequest_7a1e2b3c-0009-4a11-9c01-000000000001",
            name = "Get Issue Changelog",
            description = "Retrieves the change history for a Jira issue, one row per field change.",
            area = "History",
            type = CatalogRequest.Type.QUERY_SYSTEM,
            tool = true)
    @Field.Desc(name = "Changes", type = "[ Entity(Changelog Entry) ]", required = false)
    @Field(name = "Count", type = "Number", required = false, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {})
    @Field.Boolean(name = "Has More", required = false)
    public ExtensionResponse getIssueChangelog(
            @Field.Text(name = "Issue Key", required = true, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {}) String issueKey,
            @Field(name = "Start At", type = "Number", required = false, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {}) Double startAt,
            @Field(name = "Max Results", type = "Number", required = false, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {}) Double maxResults) {
        return audited("GetIssueChangelog", () -> {
            if (issueKey == null || issueKey.isBlank()) throw new IllegalArgumentException("Issue Key is required.");
            long start = startAt != null ? startAt.longValue() : 0;
            int size = maxResults != null ? maxResults.intValue() : 50;
            JsonObject response = client.getObject("/issue/" + enc(issueKey.trim()) + "/changelog?startAt=" + start + "&maxResults=" + size);
            List<ChangelogEntry> entries = ChangelogEntryTransformer.transformList(JsonUtil.getArrayOrNull(response, "values"));
            Boolean isLast = JsonUtil.getBoolOrNull(response, "isLast");
            Map<String, Object> out = out();
            out.put("Changes", entries);
            out.put("Count", (double) entries.size());
            out.put("Has More", isLast != null ? !isLast : false);
            return ExtensionResponseFactory.ok(out);
        });
    }

    private static String enc(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }
}
