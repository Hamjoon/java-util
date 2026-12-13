package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.hamcrest.Matchers;

/**
 * Tests for {@link ReflectionUtils#getAllDeclaredFields(Class)}.
 */
public class ReflectionUtils_getAllDeclaredFields_13_SBDUTest {

    // Simple inheritance hierarchy for testing
    static class Base {
        private int baseField;               // instance field – should be returned
        public static String baseStatic;    // static field – should be filtered out
    }

    static class Derived extends Base {
        protected String derivedField;       // instance field – should be returned
        private static final int derivedStatic = 42; // static field – should be filtered out
    }

    @Test
    public void testGetAllDeclaredFields() {
        // ----- normal usage -------------------------------------------------
        List<Field> fields = ReflectionUtils.getAllDeclaredFields(Derived.class);
        Set<String> fieldNames = fields.stream()
                                       .map(Field::getName)
                                       .collect(Collectors.toSet());

        // The default filter should keep only the two instance fields
        assertThat(fieldNames, Matchers.containsInAnyOrder("baseField", "derivedField"));
        assertFalse("Static field 'baseStatic' must be filtered out", fieldNames.contains("baseStatic"));
        assertFalse("Static field 'derivedStatic' must be filtered out", fieldNames.contains("derivedStatic"));

        // ----- edge case: null argument ------------------------------------
        try {
            ReflectionUtils.getAllDeclaredFields(null);
            fail("Expected IllegalArgumentException when class argument is null");
        } catch (IllegalArgumentException expected) {
            // expected – nothing to do
        }
    }
}
