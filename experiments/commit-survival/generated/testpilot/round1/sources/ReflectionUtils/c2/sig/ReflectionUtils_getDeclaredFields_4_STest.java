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

        // Verify that only the fields declared in Derived are present
        assertThat(fieldNames,
                Matchers.containsInAnyOrder("derivedPublic", "derivedPrivate", "staticField"));

        // Ensure that no fields from the superclass appear
        assertFalse("Base class field 'basePublic' should not be present",
                fieldNames.contains("basePublic"));
        assertFalse("Base class field 'basePrivate' should not be present",
                fieldNames.contains("basePrivate"));

        // Additional check: the static field is indeed static
        Field staticFld = fields.stream()
                                .filter(f -> "staticField".equals(f.getName()))
                                .findFirst()
                                .orElse(null);
        assertNotNull("staticField should be present", staticFld);
        assertTrue("staticField should be static",
                java.lang.reflect.Modifier.isStatic(staticFld.getModifiers()));
    }
}
