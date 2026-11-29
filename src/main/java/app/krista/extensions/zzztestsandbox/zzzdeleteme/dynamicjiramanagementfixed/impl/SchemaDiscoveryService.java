package app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.impl;

import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.entities.FieldSchema;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.impl.transformers.FieldSchemaTransformer;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.impl.transformers.JsonUtil;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.integration.JiraApiClient;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.integration.JiraSchemaCache;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import org.jvnet.hk2.annotations.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.inject.Inject;
import java.io.IOException;
import java.util.List;

/**
 * Orchestrates the dynamic schema-discovery requirement: resolves an issue-type name to its id, calls
 * Jira's create/edit metadata endpoints, enriches select-style custom fields whose allowed values are
 * not already inlined (via the field-context/option endpoints), and serves results from
 * {@link JiraSchemaCache} keyed by Project Key + Issue Type (create) or Issue Key (edit).
 */
@Service
public class SchemaDiscoveryService {

    private static final Logger LOG = LoggerFactory.getLogger(SchemaDiscoveryService.class);

    private final JiraApiClient client;
    private final JiraSchemaCache cache;

    @Inject
    public SchemaDiscoveryService(JiraApiClient client, JiraSchemaCache cache) {
        this.client = client;
        this.cache = cache;
    }

    public List<FieldSchema> discoverCreateFieldSchema(String projectKey, String issueTypeName) throws IOException {
        if (projectKey == null || projectKey.isBlank()) {
            throw new IllegalArgumentException("Project Key is required.");
        }
        if (issueTypeName == null || issueTypeName.isBlank()) {
            throw new IllegalArgumentException("Issue Type is required.");
        }
        String key = JiraSchemaCache.createKey(projectKey, issueTypeName);
        List<FieldSchema> cached = cache.get(key);
        if (cached != null) return cached;

        String issueTypeId = resolveIssueTypeId(projectKey, issueTypeName);
        JsonObject response = client.getObject("/issue/createmeta/" + enc(projectKey) + "/issuetypes/" + enc(issueTypeId));
        JsonArray values = JsonUtil.getArrayOrNull(response, "values");
        List<FieldSchema> fields = FieldSchemaTransformer.transformCreateMetaList(values);
        enrichAllowedValues(fields);
        cache.put(key, fields);
        return fields;
    }

    public List<FieldSchema> discoverEditFieldSchema(String issueKey) throws IOException {
        if (issueKey == null || issueKey.isBlank()) {
            throw new IllegalArgumentException("Issue Key is required.");
        }
        String key = JiraSchemaCache.editKey(issueKey);
        List<FieldSchema> cached = cache.get(key);
        if (cached != null) return cached;

        JsonObject response = client.getObject("/issue/" + enc(issueKey) + "/editmeta");
        JsonObject fieldsByKey = JsonUtil.getObjectOrNull(response, "fields");
        List<FieldSchema> fields = FieldSchemaTransformer.transformEditMetaMap(fieldsByKey);
        enrichAllowedValues(fields);
        cache.put(key, fields);
        return fields;
    }

    public void invalidateCreateSchema(String projectKey, String issueTypeName) {
        cache.invalidate(JiraSchemaCache.createKey(projectKey, issueTypeName));
    }

    public void invalidateEditSchema(String issueKey) {
        cache.invalidate(JiraSchemaCache.editKey(issueKey));
    }

    /** Resolves an issue-type display name (or a literal numeric id) to the id createmeta needs. */
    private String resolveIssueTypeId(String projectKey, String issueTypeName) throws IOException {
        JsonObject response = client.getObject("/issue/createmeta/" + enc(projectKey) + "/issuetypes");
        JsonArray values = JsonUtil.getArrayOrNull(response, "values");
        if (values != null) {
            for (var el : values) {
                if (!el.isJsonObject()) continue;
                JsonObject issueType = el.getAsJsonObject();
                String id = JsonUtil.getStringOrNull(issueType, "id");
                String name = JsonUtil.getStringOrNull(issueType, "name");
                if (issueTypeName.equalsIgnoreCase(name) || issueTypeName.equals(id)) {
                    return id;
                }
            }
        }
        throw new IllegalArgumentException("Issue Type '" + issueTypeName + "' is not available on project '"
                + projectKey + "'. Call Get Issue Types For Project to see the valid options.");
    }

    /**
     * Best-effort: for a select/multi-select custom field whose createmeta entry did not inline
     * allowedValues, fetch them via the field-context/option endpoints. Never fails discovery as a
     * whole — a lookup failure just leaves that one field's Allowed Values empty.
     */
    private void enrichAllowedValues(List<FieldSchema> fields) {
        for (FieldSchema field : fields) {
            if (field.allowedValues != null || !Boolean.TRUE.equals(field.customField)) continue;
            boolean selectLike = "option".equals(field.fieldType)
                    || ("array".equals(field.fieldType) && field.customFieldType != null
                        && field.customFieldType.toLowerCase().contains("select"));
            if (!selectLike) continue;
            try {
                JsonObject contexts = client.getObject("/field/" + enc(field.fieldId) + "/context");
                JsonArray contextValues = JsonUtil.getArrayOrNull(contexts, "values");
                if (contextValues == null || contextValues.isEmpty()) continue;
                String contextId = JsonUtil.getStringOrNull(contextValues.get(0).getAsJsonObject(), "id");
                if (contextId == null) continue;
                JsonObject options = client.getObject("/field/" + enc(field.fieldId) + "/context/" + enc(contextId) + "/option");
                JsonArray optionValues = JsonUtil.getArrayOrNull(options, "values");
                if (optionValues != null) {
                    field.allowedValues = JsonUtil.toFreeForm(optionValues);
                }
            } catch (Exception e) {
                LOG.debug("Could not enrich allowed values for field {}: {}", field.fieldId, e.getMessage());
            }
        }
    }

    private static String enc(String s) {
        return java.net.URLEncoder.encode(s, java.nio.charset.StandardCharsets.UTF_8);
    }
}
