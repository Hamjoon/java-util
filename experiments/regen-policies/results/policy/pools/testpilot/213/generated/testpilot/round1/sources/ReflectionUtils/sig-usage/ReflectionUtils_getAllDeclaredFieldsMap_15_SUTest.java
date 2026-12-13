package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Map;
import java.util.function.Predicate;

import static org.junit.Assert.*;

public class ReflectionUtils_getAllDeclaredFieldsMap_15_SUTest {

    // Simple inheritance hierarchy for testing
    static class SuperClass {
        private int superPrivate;
        protected String superProtected;
        public static final double SUPER_STATIC = 3.14;
    }

    static class SubClass extends SuperClass {
        public long subPublic;
        private static int subStatic;
        protected boolean subProtected;
    }

    @Test
    public void testGetAllDeclaredFieldsMap() {
        // Predicate that filters out static fields
        Predicate<Field> nonStatic = f -> !Modifier.isStatic(f.getModifiers());

        // Invoke the method under test
        Map<String, Field> fieldMap = ReflectionUtils.getAllDeclaredFieldsMap(SubClass.class, nonStatic);

        // Expected non‑static fields (including inherited ones)
        String[] expectedNames = {
                "superPrivate",   // from SuperClass
                "superProtected", // from SuperClass
                "subPublic",      // from SubClass
                "subProtected"    // from SubClass
        };

        // Verify map size matches expected number of fields
        assertEquals("Map should contain exactly the non‑static fields from the hierarchy",
                expectedNames.length, fieldMap.size());

        // Verify each expected field is present and originates from the correct declaring class
        for (String name : expectedNames) {
            assertTrue("Field map should contain key: " + name, fieldMap.containsKey(name));
            Field f = fieldMap.get(name);
            assertNotNull("Field object for key " + name + " should not be null", f);
            // Check declaring class matches the hierarchy
            if (name.startsWith("super")) {
                assertEquals("Field " + name + " should be declared in SuperClass",
                        SuperClass.class, f.getDeclaringClass());
            } else {
                assertEquals("Field " + name + " should be declared in SubClass",
                        SubClass.class, f.getDeclaringClass());
            }
        }

        // Ensure static fields are excluded
        assertFalse("Static field SUPER_STATIC must be filtered out",
                fieldMap.containsKey("SUPER_STATIC"));
        assertFalse("Static field subStatic must be filtered out",
                fieldMap.containsKey("subStatic"));
    }
}
