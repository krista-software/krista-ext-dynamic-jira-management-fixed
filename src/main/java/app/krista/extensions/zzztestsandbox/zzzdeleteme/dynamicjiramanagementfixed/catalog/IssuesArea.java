package app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog;

import app.krista.extension.executor.ExtensionResponse;
import app.krista.extension.executor.Invoker;
import app.krista.extension.impl.anno.Attribute;
import app.krista.extension.impl.anno.CatalogRequest;
import app.krista.extension.impl.anno.Domain;
import app.krista.extension.impl.anno.Field;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.entities.FieldSchema;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.entities.Issue;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.extresp.ExtensionResponseFactory;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.extresp.TelemetryHelper;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.support.AbstractJiraArea;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.impl.AdfConverter;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.impl.IssueService;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.impl.JiraFieldValueCoercer;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.impl.SchemaDiscoveryService;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.integration.JiraApiClient;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.service.validation.IssueFieldValidator;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;

import javax.inject.Inject;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Create/update/read issues — Section 5 (Ticket Creation) and Section 7A (Update Ticket). Both write
 * paths discover the real field schema first, validate mandatory fields locally before calling Jira,
 * and never report success without Jira's own confirmation.
 */
@Domain(id = "catEntryDomain_a11bb761-5f94-4d6f-86d5-d77e9cb47046",
        name = "ZZZ Delete Me",
        ecosystemId = "catEntryEcosystem_7b848154-eb50-4796-a8c3-4fa51c868c61",
        ecosystemName = "ZZZ Test Sandbox",
        ecosystemVersion = "08ba9a5a-5911-478f-a9fb-c81419fbf5e7")
public class IssuesArea extends AbstractJiraArea {

    private static final DateTimeFormatter DUE_DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd").withZone(ZoneOffset.UTC);

    private final IssueService issueService;
    private final SchemaDiscoveryService schemaDiscoveryService;

    @Inject
    public IssuesArea(JiraApiClient client, TelemetryHelper telemetry, Invoker invoker,
                       IssueService issueService, SchemaDiscoveryService schemaDiscoveryService) {
        super(client, telemetry, invoker);
        this.issueService = issueService;
        this.schemaDiscoveryService = schemaDiscoveryService;
    }

    @CatalogRequest(
            id = "localDomainRequest_7a1e2b3c-0008-4a11-9c01-000000000001",
            name = "Create Jira Issue",
            description = "Creates a Jira issue. Mandatory fields are validated against the project + "
                    + "issue type's discovered schema before anything is submitted to Jira.",
            area = "Issues",
            type = CatalogRequest.Type.CHANGE_SYSTEM,
            tool = true)
    @Field.Desc(name = "Issue", type = "Entity(Issue)", required = false)
    @Field.Boolean(name = "Success", required = false)
    @Field.Text(name = "Issue Key", required = false)
    @Field.Text(name = "Issue Url", required = false)
    public ExtensionResponse createJiraIssue(
            @Field.Text(name = "Project Key", required = true, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {}) String projectKey,
            @Field.Text(name = "Issue Type", required = true, attributes = {@Attribute(name = "visualWidth", value = "M")}, options = {}) String issueType,
            @Field.Text(name = "Summary", required = true, attributes = {@Attribute(name = "visualWidth", value = "L")}, options = {}) String summary,
            @Field(name = "Description", type = "RichText", required = false, attributes = {}, options = {}) String description,
            @Field.Text(name = "Priority", required = false, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {}) String priority,
            @Field.Text(name = "Assignee Account Id", required = false, attributes = {@Attribute(name = "visualWidth", value = "M")}, options = {}) String assigneeAccountId,
            @Field.Desc(name = "Labels", type = "[ Text ]", required = false) List<String> labels,
            @Field.Desc(name = "Components", type = "[ Text ]", required = false) List<String> components,
            @Field.Date(name = "Due Date", required = false, options = {}) Long dueDate,
            @Field.Desc(name = "Additional Fields", type = "[ { Key: Text, Value: Text } ]", required = false) List<Map<String, Object>> additionalFields) {
        return audited("CreateJiraIssue", () -> {
            if (projectKey == null || projectKey.isBlank()) throw new IllegalArgumentException("Project Key is required.");
            if (issueType == null || issueType.isBlank()) throw new IllegalArgumentException("Issue Type is required.");
            if (summary == null || summary.isBlank()) throw new IllegalArgumentException("Summary is required.");

            List<FieldSchema> schema = schemaDiscoveryService.discoverCreateFieldSchema(projectKey, issueType);
            Map<String, FieldSchema> byId = indexById(schema);

            JsonObject payload = new JsonObject();
            JsonObject project = new JsonObject();
            project.addProperty("key", projectKey.trim());
            payload.add("project", project);
            JsonObject issueTypeRef = new JsonObject();
            issueTypeRef.addProperty("name", issueType.trim());
            payload.add("issuetype", issueTypeRef);
            payload.addProperty("summary", summary);
            if (description != null && !description.isBlank()) payload.add("description", AdfConverter.toAdf(description));
            if (priority != null && !priority.isBlank()) {
                JsonObject p = new JsonObject();
                p.addProperty("name", priority.trim());
                payload.add("priority", p);
            }
            if (assigneeAccountId != null && !assigneeAccountId.isBlank()) {
                JsonObject a = new JsonObject();
                a.addProperty("accountId", assigneeAccountId.trim());
                payload.add("assignee", a);
            }
            if (labels != null && !labels.isEmpty()) {
                JsonArray arr = new JsonArray();
                labels.forEach(arr::add);
                payload.add("labels", arr);
            }
            if (components != null && !components.isEmpty()) {
                JsonArray arr = new JsonArray();
                for (String c : components) {
                    JsonObject ref = new JsonObject();
                    ref.addProperty("name", c);
                    arr.add(ref);
                }
                payload.add("components", arr);
            }
            if (dueDate != null) payload.addProperty("duedate", DUE_DATE.format(Instant.ofEpochMilli(dueDate)));
            applyAdditionalFields(payload, byId, additionalFields);

            IssueFieldValidator.requireMandatoryFieldsPopulated(schema, presenceMarkers(payload));

            Issue issue;
            try {
                issue = issueService.createFromJiraFields(payload);
            } catch (IllegalArgumentException e) {
                schemaDiscoveryService.invalidateCreateSchema(projectKey, issueType);
                throw e;
            }

            Map<String, Object> out = out();
            out.put("Issue", issue);
            out.put("Success", true);
            out.put("Issue Key", issue.key);
            out.put("Issue Url", issue.url);
            return ExtensionResponseFactory.ok(out);
        });
    }

