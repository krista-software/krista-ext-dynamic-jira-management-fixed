package app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.impl.transformers;

import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.entities.Issue;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.impl.AdfConverter;
import app.krista.model.base.FreeForm;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.impl.transformers.JsonUtil.*;

public final class IssueTransformer {
    private IssueTransformer() {}

    public static Issue transform(JsonObject json) {
        if (json == null) return null;
        JsonObject fields = getObjectOrNull(json, "fields");
        if (fields == null) fields = new JsonObject();

        Issue issue = new Issue();
        issue.id = getStringOrNull(json, "id");
        issue.key = getStringOrNull(json, "key");
        issue.url = ProjectTransformer.browseUrlFromSelf(getStringOrNull(json, "self"), issue.key);

        JsonObject project = getObjectOrNull(fields, "project");
        issue.projectKey = project == null ? null : getStringOrNull(project, "key");

        JsonObject issueType = getObjectOrNull(fields, "issuetype");
        issue.issueType = issueType == null ? null : getStringOrNull(issueType, "name");

        issue.summary = getStringOrNull(fields, "summary");
        issue.description = AdfConverter.toPlainText(getObjectOrNull(fields, "description"));

        JsonObject status = getObjectOrNull(fields, "status");
        issue.status = status == null ? null : getStringOrNull(status, "name");

        JsonObject priority = getObjectOrNull(fields, "priority");
        issue.priority = priority == null ? null : getStringOrNull(priority, "name");

        issue.reporterAccountId = getNestedString(fields, "reporter", "accountId");
        issue.reporterDisplayName = getNestedString(fields, "reporter", "displayName");
        issue.assigneeAccountId = getNestedString(fields, "assignee", "accountId");
        issue.assigneeDisplayName = getNestedString(fields, "assignee", "displayName");

        issue.labels = getStringListOrNull(fields, "labels");
        issue.components = getIdNameListOrNull(fields, "components");
        issue.fixVersions = getIdNameListOrNull(fields, "fixVersions");

        issue.created = getEpochMillisOrNull(fields, "created");
        issue.updated = getEpochMillisOrNull(fields, "updated");
        issue.dueDate = getEpochMillisOrNull(fields, "duedate");

        JsonObject resolution = getObjectOrNull(fields, "resolution");
        issue.resolution = resolution == null ? null : getStringOrNull(resolution, "name");

        issue.customFields = collectCustomFields(fields);
        return issue;
    }

    public static List<Issue> transformList(JsonArray array) {
        List<Issue> out = new ArrayList<>();
        if (array == null) return out;
        for (JsonElement el : array) {
            if (el.isJsonObject()) {
                Issue issue = transform(el.getAsJsonObject());
                if (issue != null) out.add(issue);
            }
        }
        return out;
    }

    /** Every fields.customfield_* entry not otherwise modeled as a named scalar — genuinely dynamic per project. */
    private static FreeForm collectCustomFields(JsonObject fields) {
        FreeForm freeForm = new FreeForm();
        boolean any = false;
        for (Map.Entry<String, JsonElement> entry : fields.entrySet()) {
            if (!entry.getKey().startsWith("customfield_")) continue;
            JsonElement value = entry.getValue();
            if (value == null || value.isJsonNull()) continue;
            String rendered = value.isJsonPrimitive() ? value.getAsString() : value.toString();
            freeForm.put(entry.getKey(), "Text", rendered);
            any = true;
        }
        return any ? freeForm : null;
    }
}
