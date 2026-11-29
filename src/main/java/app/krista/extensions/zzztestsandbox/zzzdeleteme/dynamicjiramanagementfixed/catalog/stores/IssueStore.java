package app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.stores;

import app.krista.extension.executor.QueryClause;
import app.krista.extension.executor.SearchCondition;
import app.krista.extension.executor.SearchQuery;
import app.krista.extension.util.EntityStore;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.entities.Issue;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.impl.IssueService;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.impl.transformers.IssueTransformer;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.integration.JiraApiClient;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.search.JqlFieldMappings;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.search.JqlQueryBuilder;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.search.core.FieldMappingRegistry;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import org.jvnet.hk2.annotations.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.inject.Inject;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * The EntityStore IS the search implementation for Issue (the one entity in this build with
 * {@code supportStore = true}) — the 12-step template from entity-search-implementation, adapted for
 * Jira's JQL dialect (see JqlQueryBuilder) instead of a SOQL/OData backend.
 *
 * Pagination note: Jira's current enhanced search (/search/jql) is cursor/nextPageToken-based, not
 * offset-based — this store always starts from the first page for a given query (pageIndex is not
 * translated into a Jira page offset). That is a correct, honest limitation for KME's generic
 * entity-resolution use of this store; deep, explicit pagination is exposed properly through the
 * dedicated "Search Jira Issues (JQL)" catalog request, which surfaces the real nextPageToken.
 */
@Service
public class IssueStore implements EntityStore<Issue> {

    private static final Logger LOGGER = LoggerFactory.getLogger(IssueStore.class);
    private static final FieldMappingRegistry REGISTRY = JqlFieldMappings.build();
    private static final JqlQueryBuilder QUERY_BUILDER = new JqlQueryBuilder(REGISTRY);

    private final JiraApiClient client;
    private final IssueService issueService;

    @Inject
    public IssueStore(JiraApiClient client, IssueService issueService) {
        this.client = client;
        this.issueService = issueService;
    }

    @Override
    public Issue create(Map<String, Object> entityAttributeFields) throws IOException {
        if (entityAttributeFields == null || entityAttributeFields.isEmpty()) {
            LOGGER.warn("Issue create: attribute field map is null/empty");
            return null;
        }
        try {
            return issueService.createFromJiraFields(basicFieldsFromEntityMap(entityAttributeFields));
        } catch (IllegalArgumentException e) {
            LOGGER.error("Issue create failed: {}", e.getMessage(), e);
            return null;
        }
    }

    @Override
    public Issue get(String primaryKey) throws IOException {
        if (primaryKey == null || primaryKey.isEmpty()) {
            LOGGER.warn("Issue get: primary key is null/empty");
            return null;
        }
        try {
            return issueService.getByKey(primaryKey.trim());
        } catch (IllegalArgumentException e) {
            LOGGER.error("Issue get failed: {}", e.getMessage(), e);
            return null;
        }
    }

    @Override
    public Issue update(Issue entity) throws IOException {
        if (entity == null || entity.key == null || entity.key.isBlank()) {
            LOGGER.warn("Issue update: entity or key is null/blank");
            return null;
        }
        try {
            return issueService.updateFromJiraFields(entity.key, basicFieldsFromEntity(entity));
        } catch (IllegalArgumentException e) {
            LOGGER.error("Issue update failed: {}", e.getMessage(), e);
            return null;
        }
    }

    @Override
    public void delete(String primaryKey) throws IOException {
        if (primaryKey == null || primaryKey.isEmpty()) {
            throw new IllegalArgumentException("Issue Key is required for deletion. Provide the key of the issue to delete.");
        }
        issueService.deleteIssue(primaryKey.trim());
    }

    @Override
    public boolean contains(String primaryKey) throws IOException {
        return primaryKey != null && !primaryKey.isEmpty() && get(primaryKey) != null;
    }

