package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class Converter_getSupportedConversions_9_STest {

    @Test
    public void testGetSupportedConversions() {
        // Obtain the supported conversions map
        Map<String, Set<String>> conversions = Converter.getSupportedConversions();

        // Basic sanity checks
        assertNotNull("The returned map should not be null", conversions);
        assertFalse("The map should contain at least one conversion entry", conversions.isEmpty());

        // Verify each entry contains non‑null, non‑empty data
        for (Map.Entry<String, Set<String>> entry : conversions.entrySet()) {
            assertNotNull("Source type name should not be null", entry.getKey());

            Set<String> targets = entry.getValue();
            assertNotNull("Target set should not be null for source " + entry.getKey(), targets);
            assertFalse("Target set for source " + entry.getKey() + " should not be empty", targets.isEmpty());

            for (String target : targets) {
                assertNotNull("Target type name should not be null for source " + entry.getKey(), target);
            }
        }

        // Verify the map is unmodifiable
        try {
            conversions.put("com.example.Fake", Collections.emptySet());
            fail("Map should be unmodifiable and throw UnsupportedOperationException on put");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Verify each target set is unmodifiable
        Set<String> anySet = conversions.values().iterator().next();
        try {
            anySet.add("com.example.Fake");
            fail("Target set should be unmodifiable and throw UnsupportedOperationException on add");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }
}
