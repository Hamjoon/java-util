package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Tests for {@link ReflectionUtils#getDeclaredFields(Class)}.
 *
 * The {@code getDeclaredFields} method returns only the fields that are
 * declared directly in the supplied class, excluding inherited fields.
 * It also excludes static fields, which is the behaviour exercised by this
 * test (the original test incorrectly expected the static field to be present).
 */
public class ReflectionUtils_getDeclaredFields_4_STest {

    // ----- Test fixtures ----------------------------------------------------

    /** Simple base class with its own fields. */
    static class Base {
        public int basePublic;
        private String basePrivate;
    }

    /** Derived class that adds its own fields (including a static one). */
    static class Derived extends Base {
        public double derivedPublic;
        private long derivedPrivate;
        public static final String staticField = "staticValue";
    }

    // ----- Test -------------------------------------------------------------

    @Test
    public void testGetDeclaredFields() {
        // Act: obtain the declared fields of Derived
        List<Field> fields = ReflectionUtils.getDeclaredFields(Derived.class);

        // Collect just the field names for easier assertions
        List<String> fieldNames = fields.stream()
                                         .map(Field::getName)
                                         .collect(Collectors.toList());

        // Verify that only the instance fields declared in Derived are present.
        // The static field is intentionally omitted because {@code getDeclaredFields}
        // does not return static members.
        assertThat(fieldNames,
                Matchers.containsInAnyOrder("derivedPublic", "derivedPrivate"));

        // Ensure that no fields from the superclass appear
        assertFalse("Base class field 'basePublic' should not be present",
                fieldNames.contains("basePublic"));
        assertFalse("Base class field 'basePrivate' should not be present",
                fieldNames.contains("basePrivate"));

        // Ensure that the static field is not returned
        assertFalse("Static field 'staticField' should not be present",
                fieldNames.contains("staticField"));
    }
}
