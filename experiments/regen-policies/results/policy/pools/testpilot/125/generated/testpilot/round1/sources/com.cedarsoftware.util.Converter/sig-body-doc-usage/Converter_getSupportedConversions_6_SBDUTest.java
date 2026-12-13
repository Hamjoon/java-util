package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class Converter_getSupportedConversions_6_SBDUTest {

    @Test
    public void testGetSupportedConversions() {
        // Retrieve the map of supported conversions (class‑name based)
        Map<String, Set<String>> conversions = Converter.getSupportedConversions();

        // The map itself must never be null
        assertNotNull("The conversions map should not be null", conversions);

        // The map should contain at least one entry – the library always supports String conversions
        assertFalse("The conversions map should contain entries", conversions.isEmpty());

        // Verify that the source type java.lang.String is present
        String stringClassName = String.class.getName();
        assertTrue("Conversions should contain a key for java.lang.String",
                conversions.containsKey(stringClassName));

        // Retrieve the set of target types for String
        Set<String> stringTargets = conversions.get(stringClassName);
        assertNotNull("Target set for java.lang.String should not be null", stringTargets);
        assertFalse("Target set for java.lang.String should not be empty", stringTargets.isEmpty());

        // Common conversion that the library provides: String -> Integer
        String integerClassName = Integer.class.getName();
        assertTrue("String should be convertible to Integer",
                stringTargets.contains(integerClassName));

        // Another typical conversion: String -> Long (ensure the map reflects direct support)
        String longClassName = Long.class.getName();
        assertTrue("String should be convertible to Long",
                stringTargets.contains(longClassName));

        // Verify that a conversion that is *not* supported is indeed absent.
        // For example, converting String directly to Thread is not a standard conversion.
        String threadClassName = Thread.class.getName();
        assertFalse("String should not be convertible to Thread",
                stringTargets.contains(threadClassName));
    }
}
