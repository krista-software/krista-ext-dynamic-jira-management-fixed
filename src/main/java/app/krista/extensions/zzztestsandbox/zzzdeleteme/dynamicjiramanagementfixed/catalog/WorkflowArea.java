package app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog;

import app.krista.extension.executor.ExtensionResponse;
import app.krista.extension.executor.Invoker;
import app.krista.extension.impl.anno.Attribute;
import app.krista.extension.impl.anno.CatalogRequest;
import app.krista.extension.impl.anno.Domain;
import app.krista.extension.impl.anno.Field;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.entities.Issue;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.entities.Transition;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.extresp.ExtensionResponseFactory;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.extresp.TelemetryHelper;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.support.AbstractJiraArea;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.impl.AdfConverter;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.impl.IssueService;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.impl.JiraFieldValueCoercer;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.impl.transformers.JsonUtil;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.impl.transformers.TransitionTransformer;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.integration.JiraApiClient;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;

import javax.inject.Inject;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Section 7C: workflow management. Status is NEVER written directly — only via a validated transition. */
@Domain(id = "catEntryDomain_a11bb761-5f94-4d6f-86d5-d77e9cb47046",
        name = "ZZZ Delete Me",
        ecosystemId = "catEntryEcosystem_7b848154-eb50-4796-a8c3-4fa51c868c61",
        ecosystemName = "ZZZ Test Sandbox",
        ecosystemVersion = "08ba9a5a-5911-478f-a9fb-c81419fbf5e7")
public class WorkflowArea extends AbstractJiraArea {

    private final IssueService issueService;

    @Inject
    public WorkflowArea(JiraApiClient client, TelemetryHelper telemetry, Invoker invoker, IssueService issueService) {
        super(client, telemetry, invoker);
        this.issueService = issueService;
    }

    @CatalogRequest(
            id = "localDomainRequest_7a1e2b3c-000b-4a11-9c01-000000000001",
            name = "Get Available Transitions",
            description = "Lists the workflow transitions currently available from an issue's status.",
            area = "Workflow",
            type = CatalogRequest.Type.QUERY_SYSTEM,
            tool = true)
    @Field.Desc(name = "Transitions", type = "[ Entity(Transition) ]", required = false)
    public ExtensionResponse getAvailableTransitions(
            @Field.Text(name = "Issue Key", required = true, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {}) String issueKey) {
        return audited("GetAvailableTransitions", () -> {
            List<Transition> transitions = fetchTransitions(issueKey);
            Map<String, Object> out = out();
            out.put("Transitions", transitions);
            return ExtensionResponseFactory.ok(out);
        });
    }

    @CatalogRequest(
            id = "localDomainRequest_7a1e2b3c-000b-4a11-9c01-000000000002",
            name = "Transition Issue Status",
            description = "Moves an issue to a new status by executing a validated workflow transition "
                    + "— never by writing the status field directly.",
            area = "Workflow",
            type = CatalogRequest.Type.CHANGE_SYSTEM,
            tool = true)
    @Field.Desc(name = "Issue", type = "Entity(Issue)", required = false)
    @Field.Boolean(name = "Success", required = false)
    @Field.Text(name = "New Status", required = false)
    public ExtensionResponse transitionIssueStatus(
            @Field.Text(name = "Issue Key", required = true, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {}) String issueKey,
            @Field.Text(name = "Transition Name", required = true, attributes = {@Attribute(name = "visualWidth", value = "M")}, options = {}) String transitionName,
            @Field(name = "Comment Text", type = "RichText", required = false, attributes = {}, options = {}) String commentText,
            @Field.Desc(name = "Additional Fields", type = "[ { Key: Text, Value: Text } ]", required = false) List<Map<String, Object>> additionalFields) {
        return audited("TransitionIssueStatus", () -> {
            if (issueKey == null || issueKey.isBlank()) throw new IllegalArgumentException("Issue Key is required.");
            if (transitionName == null || transitionName.isBlank()) throw new IllegalArgumentException("Transition Name is required.");

            List<Transition> available = fetchTransitions(issueKey);
            Transition match = available.stream()
                    .filter(t -> transitionName.trim().equalsIgnoreCase(t.name))
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("'" + transitionName + "' is not a valid transition "
                            + "from this issue's current status. Valid options: "
                            + available.stream().map(t -> t.name).collect(Collectors.joining(", "))));

            JsonObject body = new JsonObject();
            JsonObject transitionRef = new JsonObject();
            transitionRef.addProperty("id", match.id);
            body.add("transition", transitionRef);
            if (Boolean.TRUE.equals(match.hasScreen) && additionalFields != null && !additionalFields.isEmpty()) {
                JsonObject fields = new JsonObject();
                for (Map.Entry<String, String> entry : JiraFieldValueCoercer.toFlatMap(additionalFields).entrySet()) {
                    fields.add(entry.getKey(), new JsonPrimitive(entry.getValue()));
                }
                body.add("fields", fields);
            }
            if (commentText != null && !commentText.isBlank()) {
                JsonObject update = new JsonObject();
                com.google.gson.JsonArray commentOps = new com.google.gson.JsonArray();
                JsonObject addOp = new JsonObject();
                JsonObject commentBody = new JsonObject();
                commentBody.add("body", AdfConverter.toAdf(commentText));
                addOp.add("add", commentBody);
                commentOps.add(addOp);
                update.add("comment", commentOps);
                body.add("update", update);
            }

            client.postNoContent("/issue/" + enc(issueKey.trim()) + "/transitions", body);
            Issue issue = issueService.getByKey(issueKey);
            boolean confirmed = match.toStatusName != null && match.toStatusName.equalsIgnoreCase(issue.status);

            Map<String, Object> out = out();
            out.put("Issue", issue);
            out.put("Success", confirmed);
            out.put("New Status", issue.status);
            return ExtensionResponseFactory.ok(out);
        });
    }

    private List<Transition> fetchTransitions(String issueKey) throws java.io.IOException {
        if (issueKey == null || issueKey.isBlank()) throw new IllegalArgumentException("Issue Key is required.");
        JsonObject response = client.getObject("/issue/" + enc(issueKey.trim()) + "/transitions");
        return TransitionTransformer.transformList(JsonUtil.getArrayOrNull(response, "transitions"));
    }

    private static String enc(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }
}
