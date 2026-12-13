package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class Converter_getSupportedConversions_9_SDUTest {

    @Test
    public void testGetSupportedConversions() {
        // Retrieve the map of supported conversions (class‑name based)
        Map<String, Set<String>> conversions = Converter.getSupportedConversions();

        // Basic sanity checks
        assertNotNull("The returned map must not be null", conversions);
        assertFalse("The map of supported conversions should not be empty", conversions.isEmpty());

        // The library always registers a conversion from String to Integer (among many others)
        String source = String.class.getName();          // "java.lang.String"
        String target = Integer.class.getName();         // "java.lang.Integer"

        assertTrue("The map should contain a key for java.lang.String", conversions.containsKey(source));

        Set<String> targets = conversions.get(source);
        assertNotNull("The target set for java.lang.String must not be null", targets);
        assertTrue("java.lang.Integer should be a supported target for java.lang.String",
                targets.contains(target));

        // Verify that the target set is also non‑empty (String can be converted to several types)
        assertFalse("The target set for java.lang.String should contain at least one entry", targets.isEmpty());
    }
}
