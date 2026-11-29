package app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.entities;

import app.krista.extension.impl.anno.Domain;
import app.krista.extension.impl.anno.Entity;
import app.krista.extension.impl.anno.Field;
import app.krista.extension.impl.anno.Searchable;
import app.krista.extension.impl.anno.ToString;

import java.util.LinkedHashMap;
import java.util.Map;

/** A comment on a Jira issue. */
@Searchable
@Domain(id = "catEntryDomain_a11bb761-5f94-4d6f-86d5-d77e9cb47046",
        name = "ZZZ Delete Me",
        ecosystemId = "catEntryEcosystem_7b848154-eb50-4796-a8c3-4fa51c868c61",
        ecosystemName = "ZZZ Test Sandbox",
        ecosystemVersion = "08ba9a5a-5911-478f-a9fb-c81419fbf5e7")
@Entity(name = "Comment",
        id = "localDomainEntity_6f3a2b10-1a3e-4c2e-9d2a-1a2b3c4d5e09",
        primaryKey = "Id",
        supportStore = false,
        description = "A comment on a Jira issue. Author Account Id references User.Account Id.",
        options = {})
public class Comment {

    @Field.Text(name = "Id", required = false)
    public String id;

    @Field.Text(name = "Author Account Id", required = false)
    public String authorAccountId;

    @ToString
    @Field.Text(name = "Author Display Name", required = false)
    public String authorDisplayName;

    @Field(name = "Body", type = "RichText", required = false, attributes = {}, options = {})
    public String body;

    @Field.Date(name = "Created", required = false, includeTimeOfDay = true,
            allowPast = true, allowToday = true, allowFuture = false, options = {})
    public Long created;

    @Field.Date(name = "Updated", required = false, includeTimeOfDay = true,
            allowPast = true, allowToday = true, allowFuture = false, options = {})
    public Long updated;

    @Field.Text(name = "Visibility Role", required = false, description = "Jira project role/group this comment is restricted to, if any.")
    public String visibilityRole;

    public Map<String, Object> toFields() {
        Map<String, Object> fieldMap = new LinkedHashMap<>();
        fieldMap.put("Id", id);
        fieldMap.put("Author Account Id", authorAccountId);
        fieldMap.put("Author Display Name", authorDisplayName);
        fieldMap.put("Body", body);
        fieldMap.put("Created", created);
        fieldMap.put("Updated", updated);
        fieldMap.put("Visibility Role", visibilityRole);
        return fieldMap;
    }
}
