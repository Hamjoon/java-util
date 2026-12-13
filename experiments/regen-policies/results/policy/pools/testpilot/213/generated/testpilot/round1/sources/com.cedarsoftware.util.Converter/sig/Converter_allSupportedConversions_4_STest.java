package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link Converter#allSupportedConversions()}.
 */
public class Converter_allSupportedConversions_4_STest {

    @Test
    public void testAllSupportedConversions() {
        // Obtain the map of supported conversions
        Map<Class<?>, Set<Class<?>>> conversions = Converter.allSupportedConversions();

        // Basic sanity checks
        assertNotNull("The conversion map must not be null", conversions);
        assertFalse("The conversion map must contain at least one entry", conversions.isEmpty());

        // Verify that String can be converted to a few common target types
        Set<Class<?>> stringTargets = conversions.get(String.class);
        assertNotNull("String should be a source type in the map", stringTargets);
        assertThat("String should be convertible to Integer", stringTargets, Matchers.hasItem(Integer.class));
        assertThat("String should be convertible to Long", stringTargets, Matchers.hasItem(Long.class));
        assertThat("String should be convertible to Boolean", stringTargets, Matchers.hasItem(Boolean.class));
        assertThat("String should be convertible to Double", stringTargets, Matchers.hasItem(Double.class));

        // Verify that Integer can be converted back to String and to other numeric types
        Set<Class<?>> integerTargets = conversions.get(Integer.class);
        assertNotNull("Integer should be a source type in the map", integerTargets);
        assertThat("Integer should be convertible to String", integerTargets, Matchers.hasItem(String.class));
        assertThat("Integer should be convertible to Long", integerTargets, Matchers.hasItem(Long.class));
        assertThat("Integer should be convertible to Double", integerTargets, Matchers.hasItem(Double.class));

        // Verify that Boolean can be converted to String
        Set<Class<?>> booleanTargets = conversions.get(Boolean.class);
        assertNotNull("Boolean should be a source type in the map", booleanTargets);
        assertThat("Boolean should be convertible to String", booleanTargets, Matchers.hasItem(String.class));

        // Verify that a known target type (e.g., java.util.Date) can be produced from String
        Set<Class<?>> dateTargets = conversions.get(String.class);
        assertThat("String should be convertible to java.util.Date", dateTargets, Matchers.hasItem(java.util.Date.class));

        // Spot‑check that the map does not contain unexpected null keys or values
        for (Map.Entry<Class<?>, Set<Class<?>>> entry : conversions.entrySet()) {
            assertNotNull("Source type key must not be null", entry.getKey());
            assertNotNull("Target type set must not be null for source " + entry.getKey(), entry.getValue());
            // Each target set must not contain null entries
            for (Class<?> target : entry.getValue()) {
                assertNotNull("Target type must not be null for source " + entry.getKey(), target);
            }
        }
    }
}
