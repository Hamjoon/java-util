package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class Converter_getSupportedConversions_6_SBDUTest {

    @Test
    public void testGetSupportedConversions() {
        // Retrieve the map of supported conversions (class‑based)
        Map<Class<?>, Set<Class<?>>> conversions = Converter.getSupportedConversions();

        // The map itself must never be null
        assertNotNull("The conversions map should not be null", conversions);

        // The map should contain at least one entry – the library always supports String conversions
        assertFalse("The conversions map should contain entries", conversions.isEmpty());

        // Verify that the source type java.lang.String is present
        assertTrue("Conversions should contain a key for java.lang.String",
                conversions.containsKey(String.class));

        // Retrieve the set of target types for String
        Set<Class<?>> stringTargets = conversions.get(String.class);
        assertNotNull("Target set for java.lang.String should not be null", stringTargets);
        assertFalse("Target set for java.lang.String should not be empty", stringTargets.isEmpty());

        // Common conversion that the library provides: String -> Integer
        assertTrue("String should be convertible to Integer",
                stringTargets.contains(Integer.class));

        // Another typical conversion: String -> Long (ensure the map reflects direct support)
        assertTrue("String should be convertible to Long",
                stringTargets.contains(Long.class));

        // Verify that a conversion that is *not* supported is indeed absent.
        // For example, converting String directly to Thread is not a standard conversion.
        assertFalse("String should not be convertible to Thread",
                stringTargets.contains(Thread.class));
    }
}
