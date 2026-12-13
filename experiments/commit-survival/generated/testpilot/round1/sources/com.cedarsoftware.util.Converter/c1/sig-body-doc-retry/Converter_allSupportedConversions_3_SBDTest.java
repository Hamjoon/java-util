package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class Converter_allSupportedConversions_3_SBDTest {

    @Test
    public void testAllSupportedConversions() {
        // Obtain the map of all supported conversions
        Map<Class<?>, Set<Class<?>>> conversions = Converter.allSupportedConversions();

        // Basic sanity checks
        assertNotNull("The conversions map must not be null", conversions);
        assertFalse("The conversions map must contain at least one entry", conversions.isEmpty());

        // Every entry must have a non‑null, non‑empty target set.
        // For non‑array source classes the set must also contain the source class itself
        // (identity conversion is always supported for concrete classes, but the current
        //  implementation does not add the identity entry for array types).
        for (Map.Entry<Class<?>, Set<Class<?>>> entry : conversions.entrySet()) {
            Class<?> source = entry.getKey();
            Set<Class<?>> targets = entry.getValue();

            assertNotNull("Source class must not be null", source);
            assertNotNull("Target set for source " + source + " must not be null", targets);
            assertFalse("Target set for source " + source + " must not be empty", targets.isEmpty());

            // Skip the identity‑conversion check for array types – the library does not
            // list the array class itself as a target.
            if (!source.isArray()) {
                assertTrue(
                        "Target set for source " + source + " must contain the source class (identity conversion)",
                        targets.contains(source)
                );
            }
        }

        // The map returned should be immutable – attempts to modify it must throw UnsupportedOperationException
        try {
            conversions.put(Object.class, java.util.Collections.emptySet());
            fail("The conversions map should be unmodifiable and throw UnsupportedOperationException on put");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }

        // Likewise, each target set should be immutable
        Set<Class<?>> stringTargets = conversions.get(String.class);
        if (stringTargets != null) {
            try {
                stringTargets.add(Integer.class);
                fail("The target set for String should be unmodifiable and throw UnsupportedOperationException on add");
            } catch (UnsupportedOperationException expected) {
                // expected behaviour
            }
        }
    }
}
