package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.Set;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ReflectionUtils_getAllDeclaredFieldsMap_15_SDTest {

    // Super class with various field modifiers
    static class SuperClass {
        private int superPrivate;
        protected String superProtected;
        public double superPublic;
        static long superStatic;               // should be filtered out
    }

    // Sub class that inherits from SuperClass and adds its own fields
    static class SubClass extends SuperClass {
        private int subPrivate;
        public static String subStatic;        // should be filtered out
        MyEnum enumField;                      // regular instance enum field (kept)

        // Simple enum defined inside the test class
        enum MyEnum { ONE, TWO }
    }

    @Test
    public void testGetAllDeclaredFieldsMap() {
        // ---- verify IllegalArgumentException for null argument ----
        try {
            ReflectionUtils.getAllDeclaredFieldsMap(null);
            fail("Expected IllegalArgumentException when class argument is null");
        } catch (IllegalArgumentException ignored) {
            // expected
        }

        // ---- normal operation ----
        Map<String, Field> fieldMap = ReflectionUtils.getAllDeclaredFieldsMap(SubClass.class);
        assertNotNull("Resulting map must not be null", fieldMap);

        // Expected field names (instance fields only, inherited included)
        Set<String> expectedNames = Set.of(
                "superPrivate",
                "superProtected",
                "superPublic",
                "subPrivate",
                "enumField"
        );

        // Verify that the map contains exactly the expected keys
        assertThat("Map should contain only the expected field names",
                fieldMap.keySet(), containsInAnyOrder(expectedNames.toArray()));

        // Verify that each field is the correct one (declaring class)
        Field superPrivateField = fieldMap.get("superPrivate");
        assertNotNull(superPrivateField);
        assertEquals(SuperClass.class, superPrivateField.getDeclaringClass());

        Field subPrivateField = fieldMap.get("subPrivate");
        assertNotNull(subPrivateField);
        assertEquals(SubClass.class, subPrivateField.getDeclaringClass());

        Field enumField = fieldMap.get("enumField");
        assertNotNull(enumField);
        assertEquals(SubClass.class, enumField.getDeclaringClass());

        // Ensure static fields are not present
        assertFalse("Static field from SuperClass must be filtered out",
                fieldMap.containsKey("superStatic"));
        assertFalse("Static field from SubClass must be filtered out",
                fieldMap.containsKey("subStatic"));
    }
}
