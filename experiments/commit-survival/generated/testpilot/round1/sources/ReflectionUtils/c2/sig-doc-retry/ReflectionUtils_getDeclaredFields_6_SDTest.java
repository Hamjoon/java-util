package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.Assert.*;

public class ReflectionUtils_getDeclaredFields_6_SDTest {

    // ----- Test fixtures ----------------------------------------------------
    static class SuperClass {
        private int superPrivate;
        protected String superProtected;
        public double superPublic;
        static int superStatic;
        transient long superTransient;
    }

    static class SubClass extends SuperClass {
        private boolean subPrivate;
        public static final String SUB_STATIC_FINAL = "CONST";
        transient int subTransient;
        int subPackage; // default (package‑private) visibility
    }

    static class Outer {
        class Inner {
            int innerField;
        }
    }

    // ----- Test -------------------------------------------------------------
    @Test
    public void testGetDeclaredFields() {
        // 1. Verify that static, transient and synthetic fields are omitted.
        //    ReflectionUtils.getDeclaredFields should return only the fields
        //    declared directly in SubClass (not inherited fields).
        Collection<Field> fields = new ArrayList<>();
        ReflectionUtils.getDeclaredFields(SubClass.class, fields);

        Set<String> names = fields.stream()
                                  .map(Field::getName)
                                  .collect(Collectors.toSet());

        // Expected fields (non‑static, non‑transient, declared in SubClass)
        assertTrue("Missing expected field: subPrivate", names.contains("subPrivate"));
        assertTrue("Missing expected field: subPackage", names.contains("subPackage"));

        // Fields that must NOT be present
        assertFalse("Static field should be excluded: SUB_STATIC_FINAL", names.contains("SUB_STATIC_FINAL"));
        assertFalse("Transient field should be excluded: subTransient", names.contains("subTransient"));

        // No inherited fields should be present
        assertFalse("Inherited field should be excluded: superPrivate", names.contains("superPrivate"));
        assertFalse("Inherited field should be excluded: superProtected", names.contains("superProtected"));
        assertFalse("Inherited field should be excluded: superPublic", names.contains("superPublic"));
        assertFalse("Inherited static field should be excluded: superStatic", names.contains("superStatic"));
        assertFalse("Inherited transient field should be excluded: superTransient", names.contains("superTransient"));

        // Exact count of fields that should be returned (2 declared, non‑static, non‑transient)
        assertEquals("Unexpected number of fields returned", 2, fields.size());

        // 2. Verify that synthetic this$0 field of a non‑static inner class is omitted
        Collection<Field> innerFields = new ArrayList<>();
        ReflectionUtils.getDeclaredFields(Outer.Inner.class, innerFields);

        Set<String> innerNames = innerFields.stream()
                                            .map(Field::getName)
                                            .collect(Collectors.toSet());

        assertTrue("Inner class field missing", innerNames.contains("innerField"));
        // Synthetic field name varies (e.g., this$0), ensure none start with "this$"
        boolean hasSynthetic = innerNames.stream().anyMatch(n -> n.startsWith("this$"));
        assertFalse("Synthetic this$ field should be excluded", hasSynthetic);
    }
}
