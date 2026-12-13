package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link Converter#getSupportedConversions()}.
 */
public class Converter_getSupportedConversions_4_SBDTest {

    @Test
    public void testGetSupportedConversions() {
        // Obtain the map of supported conversions
        Map<String, Set<String>> conversions = Converter.getSupportedConversions();

        // Basic sanity checks
        assertNotNull("The conversions map must not be null", conversions);
        assertFalse("The conversions map must contain entries", conversions.isEmpty());

        // Verify that a well‑known source type is present (String)
        String stringClassName = String.class.getName();
        assertTrue("Conversions should contain key for java.lang.String", conversions.containsKey(stringClassName));

        Set<String> stringTargets = conversions.get(stringClassName);
        assertNotNull("Target set for java.lang.String must not be null", stringTargets);
        assertFalse("Target set for java.lang.String must not be empty", stringTargets.isEmpty());

        // Expected common conversions from String
        assertTrue("String should be convertible to Integer",
                stringTargets.contains(Integer.class.getName()));
        assertTrue("String should be convertible to Boolean",
                stringTargets.contains(Boolean.class.getName()));
        assertTrue("String should be convertible to Double",
                stringTargets.contains(Double.class.getName()));

        // Verify immutability of the returned map
        try {
            conversions.put("com.example.Fake", java.util.Collections.emptySet());
            fail("Returned map should be immutable");
        } catch (UnsupportedOperationException expected) {
            // expected behavior
        }

        // Verify immutability of the target set for String
        try {
            stringTargets.add(Long.class.getName());
            fail("Returned target set should be immutable");
        } catch (UnsupportedOperationException expected) {
            // expected behavior
        }
    }
}
