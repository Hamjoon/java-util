package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_allSupportedConversions_5_STest {

    @Test
    public void testAllSupportedConversions() {
        // Obtain the map of all supported conversions
        Map<Class<?>, Set<Class<?>>> conversions = Converter.allSupportedConversions();

        // The map itself must never be null
        assertNotNull("The conversion map must not be null", conversions);

        // --------------------------------------------------------------------
        // Verify that a few well‑known source types are present and contain
        // expected target types. The exact set of conversions is defined by
        // the library; these checks are based on the default converter options.
        // --------------------------------------------------------------------
        // 1. Conversions from String
        assertTrue("String should be a source type", conversions.containsKey(String.class));
        Set<Class<?>> fromString = conversions.get(String.class);
        assertNotNull("Target set for String must not be null", fromString);
        assertTrue("String → Integer conversion should be supported", fromString.contains(Integer.class));
        assertTrue("String → Long conversion should be supported", fromString.contains(Long.class));
        assertTrue("String → Boolean conversion should be supported", fromString.contains(Boolean.class));
        assertTrue("String → Double conversion should be supported", fromString.contains(Double.class));

        // 2. Conversions from Integer
        assertTrue("Integer should be a source type", conversions.containsKey(Integer.class));
        Set<Class<?>> fromInteger = conversions.get(Integer.class);
        assertNotNull("Target set for Integer must not be null", fromInteger);
        assertTrue("Integer → String conversion should be supported", fromInteger.contains(String.class));
        assertTrue("Integer → Long conversion should be supported", fromInteger.contains(Long.class));
        assertTrue("Integer → Double conversion should be supported", fromInteger.contains(Double.class));

        // 3. Conversions from Boolean
        assertTrue("Boolean should be a source type", conversions.containsKey(Boolean.class));
        Set<Class<?>> fromBoolean = conversions.get(Boolean.class);
        assertNotNull("Target set for Boolean must not be null", fromBoolean);
        assertTrue("Boolean → String conversion should be supported", fromBoolean.contains(String.class));

        // --------------------------------------------------------------------
        // Verify that the returned map is immutable – attempts to modify it
        // should result in an UnsupportedOperationException.
        // --------------------------------------------------------------------
        try {
            conversions.put(Double.class, Collections.emptySet());
            fail("The conversion map should be immutable and reject put operations");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }

        // Also verify that the target sets themselves are immutable
        try {
            fromString.add(Float.class);
            fail("The target set for a source type should be immutable");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }
    }
}
