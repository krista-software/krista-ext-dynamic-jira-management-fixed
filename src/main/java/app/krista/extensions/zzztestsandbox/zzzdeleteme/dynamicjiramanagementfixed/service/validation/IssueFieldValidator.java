package app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.service.validation;

import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.entities.FieldSchema;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Validates an assembled Jira "fields" payload against the discovered schema BEFORE calling Jira —
 * Section 4 of the requirement: identify missing mandatory fields and reject locally with an actionable
 * message rather than submitting an incomplete request. A mandatory field backed by a Jira-side default
 * (hasDefaultValue=true) is not treated as missing — Jira will apply its own default.
 */
public final class IssueFieldValidator {

    private IssueFieldValidator() {}

    public static void requireMandatoryFieldsPopulated(List<FieldSchema> schema, Map<String, Object> providedFields) {
        List<String> missing = new ArrayList<>();
        for (FieldSchema field : schema) {
            if (!Boolean.TRUE.equals(field.required)) continue;
            if (Boolean.TRUE.equals(field.hasDefaultValue)) continue;
            Object provided = providedFields.get(field.fieldId);
            boolean blank = provided == null || (provided instanceof String s && s.isBlank())
                    || (provided instanceof java.util.Collection<?> c && c.isEmpty());
            if (blank) {
                missing.add(field.fieldName != null ? field.fieldName : field.fieldId);
            }
        }
        if (!missing.isEmpty()) {
            throw new IllegalArgumentException("The following field(s) are mandatory for this project/issue "
                    + "type and were not provided: " + String.join(", ", missing)
                    + ". Please supply a value and try again.");
        }
    }
}
