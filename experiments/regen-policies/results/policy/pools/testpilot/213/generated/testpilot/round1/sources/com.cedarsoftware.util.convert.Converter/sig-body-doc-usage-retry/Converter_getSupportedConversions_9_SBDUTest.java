package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

/**
 * Tests for {@link Converter#getSupportedConversions()}.
 *
 * The original test expected a {@code Map<String, Set<String>>} where the keys and values
 * were class names.  In the current Cedar Converter implementation the method returns a
 * {@code Map<Class<?>, Set<Class<?>>>}.  The test has been updated to work with the
 * actual return type while still performing the same logical checks.
 */
public class Converter_getSupportedConversions_9_SBDUTest {

    @Test
    public void testGetSupportedConversions() {
        // Retrieve the map of supported conversions (source class -> set of target classes)
        Map<Class<?>, Set<Class<?>>> conversions = Converter.getSupportedConversions();

        // Basic sanity checks
        assertNotNull("The returned map must not be null", conversions);
        assertFalse("The returned map must contain at least one entry", conversions.isEmpty());

        // Verify that a well‑known conversion is present.
        // The Cedar Converter ships with a built‑in conversion from String to Integer.
        Set<Class<?>> stringTargets = conversions.get(String.class);
        assertNotNull("There should be an entry for java.lang.String", stringTargets);
        assertTrue("java.lang.String should be convertible to java.lang.Integer",
                stringTargets.contains(Integer.class));

        // Ensure that every key and every target class is non‑null (they are already Class objects)
        for (Map.Entry<Class<?>, Set<Class<?>>> entry : conversions.entrySet()) {
            Class<?> sourceClass = entry.getKey();
            assertNotNull("Source class must not be null", sourceClass);

            Set<Class<?>> targetSet = entry.getValue();
            assertNotNull("Target set for " + sourceClass.getName() + " must not be null", targetSet);
            for (Class<?> targetClass : targetSet) {
                assertNotNull("Target class in set for " + sourceClass.getName() + " must not be null", targetClass);
            }
        }
    }
}
