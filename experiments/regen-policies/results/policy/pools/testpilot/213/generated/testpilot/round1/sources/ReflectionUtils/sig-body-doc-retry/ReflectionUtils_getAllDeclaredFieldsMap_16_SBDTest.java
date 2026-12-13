package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReflectionUtils_getAllDeclaredFieldsMap_16_SBDTest {

    // ----- Test fixtures ----------------------------------------------------
    static class SuperClass {
        private int superPrivate;
        protected String superProtected;
        public static int superStatic = 42;
    }

    static class SubClass extends SuperClass {
        private double subPrivate;
        public int subPublic;
    }

    enum TestEnum {
        ONE, TWO;
        private int enumField;
        public static final String internal = "ignore";
    }

    // ----- Test -------------------------------------------------------------
    @Test
    public void testGetAllDeclaredFieldsMap() {
        // Verify that fields from the whole hierarchy are returned,
        // but static and enum‑specific fields are filtered out.
        Map<String, Field> subMap = ReflectionUtils.getAllDeclaredFieldsMap(SubClass.class);

        // Expected non‑static instance fields: 4 (2 from SuperClass, 2 from SubClass)
        assertEquals("Unexpected number of fields for SubClass", 4, subMap.size());

        // Presence of each expected field
        assertTrue("Missing field: superPrivate", subMap.containsKey("superPrivate"));
        assertTrue("Missing field: superProtected", subMap.containsKey("superProtected"));
        assertTrue("Missing field: subPrivate", subMap.containsKey("subPrivate"));
        assertTrue("Missing field: subPublic", subMap.containsKey("subPublic"));

        // Ensure static field is NOT present
        assertFalse("Static field should be filtered out: superStatic", subMap.containsKey("superStatic"));

        // Enum test – only non‑static instance fields should be present.
        Map<String, Field> enumMap = ReflectionUtils.getAllDeclaredFieldsMap(TestEnum.class);

        // Only the private instance field 'enumField' should survive the filtering.
        assertEquals("Enum map should contain only non‑static instance fields", 1, enumMap.size());
        assertTrue("Missing enum instance field: enumField", enumMap.containsKey("enumField"));

        // Static fields (including the synthetic enum constants) must be filtered out.
        assertFalse("Static field should be filtered out: internal", enumMap.containsKey("internal"));
        assertFalse("Enum constant should be filtered out: ONE", enumMap.containsKey("ONE"));
        assertFalse("Enum constant should be filtered out: TWO", enumMap.containsKey("TWO"));
    }
}
