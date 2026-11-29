package app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.search.core;

/** A single entity-field -> JQL-field mapping plus its {@link FieldType}. */
public final class FieldMapping {

    private final String jqlField;
    private final FieldType fieldType;

    public FieldMapping(String jqlField, FieldType fieldType) {
        this.jqlField = jqlField;
        this.fieldType = fieldType;
    }

    public String getJqlField() {
        return jqlField;
    }

    public FieldType getFieldType() {
        return fieldType;
    }
}
