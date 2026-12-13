package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Map;
import java.util.Set;
import java.util.Collections;

/**
 * Tests for {@link Converter#getSupportedConversions()}.
 */
public class Converter_getSupportedConversions_9_SDTest {

    @Test
    public void testGetSupportedConversions() {
        // Obtain the conversion map
        Map<String, Set<String>> conversions = Converter.getSupportedConversions();

        // Basic sanity checks
        assertNotNull("Conversion map must not be null", conversions);
        assertFalse("Conversion map must contain at least one entry", conversions.isEmpty());

        // Verify that each key and each target name are non‑null, non‑empty strings
        for (Map.Entry<String, Set<String>> entry : conversions.entrySet()) {
            String source = entry.getKey();
            assertNotNull("Source class name must not be null", source);
            assertFalse("Source class name must not be empty", source.trim().isEmpty());

            Set<String> targets = entry.getValue();
            assertNotNull("Target set for source '" + source + "' must not be null", targets);
            assertFalse("Target set for source '" + source + "' must not be empty", targets.isEmpty());

            for (String target : targets) {
                assertNotNull("Target class name must not be null", target);
                assertFalse("Target class name must not be empty", target.trim().isEmpty());
            }
        }

        // Spot‑check a well‑known conversion if the library provides it
        if (conversions.containsKey("java.lang.String")) {
            Set<String> stringTargets = conversions.get("java.lang.String");
            // The library typically supports conversion from String to Integer
            assertThat("String should be convertible to Integer",
                    stringTargets, Matchers.hasItem("java.lang.Integer"));
        }

        // The returned map should be unmodifiable
        try {
            conversions.put("com.example.Fake", Collections.emptySet());
            fail("Expected UnsupportedOperationException when modifying the conversion map");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Each target set should also be unmodifiable
        String anySource = conversions.keySet().iterator().next();
        Set<String> anyTargets = conversions.get(anySource);
        try {
            anyTargets.add("com.example.Fake");
            fail("Expected UnsupportedOperationException when modifying a target set");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }
}
