package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.Assert.*;

public class ReflectionUtils_getDeclaredFields_6_SBDTest {

    // Superclass – its fields must NOT be returned when we query the subclass.
    static class SuperClass {
        public int superField;
    }

    // Class under test – contains a mixture of field modifiers.
    static class TestClass extends SuperClass {
        public int publicField;
        private String privateField;
        protected double protectedField;
        int packageField;               // default (package‑private) visibility
        static long staticField;        // should be ignored
        transient boolean transientField; // should be ignored

        // Inner class to trigger the compiler‑generated synthetic field "this$0".
        class Inner {
            // No explicit fields.
        }
    }

    @Test
    public void testGetDeclaredFields() {
        // 1️⃣  Collect fields from TestClass.
        Collection<Field> fields = new ArrayList<>();
        ReflectionUtils.getDeclaredFields(TestClass.class, fields);

        // 2️⃣  Extract field names for easy assertions.
        List<String> fieldNames = fields.stream()
                                        .map(Field::getName)
                                        .collect(Collectors.toList());

        // 3️⃣  Verify that only the expected non‑static, non‑transient fields are present.
        assertEquals("Unexpected number of fields returned", 4, fields.size());
        assertTrue("publicField missing", fieldNames.contains("publicField"));
        assertTrue("privateField missing", fieldNames.contains("privateField"));
        assertTrue("protectedField missing", fieldNames.contains("protectedField"));
        assertTrue("packageField missing", fieldNames.contains("packageField"));

        // 4️⃣  Ensure that excluded fields are really absent.
        assertFalse("staticField should be excluded", fieldNames.contains("staticField"));
        assertFalse("transientField should be excluded", fieldNames.contains("transientField"));
        assertFalse("superField (inherited) should be excluded", fieldNames.contains("superField"));

        // 5️⃣  Verify that a private field has been made accessible.
        Field privateField = fields.stream()
                                   .filter(f -> f.getName().equals("privateField"))
                                   .findFirst()
                                   .orElseThrow(() -> new AssertionError("privateField not found"));
        assertTrue("privateField should be accessible after getDeclaredFields", privateField.isAccessible());

        // 6️⃣  Now test an inner class – the synthetic "this$0" field must be filtered out.
        Collection<Field> innerFields = new ArrayList<>();
        ReflectionUtils.getDeclaredFields(TestClass.Inner.class, innerFields);
        // The inner class declares no user fields, so after filtering the synthetic field the collection must be empty.
        assertTrue("Synthetic this$ field should be filtered out, leaving no fields", innerFields.isEmpty());
    }
}
