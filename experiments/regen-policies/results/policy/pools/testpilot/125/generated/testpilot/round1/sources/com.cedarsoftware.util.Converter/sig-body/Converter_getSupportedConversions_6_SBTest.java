package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class Converter_getSupportedConversions_6_SBTest {

    @Test
    public void testGetSupportedConversions() {
        // Obtain the map of supported conversions
        Map<String, Set<String>> conversions = Converter.getSupportedConversions();

        // The map itself must never be null
        assertNotNull("The conversions map should not be null", conversions);

        // The map should contain at least one entry (the library always supports some conversion)
        assertFalse("The conversions map should not be empty", conversions.isEmpty());

        // Verify that a well‑known conversion (String → Integer) is present
        String source = String.class.getName();          // "java.lang.String"
        String target = Integer.class.getName();        // "java.lang.Integer"

        assertTrue("The map should contain a key for String conversions", conversions.containsKey(source));

        Set<String> targets = conversions.get(source);
        assertNotNull("The target set for String should not be null", targets);
        assertTrue("String → Integer conversion should be supported", targets.contains(target));

        // The returned map must be immutable – attempts to modify it should throw UnsupportedOperationException
        try {
            conversions.put("foo", Collections.emptySet());
            fail("Expected UnsupportedOperationException when modifying the returned map");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }

        // Likewise, each target set must be immutable
        try {
            targets.add("java.lang.Double");
            fail("Expected UnsupportedOperationException when modifying a target set");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }
    }
}
