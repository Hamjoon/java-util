package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link Converter#getSupportedConversions()}.
 *
 * The original test expected a {@code Map<String, Set<String>>}, but the actual
 * {@code Converter#getSupportedConversions()} method returns a {@code Map<Class<?>, Set<Class<?>>>}.
 * This version adapts the assertions to the real return type while preserving the
 * original intent of the test.
 */
public class Converter_getSupportedConversions_4_SDTest {

    @Test
    public void testGetSupportedConversions() {
        // Obtain the map of supported conversions
        Map<Class<?>, Set<Class<?>>> conversions = Converter.getSupportedConversions();

        // Basic sanity checks
        assertNotNull("The conversion map should not be null", conversions);
        assertFalse("The conversion map should not be empty", conversions.isEmpty());

        // Verify that conversions for java.lang.String are present and contain expected targets
        Set<Class<?>> stringTargets = conversions.get(String.class);
        assertNotNull("String conversion targets should be present", stringTargets);
        assertThat("String should be convertible to common types",
                stringTargets,
                Matchers.hasItems(
                        Integer.class,
                        Boolean.class,
                        BigDecimal.class
                ));

        // Verify that conversions for java.lang.Integer include conversion back to String
        Set<Class<?>> integerTargets = conversions.get(Integer.class);
        assertNotNull("Integer conversion targets should be present", integerTargets);
        assertThat("Integer should be convertible to String",
                integerTargets,
                Matchers.hasItem(String.class));

        // The returned map should be immutable
        try {
            conversions.put(Object.class, Collections.emptySet());
            fail("Expected UnsupportedOperationException when modifying the conversion map");
        } catch (UnsupportedOperationException expected) {
            // expected behavior
        }

        // The target sets themselves should also be immutable
        try {
            stringTargets.add(Float.class);
            fail("Expected UnsupportedOperationException when modifying a target set");
        } catch (UnsupportedOperationException expected) {
            // expected behavior
        }
    }
}
