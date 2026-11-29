package app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.search.core;

/**
 * The fixed set of searchable field types. Each drives how a
 * {@link app.krista.extension.executor.SearchCondition} is translated into a JQL clause fragment
 * (see JqlQueryBuilder).
 */
public enum FieldType {
    /** Free text — JQL {@code ~} fuzzy match (summary, free-text search). */
    TEXT,
    /** Enumerated/exact values (status, priority, issue type, labels) — equals grouped into JQL IN(...). */
    EXACT,
    /** Numeric ranges — reserved; this extension's filter set has no numeric range fields. */
    COMPARABLE,
    /** Date/datetime — mapped to JQL {@code >=}/{@code <=} comparisons against a quoted date literal. */
    DATE,
    /** Primary/foreign keys (project key, reporter/assignee account id) — equals grouped into IN(...). */
    IDENTITY
}
