package app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog;

import app.krista.extension.executor.ExtensionResponse;
import app.krista.extension.executor.Invoker;
import app.krista.extension.impl.anno.Attribute;
import app.krista.extension.impl.anno.CatalogRequest;
import app.krista.extension.impl.anno.Domain;
import app.krista.extension.impl.anno.Field;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.entities.User;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.extresp.ExtensionResponseFactory;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.extresp.TelemetryHelper;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.support.AbstractJiraArea;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.impl.transformers.UserTransformer;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.integration.JiraApiClient;

import javax.inject.Inject;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

/** Jira user lookups used to resolve/validate assignees and reporters. */
@Domain(id = "catEntryDomain_a11bb761-5f94-4d6f-86d5-d77e9cb47046",
        name = "ZZZ Delete Me",
        ecosystemId = "catEntryEcosystem_7b848154-eb50-4796-a8c3-4fa51c868c61",
        ecosystemName = "ZZZ Test Sandbox",
        ecosystemVersion = "08ba9a5a-5911-478f-a9fb-c81419fbf5e7")
public class UsersArea extends AbstractJiraArea {

    @Inject
    public UsersArea(JiraApiClient client, TelemetryHelper telemetry, Invoker invoker) {
        super(client, telemetry, invoker);
    }

    @CatalogRequest(
            id = "localDomainRequest_7a1e2b3c-0003-4a11-9c01-000000000001",
            name = "Search Jira Users",
            description = "Search for Jira users by name or email — used to validate a user identity "
                    + "before assigning or reassigning a ticket.",
            area = "Users",
            type = CatalogRequest.Type.QUERY_SYSTEM,
            tool = true)
    @Field.Desc(name = "Users", type = "[ Entity(User) ]", required = false)
    @Field(name = "Count", type = "Number", required = false, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {})
    public ExtensionResponse searchJiraUsers(
            @Field.Text(name = "Query", required = false, attributes = {@Attribute(name = "visualWidth", value = "M")}, options = {}) String query,
            @Field(name = "Max Results", type = "Number", required = false, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {}) Double maxResults) {
        return audited("SearchJiraUsers", () -> {
            int size = maxResults != null ? maxResults.intValue() : 50;
            String path = "/user/search?maxResults=" + size
                    + (query != null && !query.isBlank() ? "&query=" + enc(query.trim()) : "&query=.");
            List<User> users = UserTransformer.transformList(client.getArray(path));
            Map<String, Object> out = out();
            out.put("Users", users);
            out.put("Count", (double) users.size());
            return ExtensionResponseFactory.ok(out);
        });
    }

    @CatalogRequest(
            id = "localDomainRequest_7a1e2b3c-0003-4a11-9c01-000000000002",
            name = "Search Assignable Users",
            description = "Lists users who can be assigned a ticket in a given project or issue — used "
                    + "to validate assignment permissions before calling Assign Or Reassign Issue.",
            area = "Users",
            type = CatalogRequest.Type.QUERY_SYSTEM,
            tool = true)
    @Field.Desc(name = "Users", type = "[ Entity(User) ]", required = false)
    @Field(name = "Count", type = "Number", required = false, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {})
    public ExtensionResponse searchAssignableUsers(
            @Field.Text(name = "Project Key", required = false, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {}) String projectKey,
            @Field.Text(name = "Issue Key", required = false, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {}) String issueKey,
            @Field.Text(name = "Query", required = false, attributes = {@Attribute(name = "visualWidth", value = "M")}, options = {}) String query,
            @Field(name = "Max Results", type = "Number", required = false, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {}) Double maxResults) {
        return audited("SearchAssignableUsers", () -> {
            if ((projectKey == null || projectKey.isBlank()) && (issueKey == null || issueKey.isBlank())) {
                throw new IllegalArgumentException("Provide at least one of Project Key or Issue Key to search assignable users.");
            }
            int size = maxResults != null ? maxResults.intValue() : 50;
            StringBuilder path = new StringBuilder("/user/assignable/search?maxResults=").append(size);
            path.append("&query=").append(enc(query != null && !query.isBlank() ? query.trim() : "."));
            if (projectKey != null && !projectKey.isBlank()) path.append("&project=").append(enc(projectKey.trim()));
            if (issueKey != null && !issueKey.isBlank()) path.append("&issueKey=").append(enc(issueKey.trim()));
            List<User> users = UserTransformer.transformList(client.getArray(path.toString()));
            Map<String, Object> out = out();
            out.put("Users", users);
            out.put("Count", (double) users.size());
            return ExtensionResponseFactory.ok(out);
        });
    }

    private static String enc(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }
}
