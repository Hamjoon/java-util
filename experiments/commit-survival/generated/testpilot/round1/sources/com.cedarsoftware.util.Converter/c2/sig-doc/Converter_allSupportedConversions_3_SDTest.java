package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import com.cedarsoftware.util.convert.CommonValues;
import com.cedarsoftware.util.convert.Convert;
import com.cedarsoftware.util.convert.DefaultConverterOptions;
import org.junit.Test;

import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class Converter_allSupportedConversions_3_SDTest {

    @Test
    public void testAllSupportedConversions() {
        // Obtain the map of all supported conversions
        Map<Class<?>, Set<Class<?>>> conversions = Converter.allSupportedConversions();

        // Basic sanity checks
        assertNotNull("The conversion map must not be null", conversions);
        assertFalse("The conversion map must contain at least one entry", conversions.isEmpty());

        // Verify that a few well‑known source types are present
        assertTrue("String.class should be a source type", conversions.containsKey(String.class));
        assertTrue("Number.class (or a subclass) should be a source type", conversions.keySet().stream()
                .anyMatch(cls -> Number.class.isAssignableFrom(cls)));

        // Verify that common target types are listed for String
        Set<Class<?>> stringTargets = conversions.get(String.class);
        assertNotNull("Target set for String must not be null", stringTargets);
        assertTrue("String should be convertible to Integer", stringTargets.contains(Integer.class));
        assertTrue("String should be convertible to Boolean", stringTargets.contains(Boolean.class));
        assertTrue("String should be convertible to Double", stringTargets.contains(Double.class));

        // Verify that the map and its inner sets are immutable
        try {
            conversions.put(Object.class, Set.of(Object.class));
            fail("The conversion map should be immutable and reject put operations");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Attempt to modify one of the inner sets
        Class<?> someKey = conversions.keySet().iterator().next();
        Set<Class<?>> innerSet = conversions.get(someKey);
        try {
            innerSet.add(Object.class);
            fail("The inner target set should be immutable and reject add operations");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Spot‑check that the conversion actually works for a few entries
        // (this also indirectly validates that the map reflects real conversion capabilities)
        Object intFromString = Convert.convert("123", Integer.class, new DefaultConverterOptions());
        assertEquals("Conversion from String to Integer must succeed", 123, intFromString);

        Object boolFromString = Convert.convert("true", Boolean.class, new DefaultConverterOptions());
        assertEquals("Conversion from String to Boolean must succeed", true, boolFromString);
    }
}
