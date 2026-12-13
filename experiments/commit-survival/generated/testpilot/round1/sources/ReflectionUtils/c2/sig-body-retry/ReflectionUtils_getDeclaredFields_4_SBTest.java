package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.List;
import java.util.stream.Collectors;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ReflectionUtils_getDeclaredFields_4_SBTest {

    // Superclass with a field that should NOT be returned by getDeclaredFields
    static class SuperClass {
        protected int superField;
    }

    // Test class with a variety of field modifiers
    static class TestClass extends SuperClass {
        public int a;
        private String b;
        protected static double c;   // static fields are NOT returned by ReflectionUtils.getDeclaredFields
        final long d = 0L;
    }

    @Test
    public void testGetDeclaredFields() {
        // First invocation
        List<Field> fields = ReflectionUtils.getDeclaredFields(TestClass.class);
        assertNotNull("Returned field list must not be null", fields);
        // ReflectionUtils.getDeclaredFields does not include static fields, so we expect 3 fields here
        assertEquals("TestClass should have exactly 3 declared (non‑static) fields", 3, fields.size());

        // Collect field names for easier assertions
        List<String> fieldNames = fields.stream()
                .map(Field::getName)
                .collect(Collectors.toList());

        // Verify that all expected (non‑static) fields are present, regardless of order
        assertThat("Declared field names", fieldNames,
                containsInAnyOrder("a", "b", "d"));

        // Ensure that inherited fields are NOT included
        assertFalse("Inherited field 'superField' must not be present",
                fieldNames.contains("superField"));

        // Verify that a private field is indeed present and accessible via reflection
        Field privateField = fields.stream()
                .filter(f -> "b".equals(f.getName()))
                .findFirst()
                .orElse(null);
        assertNotNull("Private field 'b' should be present", privateField);
        assertEquals("Field 'b' should be of type String", String.class, privateField.getType());

        // Second invocation should hit the cache and return the same List instance
        List<Field> cachedFields = ReflectionUtils.getDeclaredFields(TestClass.class);
        assertSame("Subsequent calls should return the cached list instance", fields, cachedFields);
    }
}
