package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.function.Predicate;

import static org.junit.Assert.*;

public class ReflectionUtils_getAllDeclaredFieldsMap_14_SBDTest {

    // -------------------------------------------------------------------------
    // Test hierarchy used for the assertions
    // -------------------------------------------------------------------------
    static class Parent {
        int a;
        private String colliding;
        protected double parentOnly;
    }

    static class Child extends Parent {
        private String colliding;   // shadows Parent.colliding
        public long childOnly;
    }

    @Test
    public void testGetAllDeclaredFieldsMap() {
        // -------------------------------------------------------------
        // 1. Retrieve *all* fields (no filtering) and verify map size
        // -------------------------------------------------------------
        Map<String, Field> allFields = ReflectionUtils.getAllDeclaredFieldsMap(Child.class, f -> true);
        assertEquals("Map should contain 5 entries (including collision handling)", 5, allFields.size());

        // Simple‑name entries
        assertTrue("Should contain field 'a'", allFields.containsKey("a"));
        assertTrue("Should contain field 'parentOnly'", allFields.containsKey("parentOnly"));
        assertTrue("Should contain field 'childOnly'", allFields.containsKey("childOnly"));
        assertTrue("Should contain child’s 'colliding' under simple name", allFields.containsKey("colliding"));

        // Fully‑qualified entry for the shadowed parent field
        String parentCollidingKey = Parent.class.getName() + ".colliding";
        assertTrue("Should contain parent’s 'colliding' under fully‑qualified name", allFields.containsKey(parentCollidingKey));

        // Verify that the declaring classes are correct
        assertEquals("Child’s colliding field should be declared by Child",
                Child.class, allFields.get("colliding").getDeclaringClass());
        assertEquals("Parent’s colliding field should be declared by Parent",
                Parent.class, allFields.get(parentCollidingKey).getDeclaringClass());

        // -------------------------------------------------------------
        // 2. Apply a predicate that selects only String‑typed fields
        // -------------------------------------------------------------
        Predicate<Field> stringOnly = f -> f.getType() == String.class;
        Map<String, Field> stringFields = ReflectionUtils.getAllDeclaredFieldsMap(Child.class, stringOnly);
        assertEquals("Only the two String fields should be present", 2, stringFields.size());
        assertTrue("Should contain child’s String colliding field", stringFields.containsKey("colliding"));
        assertTrue("Should contain parent’s String colliding field (qualified)", stringFields.containsKey(parentCollidingKey));
        assertFalse("Non‑String field 'a' must not be present", stringFields.containsKey("a"));

        // -------------------------------------------------------------
        // 3. Verify IllegalArgumentException for null arguments
        // -------------------------------------------------------------
        try {
            ReflectionUtils.getAllDeclaredFieldsMap(null, f -> true);
            fail("Expected IllegalArgumentException when class argument is null");
        } catch (IllegalArgumentException ignored) {
            // expected
        }

        try {
            ReflectionUtils.getAllDeclaredFieldsMap(Child.class, null);
            fail("Expected IllegalArgumentException when predicate argument is null");
        } catch (IllegalArgumentException ignored) {
            // expected
        }
    }
}
