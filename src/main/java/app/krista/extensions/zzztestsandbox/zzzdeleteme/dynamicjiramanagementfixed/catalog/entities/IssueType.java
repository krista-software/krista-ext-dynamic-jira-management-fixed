package app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.entities;

import app.krista.extension.impl.anno.Domain;
import app.krista.extension.impl.anno.Entity;
import app.krista.extension.impl.anno.Field;
import app.krista.extension.impl.anno.Searchable;
import app.krista.extension.impl.anno.ToString;

import java.util.LinkedHashMap;
import java.util.Map;

/** An issue type available on a Jira project (e.g. Bug, Task, Story). */
@Searchable
@Domain(id = "catEntryDomain_a11bb761-5f94-4d6f-86d5-d77e9cb47046",
        name = "ZZZ Delete Me",
        ecosystemId = "catEntryEcosystem_7b848154-eb50-4796-a8c3-4fa51c868c61",
        ecosystemName = "ZZZ Test Sandbox",
        ecosystemVersion = "08ba9a5a-5911-478f-a9fb-c81419fbf5e7")
@Entity(name = "Issue Type",
        id = "localDomainEntity_6f3a2b10-1a3e-4c2e-9d2a-1a2b3c4d5e03",
        primaryKey = "Id",
        supportStore = false,
        description = "An issue type (Bug, Task, Story, ...) scoped to a project.",
        options = {})
public class IssueType {

    @Field.Text(name = "Id", required = false)
    public String id;

    @Searchable
    @ToString
    @Field.Text(name = "Name", required = false)
    public String name;

    @Field(name = "Description", type = "Paragraph", required = false, attributes = {}, options = {})
    public String description;

    @Field.Boolean(name = "Is Subtask", required = false)
    public Boolean subtask;

    @Field.Text(name = "Icon Url", required = false)
    public String iconUrl;

    public Map<String, Object> toFields() {
        Map<String, Object> fieldMap = new LinkedHashMap<>();
        fieldMap.put("Id", id);
        fieldMap.put("Name", name);
        fieldMap.put("Description", description);
        fieldMap.put("Is Subtask", subtask);
        fieldMap.put("Icon Url", iconUrl);
        return fieldMap;
    }
}
