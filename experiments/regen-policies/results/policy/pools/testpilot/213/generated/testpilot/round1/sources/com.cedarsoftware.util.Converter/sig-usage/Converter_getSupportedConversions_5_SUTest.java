package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.Set;
import java.util.Collections;

public class Converter_getSupportedConversions_5_SUTest {

    @Test
    public void testGetSupportedConversions() {
        // Retrieve the supported conversions map
        Map<String, Set<String>> map = Converter.getSupportedConversions();

        // Basic sanity checks
        assertNotNull("Supported conversions map should not be null", map);
        assertFalse("Supported conversions map should not be empty", map.isEmpty());

        // Verify that a known conversion (String -> Integer) is present
        String stringClassName = String.class.getName();
        String integerClassName = Integer.class.getName();

        assertTrue("Map should contain a key for java.lang.String", map.containsKey(stringClassName));

        Set<String> stringTargets = map.get(stringClassName);
        assertNotNull("Target set for java.lang.String should not be null", stringTargets);
        assertTrue("Conversion set for java.lang.String should contain java.lang.Integer",
                stringTargets.contains(integerClassName));

        // Verify that the returned map is unmodifiable
        try {
            map.put("com.example.Foo", Collections.singleton("com.example.Bar"));
            fail("Supported conversions map should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // Expected behaviour
        }

        // Verify that each target set is also unmodifiable
        try {
            stringTargets.add("java.lang.Long");
            fail("Target conversion set should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // Expected behaviour
        }
    }
}
