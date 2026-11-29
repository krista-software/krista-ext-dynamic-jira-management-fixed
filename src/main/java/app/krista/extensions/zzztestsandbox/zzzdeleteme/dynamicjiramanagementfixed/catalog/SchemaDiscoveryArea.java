package app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog;

import app.krista.extension.executor.ExtensionResponse;
import app.krista.extension.executor.Invoker;
import app.krista.extension.impl.anno.Attribute;
import app.krista.extension.impl.anno.CatalogRequest;
import app.krista.extension.impl.anno.Domain;
import app.krista.extension.impl.anno.Field;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.entities.FieldSchema;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.extresp.ExtensionResponseFactory;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.extresp.TelemetryHelper;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.support.AbstractJiraArea;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.impl.SchemaDiscoveryService;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.integration.JiraApiClient;

import javax.inject.Inject;
import java.util.List;
import java.util.Map;

/**
 * Step 2 of the core requirement: discover the applicable Jira field metadata for a project + issue
 * type (create) or an existing issue (edit) — mandatory/optional, data types, allowed values, custom
 * fields, defaults. This is what the dynamic catalog request entity (Create/Update Jira Issue's inputs)
 * is built from, instead of a single static ticket schema.
 */
@Domain(id = "catEntryDomain_a11bb761-5f94-4d6f-86d5-d77e9cb47046",
        name = "ZZZ Delete Me",
        ecosystemId = "catEntryEcosystem_7b848154-eb50-4796-a8c3-4fa51c868c61",
        ecosystemName = "ZZZ Test Sandbox",
        ecosystemVersion = "08ba9a5a-5911-478f-a9fb-c81419fbf5e7")
public class SchemaDiscoveryArea extends AbstractJiraArea {

    private final SchemaDiscoveryService schemaDiscoveryService;

    @Inject
    public SchemaDiscoveryArea(JiraApiClient client, TelemetryHelper telemetry, Invoker invoker,
                               SchemaDiscoveryService schemaDiscoveryService) {
        super(client, telemetry, invoker);
        this.schemaDiscoveryService = schemaDiscoveryService;
    }

    @CatalogRequest(
            id = "localDomainRequest_7a1e2b3c-0007-4a11-9c01-000000000001",
            name = "Discover Issue Create Field Schema",
            description = "Discovers the real, current field schema (required/optional, types, allowed "
                    + "values, custom fields) for creating an issue of the given type in the given "
                    + "project — the foundation of the dynamic catalog entity, cached by Project Key + "
                    + "Issue Type per the configured refresh interval.",
            area = "Schema Discovery",
            type = CatalogRequest.Type.QUERY_SYSTEM,
            tool = true)
    @Field.Desc(name = "Fields", type = "[ Entity(Field Schema) ]", required = false)
    @Field(name = "Count", type = "Number", required = false, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {})
    public ExtensionResponse discoverIssueCreateFieldSchema(
            @Field.Text(name = "Project Key", required = true, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {}) String projectKey,
            @Field.Text(name = "Issue Type", required = true, attributes = {@Attribute(name = "visualWidth", value = "M")}, options = {}) String issueType) {
        return audited("DiscoverIssueCreateFieldSchema", () -> {
            List<FieldSchema> fields = schemaDiscoveryService.discoverCreateFieldSchema(projectKey, issueType);
            Map<String, Object> out = out();
            out.put("Fields", fields);
            out.put("Count", (double) fields.size());
            return ExtensionResponseFactory.ok(out);
        });
    }

    @CatalogRequest(
            id = "localDomainRequest_7a1e2b3c-0007-4a11-9c01-000000000002",
            name = "Get Issue Edit Field Schema",
            description = "Discovers which fields are currently editable on an existing issue and their "
                    + "requirement/type/allowed-value metadata, cached by Issue Key.",
            area = "Schema Discovery",
            type = CatalogRequest.Type.QUERY_SYSTEM,
            tool = true)
    @Field.Desc(name = "Fields", type = "[ Entity(Field Schema) ]", required = false)
    @Field(name = "Count", type = "Number", required = false, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {})
    public ExtensionResponse getIssueEditFieldSchema(
            @Field.Text(name = "Issue Key", required = true, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {}) String issueKey) {
        return audited("GetIssueEditFieldSchema", () -> {
            List<FieldSchema> fields = schemaDiscoveryService.discoverEditFieldSchema(issueKey);
            Map<String, Object> out = out();
            out.put("Fields", fields);
            out.put("Count", (double) fields.size());
            return ExtensionResponseFactory.ok(out);
        });
    }
}
