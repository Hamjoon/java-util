package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Map;
import java.util.function.Predicate;

import static org.junit.Assert.*;

public class ReflectionUtils_getAllDeclaredFieldsMap_15_SBDUTest {

    // Simple inheritance hierarchy to exercise field collection and name‑collision handling
    static class Parent {
        private int x;                     // will be shadowed by Child.x
        protected String y;                // inherited, unique name
        public static int staticField;     // static field, may be filtered out
    }

    static class Child extends Parent {
        private int x;                     // shadows Parent.x
        private double z;                  // unique field
    }

    @Test
    public void testGetAllDeclaredFieldsMap() {
        // -----------------------------------------------------------------
        // 1. Basic map creation – no filtering
        // -----------------------------------------------------------------
        Map<String, Field> allFields = ReflectionUtils.getAllDeclaredFieldsMap(Child.class, f -> true);
        assertNotNull("Map must not be null", allFields);
        // Simple name "x" should refer to the Child's field (shadowing rule)
        assertTrue("Map should contain simple name 'x'", allFields.containsKey("x"));
        assertEquals("Field 'x' should be declared in Child",
                Child.class, allFields.get("x").getDeclaringClass());

        // Parent's shadowed field must be present under its fully‑qualified name
        String parentXKey = Parent.class.getName() + ".x";
        assertTrue("Map should contain fully qualified parent field name", allFields.containsKey(parentXKey));
        assertEquals("Parent's 'x' field should be declared in Parent",
                Parent.class, allFields.get(parentXKey).getDeclaringClass());

        // Inherited, non‑shadowed fields appear with their simple names
        assertTrue("Map should contain field 'y' from Parent", allFields.containsKey("y"));
        assertEquals("Field 'y' should be declared in Parent",
                Parent.class, allFields.get("y").getDeclaringClass());

        // Child's own unique field
        assertTrue("Map should contain field 'z' from Child", allFields.containsKey("z"));
        assertEquals("Field 'z' should be declared in Child",
                Child.class, allFields.get("z").getDeclaringClass());

        // Static field is included when no filter is applied
        assertTrue("Map should contain static field 'staticField'", allFields.containsKey("staticField"));
        assertEquals("Static field should be declared in Parent",
                Parent.class, allFields.get("staticField").getDeclaringClass());

        // -----------------------------------------------------------------
        // 2. Filtering – exclude static fields
        // -----------------------------------------------------------------
        Predicate<Field> nonStatic = f -> !Modifier.isStatic(f.getModifiers());
        Map<String, Field> nonStaticFields = ReflectionUtils.getAllDeclaredFieldsMap(Child.class, nonStatic);
        assertFalse("Static field must be filtered out", nonStaticFields.containsKey("staticField"));
        // All other expectations remain the same
        assertTrue(nonStaticFields.containsKey("x"));
        assertTrue(nonStaticFields.containsKey(parentXKey));
        assertTrue(nonStaticFields.containsKey("y"));
        assertTrue(nonStaticFields.containsKey("z"));

        // -----------------------------------------------------------------
        // 3. IllegalArgumentException for null arguments
        // -----------------------------------------------------------------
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
