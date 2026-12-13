package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Tests for {@link ReflectionUtils#getDeclaredFields(Class)}.
 */
public class ReflectionUtils_getDeclaredFields_12_SBDTest {

    // A class that contains a mixture of fields that should be filtered out by the default filter
    // and fields that should be retained.
    public static class TestClass {
        public int instanceField;          // should be kept
        private static String staticField; // should be filtered (static)
        public int hash;                  // should be filtered (enum base field)
        public int ordinal;               // should be filtered (enum base field)
        public int internal;              // should be filtered (internal enum field)
        public int ENUM$VALUES;           // should be filtered (internal enum field)
        public int metaClass;             // should be filtered (Groovy metaClass field)
    }

    @Test
    public void testGetDeclaredFields() {
        // Verify normal operation – only the non‑filtered field is returned.
        List<Field> fields = ReflectionUtils.getDeclaredFields(TestClass.class);
        Set<String> names = fields.stream()
                                 .map(Field::getName)
                                 .collect(Collectors.toSet());

        // The only field that should survive the default filter is "instanceField".
        assertEquals("Exactly one field should be returned", 1, names.size());
        assertTrue("instanceField should be present", names.contains("instanceField"));

        // Ensure that all filtered field names are absent.
        assertFalse("staticField should be filtered out", names.contains("staticField"));
        assertFalse("hash should be filtered out", names.contains("hash"));
        assertFalse("ordinal should be filtered out", names.contains("ordinal"));
        assertFalse("internal should be filtered out", names.contains("internal"));
        assertFalse("ENUM$VALUES should be filtered out", names.contains("ENUM$VALUES"));
        assertFalse("metaClass should be filtered out", names.contains("metaClass"));

        // Verify that a null argument results in IllegalArgumentException.
        try {
            ReflectionUtils.getDeclaredFields(null);
            fail("Expected IllegalArgumentException when class argument is null");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