    @Override
    public List<Issue> search(SearchQuery searchQuery, long pageIndex, int pageSize) throws IOException {
        int size = pageSize <= 0 ? 50 : pageSize;
        try {
            if (searchQuery == null || searchQuery.getSearchConditions() == null
                    || searchQuery.getSearchConditions().isEmpty()) {
                return page("", size);
            }
            List<SearchCondition> conditions = searchQuery.getSearchConditions();
            List<QueryClause> clauses = searchQuery.getQueryClauses();

            for (SearchCondition sc : conditions) {
                if ("Key".equalsIgnoreCase(sc.getFieldName()) && sc.getOperator() == SearchCondition.Operator.equals
                        && sc.getOperand() != null) {
                    String key = String.valueOf(sc.getOperand()).trim();
                    if (!key.isEmpty()) {
                        Issue issue = get(key);
                        return issue != null ? List.of(issue) : List.of();
                    }
                }
            }

            JqlQueryBuilder.BuildResult result = QUERY_BUILDER.build(JqlFieldMappings.ISSUE, conditions);
            if (!result.droppedFields().isEmpty()) {
                LOGGER.info("Issue search: skipped unmapped/invalid fields {}", result.droppedFields());
            }
            String orderBy = QUERY_BUILDER.orderBy(JqlFieldMappings.ISSUE, clauses);
            String jql = result.jql();
            if (jql.isEmpty() && orderBy.isEmpty()) {
                return page("", size);
            }
            String full = orderBy.isEmpty() ? jql : (jql.isEmpty() ? orderBy : jql + " " + orderBy);
            return page(full, size);
        } catch (Exception e) {
            LOGGER.error("Issue search failed", e);
            return List.of();
        }
    }

    private List<Issue> page(String jql, int size) throws IOException {
        JsonObject body = new JsonObject();
        body.addProperty("jql", jql == null ? "" : jql);
        body.addProperty("maxResults", size);
        JsonObject response = client.postObject("/search/jql", body);
        JsonArray issues = response.has("issues") && response.get("issues").isJsonArray()
                ? response.getAsJsonArray("issues") : new JsonArray();
        return IssueTransformer.transformList(issues);
    }

    @Override
    public List<Issue> search(List<SearchCondition> conditions, long pageIndex, int pageSize) {
        return List.of(); // legacy overload — the SearchQuery overload is the entry point
    }

    @Override
    public long count(List<SearchCondition> conditions) {
        return 0; // Jira's /search/jql does not return a cheap total without fetching
    }

    @Override
    public List<String> lookup(Map<String, Object> fields, List<String> fieldNames) {
        return List.of();
    }

    /** Minimal field mapping for generic KME entity-store create — the dedicated Create/Update Jira
     * Issue catalog requests are the full dynamic-schema-driven pathway; this covers the common fields
     * a generic entity-create would plausibly supply. */
    private JsonObject basicFieldsFromEntityMap(Map<String, Object> fields) {
        JsonObject payload = new JsonObject();
        putIfPresent(payload, fields, "Project Key", "project", true);
        putIfPresent(payload, fields, "Issue Type", "issuetype", true);
        putStringIfPresent(payload, fields, "Summary", "summary");
        if (fields.get("Description") != null) {
            payload.add("description", app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.impl.AdfConverter
                    .toAdf(String.valueOf(fields.get("Description"))));
        }
        putIfPresent(payload, fields, "Priority", "priority", true);
        return payload;
    }

    private JsonObject basicFieldsFromEntity(Issue entity) {
        JsonObject payload = new JsonObject();
        if (entity.summary != null) payload.addProperty("summary", entity.summary);
        if (entity.description != null) {
            payload.add("description", app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.impl.AdfConverter
                    .toAdf(entity.description));
        }
        if (entity.priority != null) {
            JsonObject priority = new JsonObject();
            priority.addProperty("name", entity.priority);
            payload.add("priority", priority);
        }
        return payload;
    }

    private void putStringIfPresent(JsonObject payload, Map<String, Object> fields, String entityField, String jiraField) {
        Object value = fields.get(entityField);
        if (value != null) payload.add(jiraField, new JsonPrimitive(String.valueOf(value)));
    }

    /** value becomes {"key": value} (project) or {"name": value} (issuetype/priority). */
    private void putIfPresent(JsonObject payload, Map<String, Object> fields, String entityField, String jiraField, boolean asRef) {
        Object value = fields.get(entityField);
        if (value == null) return;
        if (!asRef) {
            payload.add(jiraField, new JsonPrimitive(String.valueOf(value)));
            return;
        }
        JsonObject ref = new JsonObject();
        ref.addProperty("project".equals(jiraField) ? "key" : "name", String.valueOf(value));
        payload.add(jiraField, ref);
    }
}
