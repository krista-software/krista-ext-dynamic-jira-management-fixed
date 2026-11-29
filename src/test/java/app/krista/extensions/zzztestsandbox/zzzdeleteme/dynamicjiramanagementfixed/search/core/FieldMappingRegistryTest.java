package app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.search.core;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FieldMappingRegistryTest {

    @Test
    void forEntity_isCaseInsensitive() {
        FieldMappingRegistry registry = new FieldMappingRegistry()
                .register("issue", "Status", "status", FieldType.EXACT);
        assertNotNull(registry.forEntity("ISSUE", "status"));
        assertNotNull(registry.forEntity("issue", "STATUS"));
        assertEquals("status", registry.forEntity("issue", "Status").getJqlField());
        assertEquals(FieldType.EXACT, registry.forEntity("issue", "Status").getFieldType());
    }

    @Test
    void forEntity_returnsNullForUnknownField() {
        FieldMappingRegistry registry = new FieldMappingRegistry().register("issue", "Status", "status", FieldType.EXACT);
        assertNull(registry.forEntity("issue", "NotAField"));
    }

    @Test
    void forEntity_returnsNullForNullArguments() {
        FieldMappingRegistry registry = new FieldMappingRegistry();
        assertNull(registry.forEntity(null, "Status"));
        assertNull(registry.forEntity("issue", null));
    }

    @Test
    void orderByField_isCaseInsensitiveAndReturnsNullWhenUnmapped() {
        FieldMappingRegistry registry = new FieldMappingRegistry().registerOrderBy("issue", "Created", "created");
        assertEquals("created", registry.orderByField("issue", "created"));
        assertNull(registry.orderByField("issue", "Summary"));
    }
}
