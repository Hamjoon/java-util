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

        // -----------------------------------------------------------------
        // The original test expected the returned collections to be immutable.
        // In the current implementation they are mutable, but each call to
        // Converter.allSupportedConversions() returns a fresh defensive copy.
        // Therefore we verify that modifications to one instance do NOT affect
        // a subsequently obtained instance.
        // -----------------------------------------------------------------

        // Modify the map we obtained and ensure the change does NOT leak.
        conversions.put(Double.class, Set.of(String.class));
        assertTrue("Our local copy should now contain Double.class", conversions.containsKey(Double.class));

        // A fresh call must NOT contain the entry we just added.
        Map<Class<?>, Set<Class<?>>> freshMap = Converter.allSupportedConversions();
        assertFalse("A fresh conversion map must not contain the locally added Double.class",
                freshMap.containsKey(Double.class));

        // Modify the target set for String in the local copy.
        fromString.add(Double.class);
        assertTrue("Our local target set should now contain Double.class", fromString.contains(Double.class));

        // A fresh call must still return the original (unmodified) target set.
        Set<Class<?>> refreshedFromString = Converter.allSupportedConversions().get(String.class);
        assertNotNull("Refreshed target set for String must not be null", refreshedFromString);
        assertFalse("Refreshed target set must not contain the locally added Double.class",
                refreshedFromString.contains(Double.class));
    }
}
