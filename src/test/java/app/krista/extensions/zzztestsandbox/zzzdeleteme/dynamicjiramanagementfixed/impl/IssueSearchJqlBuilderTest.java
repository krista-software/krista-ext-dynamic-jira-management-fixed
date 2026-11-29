package app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.impl;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class IssueSearchJqlBuilderTest {

    @Test
    void build_returnsEmptyJqlWhenNoFiltersSupplied() {
        String jql = IssueSearchJqlBuilder.build(null, null, null, null, null, null, null, null, null,
                null, null, null, null, null, null, null, null, null);
        assertEquals("", jql);
    }

    @Test
    void build_andJoinsOnlySuppliedFilters() {
        String jql = IssueSearchJqlBuilder.build("KE", null, "Open", null, null, null, null, null, null,
                null, null, null, null, null, null, null, null, null);
        assertEquals("project = \"KE\" AND status = \"Open\"", jql);
    }

    @Test
    void build_escapesQuotesAndBackslashesInValues() {
        String jql = IssueSearchJqlBuilder.build(null, null, "Weird\"Status", null, null, null, null, null, null,
                null, null, null, null, null, null, null, null, null);
        assertTrue(jql.contains("\\\"Status"));
    }

    @Test
    void build_groupsMultipleLabelsIntoIn() {
        String jql = IssueSearchJqlBuilder.build(null, null, null, null, null, null, null,
                List.of("backend", "urgent"), null, null, null, null, null, null, null, null, null, null);
        assertEquals("labels in (\"backend\", \"urgent\")", jql);
    }

    @Test
    void build_mapsUnresolvedResolutionToEmptyKeyword() {
        String jql = IssueSearchJqlBuilder.build(null, null, null, null, null, null, null, null, null,
                null, null, null, null, null, "Unresolved", null, null, null);
        assertEquals("resolution = EMPTY", jql);
    }

    @Test
    void build_appendsOrderByForMappedSortField() {
        String jql = IssueSearchJqlBuilder.build("KE", null, null, null, null, null, null, null, null,
                null, null, null, null, null, null, null, "Created", "Ascending");
        assertEquals("project = \"KE\" ORDER BY created ASC", jql);
    }

    @Test
    void build_ignoresUnmappedSortField() {
        String jql = IssueSearchJqlBuilder.build("KE", null, null, null, null, null, null, null, null,
                null, null, null, null, null, null, null, "NotAField", "Ascending");
        assertEquals("project = \"KE\"", jql);
    }

    @Test
    void build_addsTextSearchClause() {
        String jql = IssueSearchJqlBuilder.build(null, null, null, null, null, null, null, null, null,
                null, null, null, null, null, null, "login bug", null, null);
        assertEquals("text ~ \"login bug\"", jql);
    }
}
