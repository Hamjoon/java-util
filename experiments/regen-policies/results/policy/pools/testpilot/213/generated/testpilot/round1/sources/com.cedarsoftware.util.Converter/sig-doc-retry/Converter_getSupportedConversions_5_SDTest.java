package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class Converter_getSupportedConversions_5_SDTest {

    @Test
    public void testGetSupportedConversions() {
        // Obtain the map of supported conversions
        Map<Class<?>, Set<Class<?>>> conversions = Converter.getSupportedConversions();

        // Basic sanity checks
        assertNotNull("The conversions map must not be null", conversions);
        assertFalse("The conversions map must contain entries", conversions.isEmpty());

        // ---- Verify a few well‑known source → target relationships ----

        // String can be converted to several primitive wrapper types and BigDecimal
        Set<Class<?>> stringTargets = conversions.get(String.class);
        assertNotNull("String source should be present in the map", stringTargets);
        assertTrue("String → Integer conversion must be supported",
                stringTargets.contains(Integer.class));
        assertTrue("String → Boolean conversion must be supported",
                stringTargets.contains(Boolean.class));
        assertTrue("String → Double conversion must be supported",
                stringTargets.contains(Double.class));
        assertTrue("String → BigDecimal conversion must be supported",
                stringTargets.contains(java.math.BigDecimal.class));

        // Number can be converted to String
        Set<Class<?>> numberTargets = conversions.get(Number.class);
        assertNotNull("Number source should be present in the map", numberTargets);
        assertTrue("Number → String conversion must be supported",
                numberTargets.contains(String.class));

        // ---- Verify immutability of the returned collections ----

        // The map itself should be unmodifiable
        try {
            conversions.put(String.class, Collections.emptySet());
            fail("The conversions map should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected – map is immutable
        }

        // The target set for a source should also be unmodifiable
        try {
            stringTargets.add(Object.class);
            fail("The target set should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected – set is immutable
        }
    }
}
