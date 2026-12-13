package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class Converter_getSupportedConversions_9_SDUTest {

    @Test
    @SuppressWarnings("unchecked")
    public void testGetSupportedConversions() {
        // Retrieve the map of supported conversions.  The actual type used by the library
        // has changed over time – older versions used Map<String, Set<String>> while
        // newer versions use Map<Class<?>, Set<Class<?>>>.  The test therefore works with
        // either representation.
        Map<?, ?> conversions = Converter.getSupportedConversions();

        // Basic sanity checks
        assertNotNull("The returned map must not be null", conversions);
        assertFalse("The map of supported conversions should not be empty", conversions.isEmpty());

        // Determine whether the map is keyed by Class objects or by class‑name strings.
        boolean keyedByClass = !conversions.isEmpty() && conversions.keySet().iterator().next() instanceof Class;

        // The library always registers a conversion from String to Integer (among many others)
        Object sourceKey = keyedByClass ? String.class : String.class.getName();
        Object targetKey = keyedByClass ? Integer.class : Integer.class.getName();

        // Verify that the source key exists
        assertTrue("The map should contain a key for java.lang.String",
                conversions.containsKey(sourceKey));

        // Retrieve the set of supported target types for java.lang.String
        Set<?> targets = (Set<?>) conversions.get(sourceKey);
        assertNotNull("The target set for java.lang.String must not be null", targets);
        assertFalse("The target set for java.lang.String should contain at least one entry",
                targets.isEmpty());

        // Verify that Integer is among the supported target types
        assertTrue("java.lang.Integer should be a supported target for java.lang.String",
                targets.contains(targetKey));
    }
}
