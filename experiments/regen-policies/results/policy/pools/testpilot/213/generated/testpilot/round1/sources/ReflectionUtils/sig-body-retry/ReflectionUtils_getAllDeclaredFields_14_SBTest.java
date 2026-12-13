package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.List;
import java.util.stream.Collectors;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.junit.Assert.*;

public class ReflectionUtils_getAllDeclaredFields_14_SBTest {

    // Simple class hierarchy to exercise field collection.
    static class Base {
        private int baseField;                     // should be included
        protected static String staticBase;       // should be excluded (static)
        public transient double transientBase;    // should be included (method returns transient fields)
    }

    static class Derived extends Base {
        public long derivedField;                  // should be included
        private static final int constField = 5;   // should be excluded (static final)
    }

    @Test
    public void testGetAllDeclaredFields() {
        // Act: obtain all declared fields for the concrete subclass.
        List<Field> fields = ReflectionUtils.getAllDeclaredFields(Derived.class);

        // Convert to a list of field names for easier assertions.
        List<String> fieldNames = fields.stream()
                                        .map(Field::getName)
                                        .collect(Collectors.toList());

        // Verify that only the expected (non‑static) fields are present.
        // The utility method includes transient fields, so they are part of the expected set.
        assertThat("Unexpected set of fields returned",
                fieldNames,
                containsInAnyOrder("baseField", "derivedField", "transientBase"));

        // Additional sanity checks.
        assertNotNull("Result should not be null", fields);
        assertEquals("Exactly three fields should be returned", 3, fields.size());
    }
}
