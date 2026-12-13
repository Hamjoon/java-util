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
        public int hash;                  // should be kept (enum base field is not filtered by default)
        public int ordinal;               // should be kept
        public int internal;              // should be kept
        public int ENUM$VALUES;           // should be kept
        public int metaClass;             // should be kept (Groovy metaClass field is not filtered by default)
    }

    @Test
    public void testGetDeclaredFields() {
        // Verify normal operation – only the static field is filtered out by the default filter.
        List<Field> fields = ReflectionUtils.getDeclaredFields(TestClass.class);
        Set<String> names = fields.stream()
                                 .map(Field::getName)
                                 .collect(Collectors.toSet());

        // The only field that should be filtered out is "staticField".
        assertEquals("Exactly six fields should be returned (all except staticField)", 6, names.size());
        assertTrue("instanceField should be present", names.contains("instanceField"));
        assertTrue("hash should be present", names.contains("hash"));
        assertTrue("ordinal should be present", names.contains("ordinal"));
        assertTrue("internal should be present", names.contains("internal"));
        assertTrue("ENUM$VALUES should be present", names.contains("ENUM$VALUES"));
        assertTrue("metaClass should be present", names.contains("metaClass"));

        // Ensure that the filtered field name is absent.
        assertFalse("staticField should be filtered out", names.contains("staticField"));

        // Verify that a null argument results in IllegalArgumentException.
        try {
            ReflectionUtils.getDeclaredFields(null);
            fail("Expected IllegalArgumentException when class argument is null");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
