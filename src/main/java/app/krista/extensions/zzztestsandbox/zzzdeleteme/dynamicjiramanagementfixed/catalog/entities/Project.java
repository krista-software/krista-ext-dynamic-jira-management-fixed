package app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.entities;

import app.krista.extension.impl.anno.Domain;
import app.krista.extension.impl.anno.Entity;
import app.krista.extension.impl.anno.Field;
import app.krista.extension.impl.anno.Searchable;
import app.krista.extension.impl.anno.ToString;

import java.util.LinkedHashMap;
import java.util.Map;

/** A Jira project. Key is the project key used throughout the extension (e.g. "KE"). */
@Searchable
@Domain(id = "catEntryDomain_a11bb761-5f94-4d6f-86d5-d77e9cb47046",
        name = "ZZZ Delete Me",
        ecosystemId = "catEntryEcosystem_7b848154-eb50-4796-a8c3-4fa51c868c61",
        ecosystemName = "ZZZ Test Sandbox",
        ecosystemVersion = "08ba9a5a-5911-478f-a9fb-c81419fbf5e7")
@Entity(name = "Project",
        id = "localDomainEntity_6f3a2b10-1a3e-4c2e-9d2a-1a2b3c4d5e02",
        primaryKey = "Key",
        supportStore = false,
        description = "A Jira project. Key is referenced by Issue.Project Key.",
        options = {})
public class Project {

    @Field.Text(name = "Id", required = false, description = "Jira's internal numeric project id.")
    public String id;

    @Searchable
    @ToString
    @Field.Text(name = "Key", required = false, description = "The project key, e.g. KE.")
    public String key;

    @Searchable
    @Field.Text(name = "Name", required = false, description = "The project's display name.")
    public String name;

    @Field.Text(name = "Project Type", required = false, description = "e.g. software, business, service_desk.")
    public String projectType;

    @Field.Text(name = "Style", required = false, description = "classic or next-gen (team-managed).")
    public String style;

    @Field.Text(name = "Lead Account Id", required = false)
    public String leadAccountId;

    @Field.Text(name = "Lead Display Name", required = false)
    public String leadDisplayName;

    @Field.Text(name = "Url", required = false, description = "Direct browse URL for the project.")
    public String url;

    public Map<String, Object> toFields() {
        Map<String, Object> fieldMap = new LinkedHashMap<>();
        fieldMap.put("Id", id);
        fieldMap.put("Key", key);
        fieldMap.put("Name", name);
        fieldMap.put("Project Type", projectType);
        fieldMap.put("Style", style);
        fieldMap.put("Lead Account Id", leadAccountId);
        fieldMap.put("Lead Display Name", leadDisplayName);
        fieldMap.put("Url", url);
        return fieldMap;
    }
}
