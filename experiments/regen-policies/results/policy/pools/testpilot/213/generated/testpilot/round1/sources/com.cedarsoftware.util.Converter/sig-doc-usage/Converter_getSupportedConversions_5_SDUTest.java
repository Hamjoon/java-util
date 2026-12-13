package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Map;
import java.util.Set;
import java.util.Date;
import java.math.BigDecimal;

/**
 * Tests for {@link Converter#getSupportedConversions()}.
 */
public class Converter_getSupportedConversions_5_SDUTest {

    @Test
    public void testGetSupportedConversions() {
        // Retrieve the map of supported conversions (class‑to‑class version)
        Map<Class<?>, Set<Class<?>>> conversions = Converter.getSupportedConversions();

        // Basic sanity checks
        assertNotNull("The returned map must not be null", conversions);
        assertFalse("The map should contain at least one entry", conversions.isEmpty());

        // Verify that String is a known source type
        assertTrue("Conversions should contain a key for String.class", conversions.containsKey(String.class));

        // Expected target types for String conversions
        Set<Class<?>> stringTargets = conversions.get(String.class);
        assertNotNull("Target set for String.class must not be null", stringTargets);
        assertThat("String should be convertible to common simple types",
                stringTargets,
                Matchers.hasItems(
                        Integer.class,
                        Long.class,
                        Double.class,
                        Boolean.class,
                        Date.class,
                        BigDecimal.class));

        // Verify a reverse conversion (e.g., Integer -> String) is also present
        assertTrue("Conversions should contain a key for Integer.class", conversions.containsKey(Integer.class));
        Set<Class<?>> integerTargets = conversions.get(Integer.class);
        assertNotNull("Target set for Integer.class must not be null", integerTargets);
        assertTrue("Integer should be convertible to String", integerTargets.contains(String.class));

        // Ensure that the map does not expose mutable internal collections
        try {
            stringTargets.add(Void.class);
            fail("The target set should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {
            // Expected – the set is immutable
        }

        // Spot‑check that a known unsupported conversion is absent
        assertFalse("String should not be directly convertible to Thread.class",
                stringTargets.contains(Thread.class));
    }
}
