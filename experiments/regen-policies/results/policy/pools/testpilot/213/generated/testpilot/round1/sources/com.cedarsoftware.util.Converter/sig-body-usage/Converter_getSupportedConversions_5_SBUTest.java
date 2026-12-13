package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;
import java.util.Set;

/**
 * Tests the static {@code Converter#getSupportedConversions()} method.
 * The test verifies that the returned map is non‑null, non‑empty and that
 * every conversion listed in the map is actually reported as supported by
 * a {@link Converter} instance.
 */
public class Converter_getSupportedConversions_5_SBUTest {

    @Test
    public void testGetSupportedConversions() {
        // Obtain the map of supported conversions (String class names → Set of target class names)
        Map<String, Set<String>> conversions = Converter.getSupportedConversions();

        // Basic sanity checks
        assertNotNull("The conversions map must not be null", conversions);
        assertFalse("The conversions map must contain at least one entry", conversions.isEmpty());

        // Create a Converter instance to query for support
        Converter converter = new Converter();

        // Verify that every entry reported by the map is indeed supported by the Converter
        for (Map.Entry<String, Set<String>> entry : conversions.entrySet()) {
            String sourceName = entry.getKey();
            Set<String> targetNames = entry.getValue();

            assertNotNull("Source class name must not be null", sourceName);
            assertNotNull("Target set must not be null for source: " + sourceName, targetNames);
            assertFalse("Target set must not be empty for source: " + sourceName, targetNames.isEmpty());

            Class<?> sourceClass;
            try {
                sourceClass = Class.forName(sourceName);
            } catch (ClassNotFoundException e) {
                fail("Source class not found: " + sourceName);
                return; // unreachable, but keeps the compiler happy
            }

            for (String targetName : targetNames) {
                assertNotNull("Target class name must not be null (source: " + sourceName + ")", targetName);
                Class<?> targetClass;
                try {
                    targetClass = Class.forName(targetName);
                } catch (ClassNotFoundException e) {
                    fail("Target class not found: " + targetName + " (source: " + sourceName + ")");
                    continue;
                }

                // The Converter should claim this conversion is supported
                assertTrue(
                    "Converter should support conversion from " + sourceName + " to " + targetName,
                    converter.isConversionSupportedFor(sourceClass, targetClass)
                );
            }
        }
    }
}
