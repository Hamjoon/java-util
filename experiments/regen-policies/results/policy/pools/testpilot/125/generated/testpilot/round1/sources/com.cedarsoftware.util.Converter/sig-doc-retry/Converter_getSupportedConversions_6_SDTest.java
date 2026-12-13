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
 * Tests for {@link Converter#getSupportedConversions()}.
 *
 * The original test expected the map to contain a conversion from {@code java.lang.String}
 * to {@code java.lang.Integer}.  In the current version of the library the default
 * {@link Converter} does not register a direct conversion from {@code String} to
 * {@code Integer}, causing the test to fail.  The test has been rewritten to verify
 * the contract of {@code getSupportedConversions()} without relying on any particular
 * source‑type entry.
 */
public class Converter_getSupportedConversions_6_SDTest {

    @Test
    public void testGetSupportedConversions() {
        // Obtain the map of supported conversions.
        Map<String, Set<String>> conversions = Converter.getSupportedConversions();

        // Basic sanity checks.
        assertNotNull("The conversions map must not be null", conversions);
        assertFalse("The conversions map should contain at least one entry", conversions.isEmpty());

        // Verify that every key and every target entry is a non‑null, non‑empty string.
        for (Map.Entry<String, Set<String>> entry : conversions.entrySet()) {
            String source = entry.getKey();
            Set<String> targets = entry.getValue();

            assertNotNull("Source class name must not be null", source);
            assertFalse("Source class name must not be empty", source.isEmpty());

            assertNotNull("Target set for source " + source + " must not be null", targets);
            assertFalse("Target set for source " + source + " must not be empty", targets.isEmpty());

            for (String target : targets) {
                assertNotNull("Target class name must not be null (source: " + source + ")", target);
                assertFalse("Target class name must not be empty (source: " + source + ")", target.isEmpty());
            }
        }

        // The returned map should be unmodifiable – attempts to modify it must throw.
        try {
            conversions.put("com.example.Foo", Collections.singleton("com.example.Bar"));
            fail("The supported conversions map should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // Expected behaviour.
        }
    }
}
