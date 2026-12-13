package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.function.Predicate;

import static org.junit.Assert.*;

public class ReflectionUtils_getAllDeclaredFieldsMap_14_SBTest {

    // Simple inheritance hierarchy with duplicate field names
    static class BaseClass {
        private int duplicate;   // same name as in SubClass
        private int baseOnly;
    }

    static class SubClass extends BaseClass {
        private int duplicate;   // hides BaseClass.duplicate
        private int subOnly;
    }

    @Test
    public void testGetAllDeclaredFieldsMap() {
        // --------------------------------------------------------------------
        // 1. Retrieve all fields (no filtering) and verify duplicate handling
        // --------------------------------------------------------------------
        Map<String, Field> allFields = ReflectionUtils.getAllDeclaredFieldsMap(
                SubClass.class,
                (Predicate<Field>) f -> true);

        // Expect 4 entries: duplicate (simple name), qualified duplicate,
        // baseOnly, subOnly
        assertEquals("Map should contain 4 entries", 4, allFields.size());

        // Simple name for the duplicate field must exist
        assertTrue("Map must contain simple key 'duplicate'", allFields.containsKey("duplicate"));
        // Qualified key must exist for the second occurrence (either BaseClass or SubClass)
        String qualifiedKey = BaseClass.class.getName() + ".duplicate";
        assertTrue("Map must contain qualified key '" + qualifiedKey + "'", allFields.containsKey(qualifiedKey));

        // Verify that the two entries refer to different declaring classes
        Field simpleDup = allFields.get("duplicate");
        Field qualifiedDup = allFields.get(qualifiedKey);
        assertNotNull(simpleDup);
        assertNotNull(qualifiedDup);
        assertNotEquals("Both duplicate entries must come from different classes",
                simpleDup.getDeclaringClass(), qualifiedDup.getDeclaringClass());

        // The remaining fields should be present with their simple names
        assertTrue("Map must contain 'baseOnly'", allFields.containsKey("baseOnly"));
        assertTrue("Map must contain 'subOnly'", allFields.containsKey("subOnly"));
        assertEquals(BaseClass.class, allFields.get("baseOnly").getDeclaringClass());
        assertEquals(SubClass.class, allFields.get("subOnly").getDeclaringClass());

        // --------------------------------------------------------------------
        // 2. Retrieve only fields whose name ends with "Only" (filter test)
        // --------------------------------------------------------------------
        Map<String, Field> filteredFields = ReflectionUtils.getAllDeclaredFieldsMap(
                SubClass.class,
                (Predicate<Field>) f -> f.getName().endsWith("Only"));

        // Should contain exactly the two "Only" fields, no duplicate handling needed
        assertEquals("Filtered map should contain 2 entries", 2, filteredFields.size());
        assertTrue(filteredFields.containsKey("baseOnly"));
        assertTrue(filteredFields.containsKey("subOnly"));
        assertEquals(BaseClass.class, filteredFields.get("baseOnly").getDeclaringClass());
        assertEquals(SubClass.class, filteredFields.get("subOnly").getDeclaringClass());
    }
}
