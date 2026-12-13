package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.Set;

/**
 * Tests the {@code Converter.allSupportedConversions()} method.
 *
 * The test verifies that the method returns a non‑null, non‑empty map,
 * that the map contains expected conversion entries (e.g. {@code String → Integer}),
 * and that each entry's target set is non‑null and contains at least one class.
 */
public class Converter_allSupportedConversions_3_SBTest {

    @Test
    public void testAllSupportedConversions() {
        // Obtain the conversion map from the static helper.
        Map<Class<?>, Set<Class<?>>> conversions = Converter.allSupportedConversions();

        // Basic sanity checks.
        assertNotNull("Conversion map must not be null", conversions);
        assertFalse("Conversion map must contain at least one entry", conversions.isEmpty());

        // Verify that a known source type (String) is present.
        Set<Class<?>> stringTargets = conversions.get(String.class);
        assertNotNull("String source type should be present in the map", stringTargets);
        assertFalse("String source type must map to at least one target type", stringTargets.isEmpty());

        // The library is expected to support conversion from String to numeric and boolean types.
        // At least one of these common targets should be present.
        boolean hasCommonTarget = stringTargets.contains(Integer.class) ||
                                  stringTargets.contains(Long.class) ||
                                  stringTargets.contains(Boolean.class) ||
                                  stringTargets.contains(Double.class);
        assertTrue("String should be convertible to a common primitive wrapper (e.g., Integer, Long, Boolean, Double)",
                   hasCommonTarget);

        // Ensure that every entry in the map has a non‑null, non‑empty target set.
        for (Map.Entry<Class<?>, Set<Class<?>>> entry : conversions.entrySet()) {
            assertNotNull("Target set for source type " + entry.getKey() + " must not be null",
                          entry.getValue());
            assertFalse("Target set for source type " + entry.getKey() + " must not be empty",
                        entry.getValue().isEmpty());
        }
    }
}
