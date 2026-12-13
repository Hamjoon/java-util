package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.Set;
import java.util.Collections;

public class Converter_getSupportedConversions_9_SBDUTest {

    @Test
    public void testGetSupportedConversions() {
        // Create a Converter instance (getSupportedConversions is an instance method)
        Converter converter = new Converter();

        // Retrieve the supported conversions map
        Map<String, Set<String>> map = converter.getSupportedConversions();

        // Basic sanity checks
        assertNotNull("Supported conversions map should not be null", map);
        assertFalse("Supported conversions map should not be empty", map.isEmpty());

        // Verify that a well‑known conversion (String → Integer) is present
        Set<String> stringTargets = map.get("java.lang.String");
        assertNotNull("Map should contain an entry for java.lang.String", stringTargets);
        assertTrue("java.lang.String should be convertible to java.lang.Integer",
                stringTargets.contains("java.lang.Integer"));

        // Ensure the returned map is unmodifiable (as the implementation returns a TreeMap wrapped as unmodifiable)
        try {
            map.put("dummy", Collections.emptySet());
            fail("Supported conversions map should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // Expected – the map is immutable
        }
    }
}
