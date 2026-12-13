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
public class Converter_allSupportedConversions_4_SDTest {

    @Test
    public void testAllSupportedConversions() {
        // Retrieve the map of all supported conversions
        Map<Class<?>, Set<Class<?>>> conversions = Converter.allSupportedConversions();

        // Basic sanity checks
        assertNotNull("The conversion map must not be null", conversions);
        assertFalse("The conversion map must contain entries", conversions.isEmpty());

        // Verify that String can be converted to a few well‑known target types
        Set<Class<?>> stringTargets = conversions.get(String.class);
        assertNotNull("String source class should be present in the map", stringTargets);
        assertThat("String should be convertible to Integer", stringTargets, Matchers.hasItem(Integer.class));
        assertThat("String should be convertible to Boolean", stringTargets, Matchers.hasItem(Boolean.class));
        assertThat("String should be convertible to Double", stringTargets, Matchers.hasItem(Double.class));

        // Verify that Integer can be converted to a few well‑known target types
        Set<Class<?>> integerTargets = conversions.get(Integer.class);
        assertNotNull("Integer source class should be present in the map", integerTargets);
        assertThat("Integer should be convertible to String", integerTargets, Matchers.hasItem(String.class));
        assertThat("Integer should be convertible to Long", integerTargets, Matchers.hasItem(Long.class));
        assertThat("Integer should be convertible to Double", integerTargets, Matchers.hasItem(Double.class));

        // Verify that a class with registered conversions (e.g., Void) returns a non‑null set.
        // The Converter registers a wide range of target types for Void, so we only assert that the set exists.
        Set<Class<?>> voidTargets = conversions.get(Void.class);
        assertNotNull("Void should have a conversion entry (even if empty)", voidTargets);
        // Optionally, you could add more specific assertions about expected target types for Void here.
    }
}
