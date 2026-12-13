package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.Set;

/**
 * Tests the {@code Converter.allSupportedConversions()} method.
 *
 * The test verifies that the returned map is non‑null, contains expected source
 * types (e.g., {@code String} and {@code Integer}) and that the associated target
 * type sets include conversions that are known to be supported by the Cedar
 * Converter (e.g., {@code String → Integer}, {@code Integer → String}).
 *
 * Only a single {@code @Test} method is provided as required.
 */
public class Converter_allSupportedConversions_4_SBTest {

    /** A dummy type that is not registered with the converter. */
    private static class Dummy {}

    @Test
    public void testAllSupportedConversions() {
        // Obtain the map of all supported conversions.
        Map<Class<?>, Set<Class<?>>> conversions = Converter.allSupportedConversions();

        // Basic sanity checks.
        assertNotNull("The conversions map must not be null", conversions);
        assertFalse("The conversions map must contain at least one entry", conversions.isEmpty());

        // ---- Verify conversions from String ----
        Set<Class<?>> fromString = conversions.get(String.class);
        assertNotNull("There should be a conversion set for String.class", fromString);
        assertFalse("String conversion set should not be empty", fromString.isEmpty());

        // At least one of the common target types should be present.
        boolean stringHasCommonTarget = fromString.contains(Integer.class) ||
                                        fromString.contains(Long.class) ||
                                        fromString.contains(Boolean.class) ||
                                        fromString.contains(Double.class) ||
                                        fromString.contains(java.util.Date.class);
        assertTrue("String should be convertible to a common target type (e.g., Integer, Long, Boolean, Double, Date)",
                   stringHasCommonTarget);

        // ---- Verify conversions from Integer ----
        Set<Class<?>> fromInteger = conversions.get(Integer.class);
        assertNotNull("There should be a conversion set for Integer.class", fromInteger);
        assertFalse("Integer conversion set should not be empty", fromInteger.isEmpty());

        // Integer should be convertible to String and to other numeric types.
        assertTrue("Integer should be convertible to String", fromInteger.contains(String.class));
        assertTrue("Integer should be convertible to Long", fromInteger.contains(Long.class));
        assertTrue("Integer should be convertible to Double", fromInteger.contains(Double.class));

        // ---- Verify that a non‑registered source type is absent ----
        // Use a dummy class that the converter does not know about.
        assertNull("A type with no registered converters (e.g., Dummy) should not appear as a key",
                   conversions.get(Dummy.class));
    }
}
