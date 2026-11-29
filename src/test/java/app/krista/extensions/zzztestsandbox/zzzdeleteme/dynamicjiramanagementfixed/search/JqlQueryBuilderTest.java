package app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.search;

import app.krista.extension.executor.QueryClause;
import app.krista.extension.executor.SearchCondition;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

class JqlQueryBuilderTest {

    private final JqlQueryBuilder builder = new JqlQueryBuilder(JqlFieldMappings.build());

    private static SearchCondition condition(String field, SearchCondition.Operator op, Object operand) {
        SearchCondition sc = Mockito.mock(SearchCondition.class);
        when(sc.getFieldName()).thenReturn(field);
        when(sc.getOperator()).thenReturn(op);
        when(sc.getOperand()).thenReturn(operand);
        return sc;
    }

    @Test
    void build_textFieldUsesFuzzyMatchOperator() {
        var result = builder.build(JqlFieldMappings.ISSUE, List.of(condition("Summary", SearchCondition.Operator.contains, "login bug")));
        assertEquals("summary ~ \"login bug\"", result.jql());
        assertTrue(result.droppedFields().isEmpty());
    }

    @Test
    void build_identityFieldSingleEqualsUsesEquals() {
        var result = builder.build(JqlFieldMappings.ISSUE, List.of(condition("Project Key", SearchCondition.Operator.equals, "KE")));
        assertEquals("project = \"KE\"", result.jql());
    }

    @Test
    void build_exactFieldMultipleEqualsGroupsIntoIn() {
        var result = builder.build(JqlFieldMappings.ISSUE, List.of(
                condition("Status", SearchCondition.Operator.equals, "Open"),
                condition("Status", SearchCondition.Operator.equals, "In Progress")));
        assertEquals("status in (\"Open\", \"In Progress\")", result.jql());
    }

    @Test
    void build_dateFieldMapsGteAndLteToComparisons() {
        long epochMillis = 1705318200000L;
        var result = builder.build(JqlFieldMappings.ISSUE, List.of(condition("Created", SearchCondition.Operator.gte, String.valueOf(epochMillis))));
        assertTrue(result.jql().startsWith("created >= \""));
    }

    @Test
    void build_dropsUnknownFieldsInsteadOfThrowing() {
        var result = builder.build(JqlFieldMappings.ISSUE, List.of(condition("NotAMappedField", SearchCondition.Operator.equals, "x")));
        assertEquals("", result.jql());
        assertEquals(List.of("NotAMappedField"), result.droppedFields());
    }

    @Test
    void build_skipsOrderbyOperatorConditions() {
        var result = builder.build(JqlFieldMappings.ISSUE, List.of(condition("Created", SearchCondition.Operator.orderby, "desc")));
        assertEquals("", result.jql());
    }

    @Test
    void build_dropsNonNumericDateOperandAsInjectionDefense() {
        var result = builder.build(JqlFieldMappings.ISSUE, List.of(condition("Created", SearchCondition.Operator.gte, "'; DROP TABLE")));
        assertEquals("", result.jql());
    }

    @Test
    void quote_escapesBackslashesAndDoubleQuotes() {
        assertEquals("\"a\\\\b\\\"c\"", JqlQueryBuilder.quote("a\\b\"c"));
    }

    @Test
    void orderBy_mapsToSortFieldAndDirection() {
        QueryClause clause = Mockito.mock(QueryClause.class);
        when(clause.getOperator()).thenReturn(QueryClause.Operator.orderby);
        when(clause.getFieldName()).thenReturn("Priority");
        when(clause.getOperand()).thenReturn("desc");
        assertEquals("ORDER BY priority DESC", builder.orderBy(JqlFieldMappings.ISSUE, List.of(clause)));
    }

    @Test
    void orderBy_returnsEmptyStringWhenNoOrderbyClausePresent() {
        assertEquals("", builder.orderBy(JqlFieldMappings.ISSUE, List.of()));
        assertEquals("", builder.orderBy(JqlFieldMappings.ISSUE, null));
    }
}
