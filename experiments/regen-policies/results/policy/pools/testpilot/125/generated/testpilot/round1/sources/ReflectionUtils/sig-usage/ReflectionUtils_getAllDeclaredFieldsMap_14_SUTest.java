package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Map;
import java.util.function.Predicate;
import static org.junit.Assert.*;

public class ReflectionUtils_getAllDeclaredFieldsMap_14_SUTest {

    // Simple inheritance hierarchy used for the test
    static class SuperClass {
        public int superPublic;
        private String superPrivate;
        static int superStatic;
    }

    static class SubClass extends SuperClass {
        protected double subProtected;
        private static final long subStaticFinal = 0L;
    }

    @Test
    public void testGetAllDeclaredFieldsMap() {
        // Predicate that excludes static fields
        Predicate<Field> nonStatic = f -> !Modifier.isStatic(f.getModifiers());

        // Invoke the method under test
        Map<String, Field> fieldMap = ReflectionUtils.getAllDeclaredFieldsMap(SubClass.class, nonStatic);

        // Expected non‑static field names (including inherited ones)
        String[] expectedNames = {"superPublic", "superPrivate", "subProtected"};

        // Verify the map contains exactly the expected keys
        assertEquals("Map should contain only non‑static fields from the whole hierarchy",
                expectedNames.length, fieldMap.size());
        for (String name : expectedNames) {
            assertTrue("Map should contain field: " + name, fieldMap.containsKey(name));
        }

        // Verify that each Field object belongs to the correct declaring class
        assertEquals(SuperClass.class, fieldMap.get("superPublic").getDeclaringClass());
        assertEquals(SuperClass.class, fieldMap.get("superPrivate").getDeclaringClass());
        assertEquals(SubClass.class,   fieldMap.get("subProtected").getDeclaringClass());

        // Ensure static fields are not present
        assertFalse("Static field from super should be filtered out", fieldMap.containsKey("superStatic"));
        assertFalse("Static field from subclass should be filtered out", fieldMap.containsKey("subStaticFinal"));
    }
}
