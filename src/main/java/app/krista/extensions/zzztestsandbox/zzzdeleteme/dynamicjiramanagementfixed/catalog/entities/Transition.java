package app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.entities;

import app.krista.extension.impl.anno.Domain;
import app.krista.extension.impl.anno.Entity;
import app.krista.extension.impl.anno.Field;
import app.krista.extension.impl.anno.Searchable;
import app.krista.extension.impl.anno.ToString;

import java.util.LinkedHashMap;
import java.util.Map;

/** A workflow transition currently available from an issue's current status. */
@Searchable
@Domain(id = "catEntryDomain_a11bb761-5f94-4d6f-86d5-d77e9cb47046",
        name = "ZZZ Delete Me",
        ecosystemId = "catEntryEcosystem_7b848154-eb50-4796-a8c3-4fa51c868c61",
        ecosystemName = "ZZZ Test Sandbox",
        ecosystemVersion = "08ba9a5a-5911-478f-a9fb-c81419fbf5e7")
@Entity(name = "Transition",
        id = "localDomainEntity_6f3a2b10-1a3e-4c2e-9d2a-1a2b3c4d5e10",
        primaryKey = "Id",
        supportStore = false,
        description = "A workflow transition available from an issue's current status.",
        options = {})
public class Transition {

    @Field.Text(name = "Id", required = false)
    public String id;

    @Searchable
    @ToString
    @Field.Text(name = "Name", required = false)
    public String name;

    @Field.Text(name = "To Status Name", required = false)
    public String toStatusName;

    @Field.Text(name = "To Status Category", required = false)
    public String toStatusCategory;

    @Field.Boolean(name = "Has Screen", required = false)
    public Boolean hasScreen;

    @Field.Boolean(name = "Is Available", required = false)
    public Boolean available;

    @Field.Boolean(name = "Is Initial", required = false)
    public Boolean initial;

    @Field.Boolean(name = "Is Global", required = false)
    public Boolean global;

    public Map<String, Object> toFields() {
        Map<String, Object> fieldMap = new LinkedHashMap<>();
        fieldMap.put("Id", id);
        fieldMap.put("Name", name);
        fieldMap.put("To Status Name", toStatusName);
        fieldMap.put("To Status Category", toStatusCategory);
        fieldMap.put("Has Screen", hasScreen);
        fieldMap.put("Is Available", available);
        fieldMap.put("Is Initial", initial);
        fieldMap.put("Is Global", global);
        return fieldMap;
    }
}
