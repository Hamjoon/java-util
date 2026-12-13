package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import com.cedarsoftware.util.convert.Convert;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Map;
import java.util.Set;

/**
 * Tests the {@code Converter.allSupportedConversions()} method.
 */
public class Converter_allSupportedConversions_4_SBDTest {

    @Test
    public void testAllSupportedConversions() {
        // Obtain the map of all supported conversions.
        Map<Class<?>, Set<Class<?>>> conversions = Converter.allSupportedConversions();

        // Basic sanity checks.
        assertNotNull("The conversion map must not be null", conversions);
        assertFalse("The conversion map must contain at least one entry", conversions.isEmpty());

        // Verify that every declared conversion is actually supported by the Converter API.
        for (Map.Entry<Class<?>, Set<Class<?>>> entry : conversions.entrySet()) {
            Class<?> source = entry.getKey();
            Set<Class<?>> targets = entry.getValue();

            assertNotNull("Source class must not be null", source);
            assertNotNull("Target set for source " + source + " must not be null", targets);
            assertFalse("Target set for source " + source + " must not be empty", targets.isEmpty());

            for (Class<?> target : targets) {
                assertNotNull("Target class in set for source " + source + " must not be null", target);
                // The Converter utility should report that this conversion is possible.
                assertTrue(
                        "Converter.should be able to convert from " + source.getName() + " to " + target.getName(),
                        Converter.canConvert(source, target)
                );
            }
        }

        // Spot‑check a few well‑known conversions that the library is expected to support.
        // These checks are defensive – if the library ever drops a core conversion the test will fail.
        Set<Class<?>> stringTargets = conversions.get(String.class);
        assertNotNull("String source should be present in the conversion map", stringTargets);
        assertThat("String should be convertible to Integer", stringTargets, Matchers.hasItem(Integer.class));
        assertThat("String should be convertible to Boolean", stringTargets, Matchers.hasItem(Boolean.class));

        Set<Class<?>> integerTargets = conversions.get(Integer.class);
        assertNotNull("Integer source should be present in the conversion map", integerTargets);
        assertThat("Integer should be convertible to String", integerTargets, Matchers.hasItem(String.class));
        assertThat("Integer should be convertible to Long", integerTargets, Matchers.hasItem(Long.class));
    }
}
