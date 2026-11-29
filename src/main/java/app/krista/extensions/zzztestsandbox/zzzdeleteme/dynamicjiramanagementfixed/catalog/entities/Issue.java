package app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.entities;

import app.krista.extension.impl.anno.Domain;
import app.krista.extension.impl.anno.Entity;
import app.krista.extension.impl.anno.Field;
import app.krista.extension.impl.anno.Searchable;
import app.krista.extension.impl.anno.ToString;
import app.krista.model.base.FreeForm;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A Jira issue/ticket — the central, entity-search-enabled domain object of this extension. Custom
 * Fields is FreeForm because the set of custom fields genuinely differs per project/issue type, which
 * is the whole premise of the dynamic-schema requirement this extension is built around.
 */
@Searchable
@Domain(id = "catEntryDomain_a11bb761-5f94-4d6f-86d5-d77e9cb47046",
        name = "ZZZ Delete Me",
        ecosystemId = "catEntryEcosystem_7b848154-eb50-4796-a8c3-4fa51c868c61",
        ecosystemName = "ZZZ Test Sandbox",
        ecosystemVersion = "08ba9a5a-5911-478f-a9fb-c81419fbf5e7")
@Entity(name = "Issue",
        id = "localDomainEntity_6f3a2b10-1a3e-4c2e-9d2a-1a2b3c4d5e08",
        primaryKey = "Key",
        supportStore = true,
        description = "A Jira issue/ticket. Project Key references Project.Key; Reporter/Assignee "
                + "Account Id reference User.Account Id.",
        options = {})
public class Issue {

    @Field.Text(name = "Id", required = false, description = "Jira's internal numeric issue id.")
    public String id;

    @Searchable
    @ToString
    @Field.Text(name = "Key", required = false, description = "The issue key, e.g. KE-123.")
    public String key;

    @Field.Text(name = "Url", required = false, description = "Direct browse URL for the issue.")
    public String url;

    @Searchable
    @Field.Text(name = "Project Key", required = false)
    public String projectKey;

    @Searchable
    @Field.Text(name = "Issue Type", required = false)
    public String issueType;

    @Searchable
    @Field.Text(name = "Summary", required = false)
    public String summary;

    @Field(name = "Description", type = "RichText", required = false, attributes = {}, options = {})
    public String description;

    @Searchable
    @Field.Text(name = "Status", required = false)
    public String status;

    @Searchable
    @Field.Text(name = "Priority", required = false)
    public String priority;

    @Searchable
    @Field.Text(name = "Reporter Account Id", required = false)
    public String reporterAccountId;

    @Field.Text(name = "Reporter Display Name", required = false)
    public String reporterDisplayName;

    @Searchable
    @Field.Text(name = "Assignee Account Id", required = false)
    public String assigneeAccountId;

    @Field.Text(name = "Assignee Display Name", required = false)
    public String assigneeDisplayName;

    @Field.Desc(name = "Labels", type = "[ Text ]", required = false)
    public List<String> labels;

    @Field.Desc(name = "Components", type = "[ { Id: Text, Name: Text } ]", required = false)
    public List<Map<String, Object>> components;

    @Field.Desc(name = "Fix Versions", type = "[ { Id: Text, Name: Text } ]", required = false)
    public List<Map<String, Object>> fixVersions;

    @Searchable
    @Field.Date(name = "Created", required = false, includeTimeOfDay = true,
            allowPast = true, allowToday = true, allowFuture = false, options = {})
    public Long created;

    @Searchable
    @Field.Date(name = "Updated", required = false, includeTimeOfDay = true,
            allowPast = true, allowToday = true, allowFuture = false, options = {})
    public Long updated;

    @Field.Date(name = "Due Date", required = false, includeTimeOfDay = false,
            allowPast = true, allowToday = true, allowFuture = true, options = {})
    public Long dueDate;

    @Field.Text(name = "Resolution", required = false)
    public String resolution;

    @Field(name = "Custom Fields", type = "FreeForm", required = false, attributes = {}, options = {})
    public FreeForm customFields;

    public Map<String, Object> toFields() {
        Map<String, Object> fieldMap = new LinkedHashMap<>();
        fieldMap.put("Id", id);
        fieldMap.put("Key", key);
        fieldMap.put("Url", url);
        fieldMap.put("Project Key", projectKey);
        fieldMap.put("Issue Type", issueType);
        fieldMap.put("Summary", summary);
        fieldMap.put("Description", description);
        fieldMap.put("Status", status);
        fieldMap.put("Priority", priority);
        fieldMap.put("Reporter Account Id", reporterAccountId);
        fieldMap.put("Reporter Display Name", reporterDisplayName);
        fieldMap.put("Assignee Account Id", assigneeAccountId);
        fieldMap.put("Assignee Display Name", assigneeDisplayName);
        fieldMap.put("Labels", labels);
        fieldMap.put("Components", components);
        fieldMap.put("Fix Versions", fixVersions);
        fieldMap.put("Created", created);
        fieldMap.put("Updated", updated);
        fieldMap.put("Due Date", dueDate);
        fieldMap.put("Resolution", resolution);
        fieldMap.put("Custom Fields", customFields);
        return fieldMap;
    }
}
