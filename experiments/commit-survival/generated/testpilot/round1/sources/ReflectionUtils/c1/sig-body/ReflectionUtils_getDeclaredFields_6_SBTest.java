package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collection;
import static org.junit.Assert.*;

public class ReflectionUtils_getDeclaredFields_6_SBTest {

    // Class with a mixture of fields to exercise the filtering logic
    static class TestClass {
        public int publicField;
        private String privateField;
        static long staticField;
        transient double transientField;
    }

    // Outer class with a non‑static inner class to generate a synthetic "this$0" field
    static class Outer {
        class Inner {
            int innerField;
        }
    }

    @Test
    public void testGetDeclaredFields() {
        // ----- Test normal class filtering -----
        Collection<Field> fields = new ArrayList<>();
        ReflectionUtils.getDeclaredFields(TestClass.class, fields);

        // Only the non‑static, non‑transient fields should be present
        assertEquals("Expected exactly two fields to be collected", 2, fields.size());

        // Verify that the expected field names are present
        assertTrue("publicField should be collected",
                fields.stream().anyMatch(f -> f.getName().equals("publicField")));
        assertTrue("privateField should be collected",
                fields.stream().anyMatch(f -> f.getName().equals("privateField")));

        // Verify that static and transient fields are omitted
        assertFalse("staticField must be omitted",
                fields.stream().anyMatch(f -> f.getName().equals("staticField")));
        assertFalse("transientField must be omitted",
                fields.stream().anyMatch(f -> f.getName().equals("transientField")));

        // The private field should have been made accessible
        Field privateField = fields.stream()
                .filter(f -> f.getName().equals("privateField"))
                .findFirst()
                .orElseThrow(() -> new AssertionError("privateField not found"));
        assertTrue("privateField should be accessible after getDeclaredFields",
                privateField.isAccessible());

        // ----- Test inner class synthetic field handling -----
        Collection<Field> innerFields = new ArrayList<>();
        ReflectionUtils.getDeclaredFields(Outer.Inner.class, innerFields);

        // The synthetic "this$0" field must be filtered out, leaving only innerField
        assertEquals("Inner class should expose exactly one field", 1, innerFields.size());
        Field innerField = innerFields.iterator().next();
        assertEquals("innerField", innerField.getName());
    }
}
