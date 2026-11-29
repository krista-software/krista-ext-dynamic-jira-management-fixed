package app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.entities;

import app.krista.extension.impl.anno.Domain;
import app.krista.extension.impl.anno.Entity;
import app.krista.extension.impl.anno.Field;
import app.krista.extension.impl.anno.Searchable;
import app.krista.extension.impl.anno.ToString;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * A Jira/Atlassian account — the authenticated caller, a reporter, an assignee, or a search result
 * from a user lookup. Generic business concept (not vendor-specific) so other extensions in this
 * domain can reuse it.
 */
@Searchable
@Domain(id = "catEntryDomain_a11bb761-5f94-4d6f-86d5-d77e9cb47046",
        name = "ZZZ Delete Me",
        ecosystemId = "catEntryEcosystem_7b848154-eb50-4796-a8c3-4fa51c868c61",
        ecosystemName = "ZZZ Test Sandbox",
        ecosystemVersion = "08ba9a5a-5911-478f-a9fb-c81419fbf5e7")
@Entity(name = "User",
        id = "localDomainEntity_6f3a2b10-1a3e-4c2e-9d2a-1a2b3c4d5e01",
        primaryKey = "Account Id",
        supportStore = false,
        description = "A Jira user account. Account Id is referenced by Issue.Reporter Account Id and "
                + "Issue.Assignee Account Id.",
        options = {})
public class User {

    @Searchable
    @Field.Text(name = "Account Id", required = false, description = "Jira accountId — the stable user identifier.")
    public String accountId;

    @Searchable
    @ToString
    @Field.Text(name = "Display Name", required = false, description = "The user's display name.")
    public String displayName;

    @Searchable
    @Field(name = "Email Address", type = "Email", required = false, attributes = {}, options = {})
    public String emailAddress;

    @Field.Boolean(name = "Active", required = false, description = "Whether the account is active.")
    public Boolean active;

    @Field.Text(name = "Time Zone", required = false, description = "The user's configured time zone.")
    public String timeZone;

    public Map<String, Object> toFields() {
        Map<String, Object> fieldMap = new LinkedHashMap<>();
        fieldMap.put("Account Id", accountId);
        fieldMap.put("Display Name", displayName);
        fieldMap.put("Email Address", emailAddress);
        fieldMap.put("Active", active);
        fieldMap.put("Time Zone", timeZone);
        return fieldMap;
    }
}
