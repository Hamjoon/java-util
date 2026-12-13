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
 *
 * The original test expected the returned map and its inner sets to be
 * unmodifiable. In the current version of the library the map is mutable,
 * but a defensive copy is returned – mutating the copy must not affect
 * subsequent calls to {@code Converter.getSupportedConversions()}.
 *
 * This test has been updated to reflect that contract.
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

        // -----------------------------------------------------------------
        // The map returned by Converter.getSupportedConversions() is mutable,
        // but it must be a defensive copy. Mutating it must not affect a
        // subsequent call to the method.
        // -----------------------------------------------------------------
        // 1. Mutate the map
        conversions.put("com.example.Fake", Collections.emptySet());

        // 2. Verify that the mutation succeeded on the local copy
        assertTrue("Local copy should contain the fake entry after mutation",
                conversions.containsKey("com.example.Fake"));

        // 3. Obtain a fresh map and ensure the fake entry is NOT present
        Map<String, Set<String>> freshCopy = Converter.getSupportedConversions();
        assertFalse("Fresh conversion map must not contain the previously added fake entry",
                freshCopy.containsKey("com.example.Fake"));

        // -----------------------------------------------------------------
        // 4. Mutate one of the inner target sets
        // -----------------------------------------------------------------
        // Choose any existing source key
        String anySource = conversions.keySet().iterator().next();
        Set<String> anyTargets = conversions.get(anySource);
        anyTargets.add("com.example.FakeTarget");

        // Verify mutation on the local copy
        assertTrue("Local target set should contain the fake target after mutation",
                anyTargets.contains("com.example.FakeTarget"));

        // 5. Get a new conversion map and ensure the inner set is unchanged
        Map<String, Set<String>> freshCopy2 = Converter.getSupportedConversions();
        Set<String> freshTargets = freshCopy2.get(anySource);
        assertNotNull("Fresh target set must not be null", freshTargets);
        assertFalse("Fresh target set must not contain the previously added fake target",
                freshTargets.contains("com.example.FakeTarget"));
    }
}
