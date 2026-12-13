package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import java.util.Map;
import java.util.Set;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_allSupportedConversions_3_SDTest {

    @Test
    public void testAllSupportedConversions() {
        // Obtain the map of all supported conversions
        Map<Class<?>, Set<Class<?>>> conversions = Converter.allSupportedConversions();

        // Basic sanity checks
        assertNotNull("The conversion map must not be null", conversions);
        assertFalse("The conversion map must contain at least one entry", conversions.isEmpty());

        // Verify that String can be converted to a handful of common target types
        Set<Class<?>> stringTargets = conversions.get(String.class);
        assertNotNull("String.class should be a key in the conversion map", stringTargets);
        assertTrue("String should be convertible to Integer", stringTargets.contains(Integer.class));
        assertTrue("String should be convertible to Long",    stringTargets.contains(Long.class));
        assertTrue("String should be convertible to Boolean", stringTargets.contains(Boolean.class));
        assertTrue("String should be convertible to Double", stringTargets.contains(Double.class));
        assertTrue("String should be convertible to Float",  stringTargets.contains(Float.class));

        // Verify that Integer can be converted to a handful of common target types
        Set<Class<?>> integerTargets = conversions.get(Integer.class);
        assertNotNull("Integer.class should be a key in the conversion map", integerTargets);
        assertTrue("Integer should be convertible to String", integerTargets.contains(String.class));
        assertTrue("Integer should be convertible to Long",   integerTargets.contains(Long.class));
        assertTrue("Integer should be convertible to Double", integerTargets.contains(Double.class));
        assertTrue("Integer should be convertible to Float",  integerTargets.contains(Float.class));
        assertTrue("Integer should be convertible to Short",  integerTargets.contains(Short.class));
        assertTrue("Integer should be convertible to Byte",   integerTargets.contains(Byte.class));

        // Verify that Boolean can be converted to String and vice‑versa
        Set<Class<?>> booleanTargets = conversions.get(Boolean.class);
        assertNotNull("Boolean.class should be a key in the conversion map", booleanTargets);
        assertTrue("Boolean should be convertible to String", booleanTargets.contains(String.class));

        Set<Class<?>> booleanFromString = conversions.get(String.class);
        assertTrue("String should be convertible to Boolean", booleanFromString.contains(Boolean.class));

        // Spot‑check that a less common conversion (e.g., java.util.Date to String) is present
        Set<Class<?>> dateTargets = conversions.get(java.util.Date.class);
        if (dateTargets != null) {
            assertTrue("Date should be convertible to String", dateTargets.contains(String.class));
        }
    }
}
