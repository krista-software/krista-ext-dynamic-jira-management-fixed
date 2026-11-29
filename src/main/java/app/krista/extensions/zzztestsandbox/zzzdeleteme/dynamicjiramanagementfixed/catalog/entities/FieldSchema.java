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
 * One discovered field definition for a specific project + issue type (create) or a specific issue
 * (edit) context — the central entity of the dynamic schema-discovery requirement. Default Value and
 * Allowed Values are FreeForm because their shape genuinely varies by Jira field type (a plain string
 * for a text field, {@code {accountId}} for a user picker, an array of {@code {id, value}} for a
 * multi-select) — this is not a shortcut, it is the one place in this extension where the vendor
 * payload is truly caller-defined/dynamic.
 */
@Searchable
@Domain(id = "catEntryDomain_a11bb761-5f94-4d6f-86d5-d77e9cb47046",
        name = "ZZZ Delete Me",
        ecosystemId = "catEntryEcosystem_7b848154-eb50-4796-a8c3-4fa51c868c61",
        ecosystemName = "ZZZ Test Sandbox",
        ecosystemVersion = "08ba9a5a-5911-478f-a9fb-c81419fbf5e7")
@Entity(name = "Field Schema",
        id = "localDomainEntity_6f3a2b10-1a3e-4c2e-9d2a-1a2b3c4d5e07",
        primaryKey = "Field Id",
        supportStore = false,
        description = "A single field's discovered metadata (requirement, type, default, allowed "
                + "values) for one project + issue type (create) or one issue (edit).",
        options = {})
public class FieldSchema {

    @Searchable
    @ToString
    @Field.Text(name = "Field Id", required = false, description = "The Jira field id, e.g. summary or customfield_10011.")
    public String fieldId;

    @Searchable
    @Field.Text(name = "Field Name", required = false)
    public String fieldName;

    @Searchable
    @Field.Boolean(name = "Required", required = false)
    public Boolean required;

    @Field.Text(name = "Field Type", required = false, description = "Jira schema type, e.g. string, number, option, array, user.")
    public String fieldType;

    @Field.Text(name = "Custom Field Type", required = false, description = "Jira schema.custom key when this is a custom field.")
    public String customFieldType;

    @Field.Boolean(name = "Is Custom Field", required = false)
    public Boolean customField;

    @Field.Boolean(name = "Has Default Value", required = false)
    public Boolean hasDefaultValue;

    @Field(name = "Default Value", type = "FreeForm", required = false, attributes = {}, options = {})
    public FreeForm defaultValue;

    @Field(name = "Allowed Values", type = "FreeForm", required = false, attributes = {}, options = {})
    public FreeForm allowedValues;

    @Field(name = "Description", type = "Paragraph", required = false, attributes = {}, options = {})
    public String description;

    @Field.Text(name = "Auto Complete Url", required = false)
    public String autoCompleteUrl;

    @Field.Desc(name = "Operations", type = "[ Text ]", required = false)
    public List<String> operations;

    public Map<String, Object> toFields() {
        Map<String, Object> fieldMap = new LinkedHashMap<>();
        fieldMap.put("Field Id", fieldId);
        fieldMap.put("Field Name", fieldName);
        fieldMap.put("Required", required);
        fieldMap.put("Field Type", fieldType);
        fieldMap.put("Custom Field Type", customFieldType);
        fieldMap.put("Is Custom Field", customField);
        fieldMap.put("Has Default Value", hasDefaultValue);
        fieldMap.put("Default Value", defaultValue);
        fieldMap.put("Allowed Values", allowedValues);
        fieldMap.put("Description", description);
        fieldMap.put("Auto Complete Url", autoCompleteUrl);
        fieldMap.put("Operations", operations);
        return fieldMap;
    }
}
