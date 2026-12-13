package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class Converter_allSupportedConversions_3_STest {

    @Test
    public void testAllSupportedConversions() {
        // Obtain the map of all supported conversions
        Map<Class<?>, Set<Class<?>>> conversions = Converter.allSupportedConversions();

        // Basic sanity checks
        assertNotNull("The conversion map must not be null", conversions);
        assertFalse("The conversion map must contain entries", conversions.isEmpty());

        // Verify that a few well‑known conversions are present
        assertTrue("String should be a source type", conversions.containsKey(String.class));
        Set<Class<?>> fromString = conversions.get(String.class);
        assertNotNull("Target set for String must not be null", fromString);
        assertTrue("String → Integer conversion should be supported", fromString.contains(Integer.class));
        assertTrue("String → Boolean conversion should be supported", fromString.contains(Boolean.class));

        assertTrue("Integer should be a source type", conversions.containsKey(Integer.class));
        Set<Class<?>> fromInteger = conversions.get(Integer.class);
        assertNotNull("Target set for Integer must not be null", fromInteger);
        assertTrue("Integer → String conversion should be supported", fromInteger.contains(String.class));
        assertTrue("Integer → Long conversion should be supported", fromInteger.contains(Long.class));

        // The map returned by the API is expected to be immutable.
        // Attempting to modify it should throw UnsupportedOperationException.
        try {
            conversions.put(Double.class, Set.of(String.class));
            fail("Modifying the conversion map should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }

        // Likewise, each target set should be immutable.
        try {
            fromString.add(Double.class);
            fail("Modifying a target set should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }

        // Ensure that the map does not expose internal mutable collections.
        // Re‑fetch the set for a known source and verify it is still unmodifiable.
        Set<Class<?>> refreshedFromString = Converter.allSupportedConversions().get(String.class);
        try {
            refreshedFromString.remove(Integer.class);
            fail("Removing from a target set should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }
    }
}
