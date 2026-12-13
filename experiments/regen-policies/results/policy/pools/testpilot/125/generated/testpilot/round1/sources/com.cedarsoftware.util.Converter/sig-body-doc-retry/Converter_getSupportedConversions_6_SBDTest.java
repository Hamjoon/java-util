package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

/**
 * Tests for {@link Converter#getSupportedConversions()}.
 *
 * The original test used {@code String} class names as map keys, but the
 * {@code Converter} API actually returns a map keyed by {@code Class}
 * objects.  This version uses the correct key/value types and also adds a
 * simple dummy class for the immutability checks.
 */
public class Converter_getSupportedConversions_6_SBDTest {

    /** Dummy class used only for the immutability test. */
    private static final class Fake {}

    @Test
    public void testGetSupportedConversions() {
        // Retrieve the map of supported conversions
        Map<Class<?>, Set<Class<?>>> conversions = Converter.getSupportedConversions();

        // Basic sanity checks
        assertNotNull("The conversions map must not be null", conversions);
        assertFalse("The conversions map should contain entries", conversions.isEmpty());

        // Verify that a well‑known source type is present
        Set<Class<?>> stringTargets = conversions.get(String.class);
        assertNotNull("Conversions for java.lang.String should be present", stringTargets);
        assertFalse("Target set for java.lang.String should not be empty", stringTargets.isEmpty());

        // Verify a specific expected conversion (String → Integer) is registered
        assertTrue("java.lang.String should be convertible to java.lang.Integer",
                stringTargets.contains(Integer.class));

        // The map returned by the API is expected to be immutable – attempts to modify should fail
        try {
            conversions.put(Fake.class, Collections.emptySet());
            fail("The conversions map should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }

        // Likewise, each target set should be immutable
        try {
            stringTargets.add(Boolean.class);
            fail("The target set for java.lang.String should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }
    }
}
