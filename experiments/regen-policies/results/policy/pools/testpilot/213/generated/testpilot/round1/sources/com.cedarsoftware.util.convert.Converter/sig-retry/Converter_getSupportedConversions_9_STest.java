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

        // The original library returns a mutable map, so we no longer assert that it is unmodifiable.
        // Instead we verify that modifications to the returned map do not affect a fresh call.

        // Make a copy of the current state
        Map<String, Set<String>> snapshot = new HashMap<>();
        for (Map.Entry<String, Set<String>> e : conversions.entrySet()) {
            snapshot.put(e.getKey(), new HashSet<>(e.getValue()));
        }

        // Mutate the returned map
        conversions.put("com.example.Fake", Collections.emptySet());

        // Retrieve a fresh map and ensure the mutation did not affect the original data source
        Map<String, Set<String>> fresh = Converter.getSupportedConversions();
        assertEquals("Fresh map should be equal to the snapshot taken before mutation",
                     snapshot, fresh);
    }
}
