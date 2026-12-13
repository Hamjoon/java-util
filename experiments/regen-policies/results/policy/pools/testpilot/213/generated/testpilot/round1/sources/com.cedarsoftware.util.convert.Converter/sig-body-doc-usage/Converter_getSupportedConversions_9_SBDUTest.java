package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link Converter#getSupportedConversions()}.
 */
public class Converter_getSupportedConversions_9_SBDUTest {

    @Test
    public void testGetSupportedConversions() {
        // Retrieve the map of supported conversions (class name -> set of target class names)
        Map<String, Set<String>> conversions = Converter.getSupportedConversions();

        // Basic sanity checks
        assertNotNull("The returned map must not be null", conversions);
        assertFalse("The returned map must contain at least one entry", conversions.isEmpty());

        // Verify that a well‑known conversion is present.
        // The Cedar Converter ships with a built‑in conversion from String to Integer.
        Set<String> stringTargets = conversions.get("java.lang.String");
        assertNotNull("There should be an entry for java.lang.String", stringTargets);
        assertTrue("java.lang.String should be convertible to java.lang.Integer",
                stringTargets.contains("java.lang.Integer"));

        // Ensure that every key and every target name can be resolved to a Class.
        for (Map.Entry<String, Set<String>> entry : conversions.entrySet()) {
            String sourceName = entry.getKey();
            try {
                Class.forName(sourceName);
            } catch (ClassNotFoundException e) {
                fail("Source class name cannot be loaded: " + sourceName);
            }

            for (String targetName : entry.getValue()) {
                try {
                    Class.forName(targetName);
                } catch (ClassNotFoundException e) {
                    fail("Target class name cannot be loaded: " + targetName);
                }
            }
        }
    }
}
