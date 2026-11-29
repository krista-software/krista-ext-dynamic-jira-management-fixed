package app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog;

import app.krista.extension.executor.ExtensionResponse;
import app.krista.extension.executor.Invoker;
import app.krista.extension.impl.anno.Attribute;
import app.krista.extension.impl.anno.CatalogRequest;
import app.krista.extension.impl.anno.Domain;
import app.krista.extension.impl.anno.Field;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.entities.Comment;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.extresp.ExtensionResponseFactory;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.extresp.TelemetryHelper;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.support.AbstractJiraArea;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.impl.AdfConverter;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.impl.transformers.CommentTransformer;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.impl.transformers.JsonUtil;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.integration.JiraApiClient;
import com.google.gson.JsonObject;

import javax.inject.Inject;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

/** Section 7B: add/retrieve comments. */
@Domain(id = "catEntryDomain_a11bb761-5f94-4d6f-86d5-d77e9cb47046",
        name = "ZZZ Delete Me",
        ecosystemId = "catEntryEcosystem_7b848154-eb50-4796-a8c3-4fa51c868c61",
        ecosystemName = "ZZZ Test Sandbox",
        ecosystemVersion = "08ba9a5a-5911-478f-a9fb-c81419fbf5e7")
public class CommentsArea extends AbstractJiraArea {

    @Inject
    public CommentsArea(JiraApiClient client, TelemetryHelper telemetry, Invoker invoker) {
        super(client, telemetry, invoker);
    }

    @CatalogRequest(
            id = "localDomainRequest_7a1e2b3c-000a-4a11-9c01-000000000001",
            name = "Add Comment",
            description = "Adds a comment to a Jira issue, optionally restricted to a project role/group.",
            area = "Comments",
            type = CatalogRequest.Type.CHANGE_SYSTEM,
            tool = true)
    @Field.Desc(name = "Comment", type = "Entity(Comment)", required = false)
    public ExtensionResponse addComment(
            @Field.Text(name = "Issue Key", required = true, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {}) String issueKey,
            @Field(name = "Comment Text", type = "RichText", required = true, attributes = {}, options = {}) String commentText,
            @Field.Text(name = "Visibility Role", required = false, attributes = {@Attribute(name = "visualWidth", value = "M")}, options = {}) String visibilityRole) {
        return audited("AddComment", () -> {
            if (issueKey == null || issueKey.isBlank()) throw new IllegalArgumentException("Issue Key is required.");
            if (commentText == null || commentText.isBlank()) throw new IllegalArgumentException("Comment Text is required.");
            JsonObject body = new JsonObject();
            body.add("body", AdfConverter.toAdf(commentText));
            if (visibilityRole != null && !visibilityRole.isBlank()) {
                JsonObject visibility = new JsonObject();
                visibility.addProperty("type", "role");
                visibility.addProperty("value", visibilityRole.trim());
                body.add("visibility", visibility);
            }
            Comment comment = CommentTransformer.transform(client.postObject("/issue/" + enc(issueKey.trim()) + "/comment", body));
            Map<String, Object> out = out();
            out.put("Comment", comment);
            return ExtensionResponseFactory.ok(out);
        });
    }

    @CatalogRequest(
            id = "localDomainRequest_7a1e2b3c-000a-4a11-9c01-000000000002",
            name = "Get Comments",
            description = "Retrieves comments on a Jira issue with pagination and ordering.",
            area = "Comments",
            type = CatalogRequest.Type.QUERY_SYSTEM,
            tool = true)
    @Field.Desc(name = "Comments", type = "[ Entity(Comment) ]", required = false)
    @Field(name = "Count", type = "Number", required = false, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {})
    @Field.Boolean(name = "Has More", required = false)
    public ExtensionResponse getComments(
            @Field.Text(name = "Issue Key", required = true, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {}) String issueKey,
            @Field(name = "Start At", type = "Number", required = false, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {}) Double startAt,
            @Field(name = "Max Results", type = "Number", required = false, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {}) Double maxResults,
            @Field.Text(name = "Order By", required = false, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {}) String orderBy) {
        return audited("GetComments", () -> {
            if (issueKey == null || issueKey.isBlank()) throw new IllegalArgumentException("Issue Key is required.");
            long start = startAt != null ? startAt.longValue() : 0;
            int size = maxResults != null ? maxResults.intValue() : 50;
            StringBuilder path = new StringBuilder("/issue/").append(enc(issueKey.trim())).append("/comment?startAt=").append(start).append("&maxResults=").append(size);
            if (orderBy != null && !orderBy.isBlank()) path.append("&orderBy=").append(enc(orderBy.trim()));
            JsonObject response = client.getObject(path.toString());
            List<Comment> comments = CommentTransformer.transformList(JsonUtil.getArrayOrNull(response, "comments"));
            Double total = numberOrNull(response, "total");
            Map<String, Object> out = out();
            out.put("Comments", comments);
            out.put("Count", (double) comments.size());
            out.put("Has More", total != null && (start + comments.size()) < total);
            return ExtensionResponseFactory.ok(out);
        });
    }

    @CatalogRequest(
            id = "localDomainRequest_7a1e2b3c-000a-4a11-9c01-000000000003",
            name = "Get Latest N Comments",
            description = "Retrieves the most recent N comments on a Jira issue, newest first.",
            area = "Comments",
            type = CatalogRequest.Type.QUERY_SYSTEM,
            tool = true)
    @Field.Desc(name = "Comments", type = "[ Entity(Comment) ]", required = false)
    public ExtensionResponse getLatestNComments(
            @Field.Text(name = "Issue Key", required = true, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {}) String issueKey,
            @Field(name = "Count", type = "Number", required = false, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {}) Double count) {
        return audited("GetLatestNComments", () -> {
            if (issueKey == null || issueKey.isBlank()) throw new IllegalArgumentException("Issue Key is required.");
            int size = count != null ? count.intValue() : 5;
            String path = "/issue/" + enc(issueKey.trim()) + "/comment?maxResults=" + size + "&orderBy=-created";
            JsonObject response = client.getObject(path);
            List<Comment> comments = CommentTransformer.transformList(JsonUtil.getArrayOrNull(response, "comments"));
            Map<String, Object> out = out();
            out.put("Comments", comments);
            return ExtensionResponseFactory.ok(out);
        });
    }

    private static Double numberOrNull(JsonObject j, String key) {
        try {
            return j != null && j.has(key) && !j.get(key).isJsonNull() ? j.get(key).getAsDouble() : null;
        } catch (Exception e) {
            return null;
        }
    }

    private static String enc(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }
}
