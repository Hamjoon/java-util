package com.cedarsoftware.util.convert;

import org.junit.Test;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.*;

public class Converter_getSupportedConversions_9_SBUTest {

    @Test
    public void testGetSupportedConversions() {
        // Obtain the map of supported conversions (Class based)
        Map<Class<?>, Set<Class<?>>> conversionMap = Converter.getSupportedConversions();

        // Basic sanity checks
        assertNotNull("The conversion map must not be null", conversionMap);
        assertFalse("The conversion map must contain at least one entry", conversionMap.isEmpty());

        // Verify that a well‑known conversion (String → Integer) is present
        Class<?> source = String.class;
        Class<?> target = Integer.class;

        assertTrue("The map should contain an entry for String source type",
                conversionMap.containsKey(source));

        Set<Class<?>> targets = conversionMap.get(source);
        assertNotNull("The target set for String must not be null", targets);
        assertTrue("String → Integer conversion should be supported", targets.contains(target));

        // Verify that a conversion that is *not* supported is indeed absent
        Class<?> bogusTarget = AtomicInteger.class;
        assertFalse("String → AtomicInteger should not be listed as a supported conversion",
                targets.contains(bogusTarget));

        // Spot‑check that the map contains at least one other source type (e.g., Integer)
        assertTrue("The map should contain an entry for Integer source type",
                conversionMap.containsKey(Integer.class));
    }
}
