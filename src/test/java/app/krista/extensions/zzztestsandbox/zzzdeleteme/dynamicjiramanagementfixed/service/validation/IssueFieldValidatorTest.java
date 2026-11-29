package app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.service.validation;

import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.entities.FieldSchema;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class IssueFieldValidatorTest {

    private static FieldSchema field(String id, String name, boolean required, boolean hasDefault) {
        FieldSchema f = new FieldSchema();
        f.fieldId = id;
        f.fieldName = name;
        f.required = required;
        f.hasDefaultValue = hasDefault;
        return f;
    }

    @Test
    void passesWhenAllMandatoryFieldsProvided() {
        List<FieldSchema> schema = List.of(field("summary", "Summary", true, false), field("priority", "Priority", true, true));
        assertDoesNotThrow(() -> IssueFieldValidator.requireMandatoryFieldsPopulated(schema, Map.of("summary", "Fix bug")));
    }

    @Test
    void throwsWithMissingFieldNameWhenMandatoryFieldAbsent() {
        List<FieldSchema> schema = List.of(field("customfield_10020", "Environment", true, false));
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> IssueFieldValidator.requireMandatoryFieldsPopulated(schema, Map.of()));
        assertTrue(ex.getMessage().contains("Environment"));
    }

    @Test
    void doesNotTreatFieldWithJiraDefaultAsMissing() {
        List<FieldSchema> schema = List.of(field("priority", "Priority", true, true));
        assertDoesNotThrow(() -> IssueFieldValidator.requireMandatoryFieldsPopulated(schema, Map.of()));
    }

    @Test
    void treatsBlankStringAsMissing() {
        List<FieldSchema> schema = List.of(field("summary", "Summary", true, false));
        Map<String, Object> provided = new java.util.HashMap<>();
        provided.put("summary", "   ");
        assertThrows(IllegalArgumentException.class, () -> IssueFieldValidator.requireMandatoryFieldsPopulated(schema, provided));
    }

    @Test
    void ignoresOptionalFieldsEntirely() {
        List<FieldSchema> schema = List.of(field("rootcause", "Root Cause", false, false));
        assertDoesNotThrow(() -> IssueFieldValidator.requireMandatoryFieldsPopulated(schema, Map.of()));
    }
}
