package app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.entities;

import app.krista.extension.impl.anno.Domain;
import app.krista.extension.impl.anno.Entity;
import app.krista.extension.impl.anno.Field;
import app.krista.extension.impl.anno.Searchable;
import app.krista.extension.impl.anno.ToString;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * One field change on a Jira issue's history. Jira's own changelog API nests multiple field changes
 * under one history record; this entity flattens that to one row per field change so each item has a
 * single, simple shape (a nested list-of-entities would be illegal here — see field-types.md).
 */
@Searchable
@Domain(id = "catEntryDomain_a11bb761-5f94-4d6f-86d5-d77e9cb47046",
        name = "ZZZ Delete Me",
        ecosystemId = "catEntryEcosystem_7b848154-eb50-4796-a8c3-4fa51c868c61",
        ecosystemName = "ZZZ Test Sandbox",
        ecosystemVersion = "08ba9a5a-5911-478f-a9fb-c81419fbf5e7")
@Entity(name = "Changelog Entry",
        id = "localDomainEntity_6f3a2b10-1a3e-4c2e-9d2a-1a2b3c4d5e11",
        primaryKey = "Id",
        supportStore = false,
        description = "One field change from a Jira issue's history/changelog.",
        options = {})
public class ChangelogEntry {

    @Field.Text(name = "Id", required = false, description = "Synthesized as '<history id>-<field index>'.")
    public String id;

    @Field.Text(name = "Author Account Id", required = false)
    public String authorAccountId;

    @Field.Text(name = "Author Display Name", required = false)
    public String authorDisplayName;

    @Field.Date(name = "Created", required = false, includeTimeOfDay = true,
            allowPast = true, allowToday = true, allowFuture = false, options = {})
    public Long created;

    @Searchable
    @ToString
    @Field.Text(name = "Field", required = false)
    public String field;

    @Field.Text(name = "Field Type", required = false)
    public String fieldType;

    @Field.Text(name = "From Value", required = false)
    public String fromValue;

    @Field.Text(name = "From Display Value", required = false)
    public String fromDisplayValue;

    @Field.Text(name = "To Value", required = false)
    public String toValue;

    @Field.Text(name = "To Display Value", required = false)
    public String toDisplayValue;

    public Map<String, Object> toFields() {
        Map<String, Object> fieldMap = new LinkedHashMap<>();
        fieldMap.put("Id", id);
        fieldMap.put("Author Account Id", authorAccountId);
        fieldMap.put("Author Display Name", authorDisplayName);
        fieldMap.put("Created", created);
        fieldMap.put("Field", field);
        fieldMap.put("Field Type", fieldType);
        fieldMap.put("From Value", fromValue);
        fieldMap.put("From Display Value", fromDisplayValue);
        fieldMap.put("To Value", toValue);
        fieldMap.put("To Display Value", toDisplayValue);
        return fieldMap;
    }
}
