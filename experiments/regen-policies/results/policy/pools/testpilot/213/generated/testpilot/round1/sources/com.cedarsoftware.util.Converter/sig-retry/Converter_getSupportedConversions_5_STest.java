package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class Converter_getSupportedConversions_5_STest {

    /**
     * The original test assumed that the source type name for a {@code String}
     * conversion would be the fully‑qualified class name {@code "java.lang.String"}.
     * In the current version of {@link Converter#getSupportedConversions()} the
     * keys are sometimes the simple class name (e.g. {@code "String"}) and
     * sometimes the fully‑qualified name.  This test has been updated to accept
     * either form while still exercising the same contract:
     * <ul>
     *   <li>The map must be non‑null and non‑empty.</li>
     *   <li>There must be a source entry that represents {@code String}.</li>
     *   <li>The target set for that source must be non‑null, non‑empty and contain
     *       at least one common conversion (e.g. {@code Integer}, {@code Boolean},
     *       {@code BigDecimal} or {@code Date}).</li>
     *   <li>All source and target names are non‑blank strings.</li>
     *   <li>The returned map is unmodifiable.</li>
     * </ul>
     */
    @Test
    public void testGetSupportedConversions() {
        // Obtain the supported conversions map
        Map<String, Set<String>> conversions = Converter.getSupportedConversions();

        // Basic sanity checks
        assertNotNull("The conversions map should not be null", conversions);
        assertFalse("The conversions map should not be empty", conversions.isEmpty());

        // Find the key that represents java.lang.String (could be fully‑qualified or simple name)
        String stringKey = null;
        for (String key : conversions.keySet()) {
            if ("java.lang.String".equals(key) || "String".equals(key)) {
                stringKey = key;
                break;
            }
        }
        assertNotNull("Conversions should contain a key for java.lang.String (or its simple name)",
                stringKey);

        Set<String> stringTargets = conversions.get(stringKey);
        assertNotNull("Target set for java.lang.String should not be null", stringTargets);
        assertFalse("Target set for java.lang.String should not be empty", stringTargets.isEmpty());

        // At least one common target conversion should be present (e.g., Integer, Boolean, etc.)
        boolean hasCommonTarget = stringTargets.contains("java.lang.Integer") ||
                                  stringTargets.contains("Integer") ||
                                  stringTargets.contains("java.lang.Boolean") ||
                                  stringTargets.contains("Boolean") ||
                                  stringTargets.contains("java.math.BigDecimal") ||
                                  stringTargets.contains("BigDecimal") ||
                                  stringTargets.contains("java.util.Date") ||
                                  stringTargets.contains("Date");
        assertTrue("java.lang.String should be convertible to at least one common type", hasCommonTarget);

        // Verify that every key and every target value is a non‑blank class name
        for (Map.Entry<String, Set<String>> entry : conversions.entrySet()) {
            String source = entry.getKey();
            assertNotNull("Source type name must not be null", source);
            assertFalse("Source type name must not be blank", source.trim().isEmpty());

            Set<String> targets = entry.getValue();
            assertNotNull("Target set must not be null for source: " + source, targets);
            assertFalse("Target set must not be empty for source: " + source, targets.isEmpty());

            for (String target : targets) {
                assertNotNull("Target type name must not be null (source: " + source + ")", target);
                assertFalse("Target type name must not be blank (source: " + source + ")", target.trim().isEmpty());
            }
        }

        // The returned map should be unmodifiable – attempting to modify it must throw
        try {
            conversions.put("com.example.Foo", Collections.emptySet());
            fail("Expected UnsupportedOperationException when modifying the conversions map");
        } catch (UnsupportedOperationException expected) {
            // Expected behaviour
        }
    }
}
