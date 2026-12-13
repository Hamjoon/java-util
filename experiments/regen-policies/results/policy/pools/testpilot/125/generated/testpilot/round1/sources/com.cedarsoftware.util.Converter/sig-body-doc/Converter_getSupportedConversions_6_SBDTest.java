package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.Set;
import java.util.Collections;

/**
 * Tests for {@link Converter#getSupportedConversions()}.
 */
public class Converter_getSupportedConversions_6_SBDTest {

    @Test
    public void testGetSupportedConversions() {
        // Retrieve the map of supported conversions
        Map<String, Set<String>> conversions = Converter.getSupportedConversions();

        // Basic sanity checks
        assertNotNull("The conversions map must not be null", conversions);
        assertFalse("The conversions map should contain entries", conversions.isEmpty());

        // Verify that a well‑known source type is present
        Set<String> stringTargets = conversions.get("java.lang.String");
        assertNotNull("Conversions for java.lang.String should be present", stringTargets);
        assertFalse("Target set for java.lang.String should not be empty", stringTargets.isEmpty());

        // Verify a specific expected conversion (String → Integer) is registered
        assertTrue("java.lang.String should be convertible to java.lang.Integer",
                stringTargets.contains("java.lang.Integer"));

        // The map returned by the API is expected to be immutable – attempts to modify should fail
        try {
            conversions.put("com.example.Fake", Collections.emptySet());
            fail("The conversions map should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }

        // Likewise, each target set should be immutable
        try {
            stringTargets.add("java.lang.Boolean");
            fail("The target set for java.lang.String should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }
    }
}
