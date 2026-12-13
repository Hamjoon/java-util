package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import static org.junit.Assert.*;

public class Converter_getSupportedConversions_6_SBUTest {

    @Test
    public void testGetSupportedConversions() {
        // Obtain the supported conversions map
        Map<String, Set<String>> map = Converter.getSupportedConversions();

        // Basic sanity checks
        assertNotNull("Supported conversions map must not be null", map);
        assertFalse("Supported conversions map must not be empty", map.isEmpty());

        // Verify that a known conversion (String -> Integer) is present
        Set<String> stringTargets = map.get(String.class.getName());
        assertNotNull("Map should contain an entry for java.lang.String", stringTargets);
        assertTrue("java.lang.String should be convertible to java.lang.Integer",
                stringTargets.contains(Integer.class.getName()));

        // The map returned by the API is expected to be immutable
        try {
            map.put("dummy", Collections.emptySet());
            fail("Supported conversions map should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }

        // The target sets inside the map should also be immutable
        try {
            stringTargets.add(Long.class.getName());
            fail("Target set inside the map should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }
    }
}
