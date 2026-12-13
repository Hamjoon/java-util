package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Collections;
import java.util.Map;
import java.util.Set;

/**
 * Tests the {@code Converter#allSupportedConversions()} method.
 */
public class Converter_allSupportedConversions_5_SBDTest {

    @Test
    public void testAllSupportedConversions() {
        // Retrieve the conversion map
        Map<Class<?>, Set<Class<?>>> map = Converter.allSupportedConversions();

        // Basic sanity checks
        assertNotNull("Conversion map must not be null", map);
        assertFalse("Conversion map must contain at least one entry", map.isEmpty());

        // Verify that a well‑known source type (String) is present and can be converted
        // to a typical target type (Integer). Adjust the expected target if the library
        // does not support this conversion – the test will fail, indicating a change.
        Set<Class<?>> stringTargets = map.get(String.class);
        assertNotNull("String source class should be present in the map", stringTargets);
        assertThat("String should be convertible to Integer", stringTargets, Matchers.hasItem(Integer.class));

        // The map returned by the API is expected to be immutable.
        try {
            map.put(Object.class, Collections.emptySet());
            fail("The conversion map should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // Expected behaviour
        }

        // Each target set should also be immutable.
        for (Set<Class<?>> targets : map.values()) {
            try {
                targets.add(Object.class);
                fail("Target class sets should be unmodifiable");
            } catch (UnsupportedOperationException ignored) {
                // Expected behaviour
            }
        }

        // Subsequent calls should return the same (cached) instance.
        Map<Class<?>, Set<Class<?>>> secondCall = Converter.allSupportedConversions();
        assertSame("Subsequent calls should return the same map instance", map, secondCall);
    }
}