    @CatalogRequest(
            id = "localDomainRequest_7a1e2b3c-0008-4a11-9c01-000000000002",
            name = "Update Jira Issue",
            description = "Updates only the fields supplied, leaving every other field untouched. Each "
                    + "supplied field is validated against the issue's edit-field schema first.",
            area = "Issues",
            type = CatalogRequest.Type.CHANGE_SYSTEM,
            tool = true)
    @Field.Desc(name = "Issue", type = "Entity(Issue)", required = false)
    @Field.Boolean(name = "Success", required = false)
    public ExtensionResponse updateJiraIssue(
            @Field.Text(name = "Issue Key", required = true, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {}) String issueKey,
            @Field.Text(name = "Summary", required = false, attributes = {@Attribute(name = "visualWidth", value = "L")}, options = {}) String summary,
            @Field(name = "Description", type = "RichText", required = false, attributes = {}, options = {}) String description,
            @Field.Text(name = "Priority", required = false, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {}) String priority,
            @Field.Desc(name = "Labels", type = "[ Text ]", required = false) List<String> labels,
            @Field.Desc(name = "Additional Fields", type = "[ { Key: Text, Value: Text } ]", required = false) List<Map<String, Object>> additionalFields) {
        return audited("UpdateJiraIssue", () -> {
            if (issueKey == null || issueKey.isBlank()) throw new IllegalArgumentException("Issue Key is required.");

            List<FieldSchema> schema = schemaDiscoveryService.discoverEditFieldSchema(issueKey);
            Map<String, FieldSchema> byId = indexById(schema);

            JsonObject payload = new JsonObject();
            if (summary != null && !summary.isBlank()) payload.addProperty("summary", summary);
            if (description != null && !description.isBlank()) payload.add("description", AdfConverter.toAdf(description));
            if (priority != null && !priority.isBlank()) {
                JsonObject p = new JsonObject();
                p.addProperty("name", priority.trim());
                payload.add("priority", p);
            }
            if (labels != null && !labels.isEmpty()) {
                JsonArray arr = new JsonArray();
                labels.forEach(arr::add);
                payload.add("labels", arr);
            }
            applyAdditionalFields(payload, byId, additionalFields);

            if (payload.entrySet().isEmpty()) {
                throw new IllegalArgumentException("Supply at least one field to update.");
            }

            Issue issue;
            try {
                issue = issueService.updateFromJiraFields(issueKey, payload);
            } catch (IllegalArgumentException e) {
                schemaDiscoveryService.invalidateEditSchema(issueKey);
                throw e;
            }

            Map<String, Object> out = out();
            out.put("Issue", issue);
            out.put("Success", true);
            return ExtensionResponseFactory.ok(out);
        });
    }

    @CatalogRequest(
            id = "localDomainRequest_7a1e2b3c-0008-4a11-9c01-000000000003",
            name = "Get Issue Details",
            description = "Retrieves full details for one Jira issue by key.",
            area = "Issues",
            type = CatalogRequest.Type.QUERY_SYSTEM,
            tool = true)
    @Field.Desc(name = "Issue", type = "Entity(Issue)", required = false)
    public ExtensionResponse getIssueDetails(
            @Field.Text(name = "Issue Key", required = true, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {}) String issueKey) {
        return audited("GetIssueDetails", () -> {
            Issue issue = issueService.getByKey(issueKey);
            Map<String, Object> out = out();
            out.put("Issue", issue);
            return ExtensionResponseFactory.ok(out);
        });
    }

    private static Map<String, FieldSchema> indexById(List<FieldSchema> schema) {
        Map<String, FieldSchema> byId = new HashMap<>();
        for (FieldSchema f : schema) byId.put(f.fieldId, f);
        return byId;
    }

    /** Merges the "Additional Fields" composite-list input into the payload, coercing per discovered schema. */
    private static void applyAdditionalFields(JsonObject payload, Map<String, FieldSchema> byId,
                                               List<Map<String, Object>> additionalFields) {
        Map<String, String> flat = JiraFieldValueCoercer.toFlatMap(additionalFields);
        for (Map.Entry<String, String> entry : flat.entrySet()) {
            FieldSchema schema = byId.get(entry.getKey());
            var coerced = schema != null ? JiraFieldValueCoercer.coerce(schema, entry.getValue())
                    : new JsonPrimitive(entry.getValue());
            if (coerced != null) payload.add(entry.getKey(), coerced);
        }
    }

    private static Map<String, Object> presenceMarkers(JsonObject payload) {
        Map<String, Object> markers = new HashMap<>();
        for (String key : payload.keySet()) markers.put(key, Boolean.TRUE);
        return markers;
    }
}
