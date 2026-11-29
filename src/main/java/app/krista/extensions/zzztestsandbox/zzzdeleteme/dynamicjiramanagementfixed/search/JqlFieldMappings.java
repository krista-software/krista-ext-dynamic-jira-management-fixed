package app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.search;

import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.search.core.FieldMappingRegistry;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.search.core.FieldType;

/** Step-0 mapping table for the Issue entity (the only entity-search-enabled entity in this build). */
public final class JqlFieldMappings {

    public static final String ISSUE = "issue";

    private JqlFieldMappings() {}

    public static FieldMappingRegistry build() {
        FieldMappingRegistry registry = new FieldMappingRegistry();
        registry.register(ISSUE, "Key", "key", FieldType.IDENTITY);
        registry.register(ISSUE, "Project Key", "project", FieldType.IDENTITY);
        registry.register(ISSUE, "Issue Type", "issuetype", FieldType.EXACT);
        registry.register(ISSUE, "Summary", "summary", FieldType.TEXT);
        registry.register(ISSUE, "Status", "status", FieldType.EXACT);
        registry.register(ISSUE, "Priority", "priority", FieldType.EXACT);
        registry.register(ISSUE, "Reporter Account Id", "reporter", FieldType.IDENTITY);
        registry.register(ISSUE, "Assignee Account Id", "assignee", FieldType.IDENTITY);
        registry.register(ISSUE, "Labels", "labels", FieldType.EXACT);
        registry.register(ISSUE, "Resolution", "resolution", FieldType.EXACT);
        registry.register(ISSUE, "Created", "created", FieldType.DATE);
        registry.register(ISSUE, "Updated", "updated", FieldType.DATE);
        registry.register(ISSUE, "Due Date", "duedate", FieldType.DATE);

        registry.registerOrderBy(ISSUE, "Key", "key");
        registry.registerOrderBy(ISSUE, "Summary", "summary");
        registry.registerOrderBy(ISSUE, "Status", "status");
        registry.registerOrderBy(ISSUE, "Priority", "priority");
        registry.registerOrderBy(ISSUE, "Created", "created");
        registry.registerOrderBy(ISSUE, "Updated", "updated");
        registry.registerOrderBy(ISSUE, "Due Date", "duedate");
        return registry;
    }
}
