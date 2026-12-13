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
 *
 * The {@code Converter.getSupportedConversions()} method returns a {@code Map<String, Set<String>>}
 * where the keys and values are the fully‑qualified class names.  This test adapts to that
 * representation while still verifying the same logical contract as the original test.
 */
public class Converter_getSupportedConversions_5_SDUTest {

    @Test
    public void testGetSupportedConversions() {
        // Retrieve the map of supported conversions (class‑to‑class version, using class names)
        Map<String, Set<String>> conversions = Converter.getSupportedConversions();

        // Basic sanity checks
        assertNotNull("The returned map must not be null", conversions);
        assertFalse("The map should contain at least one entry", conversions.isEmpty());

        // Verify that String is a known source type
        String stringKey = String.class.getName();
        assertTrue("Conversions should contain a key for String.class", conversions.containsKey(stringKey));

        // Expected target types for String conversions
        Set<String> stringTargets = conversions.get(stringKey);
        assertNotNull("Target set for String.class must not be null", stringTargets);
        assertThat("String should be convertible to common simple types",
                stringTargets,
                Matchers.hasItems(
                        Integer.class.getName(),
                        Long.class.getName(),
                        Double.class.getName(),
                        Boolean.class.getName(),
                        Date.class.getName(),
                        BigDecimal.class.getName()));

        // Verify a reverse conversion (e.g., Integer -> String) is also present
        String integerKey = Integer.class.getName();
        assertTrue("Conversions should contain a key for Integer.class", conversions.containsKey(integerKey));
        Set<String> integerTargets = conversions.get(integerKey);
        assertNotNull("Target set for Integer.class must not be null", integerTargets);
        assertTrue("Integer should be convertible to String", integerTargets.contains(stringKey));

        // Ensure that the map does not expose mutable internal collections
        try {
            stringTargets.add(Void.class.getName());
            fail("The target set should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {
            // Expected – the set is immutable
        }

        // Spot‑check that a known unsupported conversion is absent
        assertFalse("String should not be directly convertible to Thread.class",
                stringTargets.contains(Thread.class.getName()));
    }
}
