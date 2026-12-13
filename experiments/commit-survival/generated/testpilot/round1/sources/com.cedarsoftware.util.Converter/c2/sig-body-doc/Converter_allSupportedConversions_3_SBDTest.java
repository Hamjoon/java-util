package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Collections;
import java.util.Map;
import java.util.Set;

/**
 * Tests the {@code Converter.allSupportedConversions()} method.
 */
public class Converter_allSupportedConversions_3_SBDTest {

    @Test
    public void testAllSupportedConversions() {
        // Obtain the map of supported conversions
        Map<Class<?>, Set<Class<?>>> conversions = Converter.allSupportedConversions();

        // Basic sanity checks
        assertThat("The conversions map must not be null", conversions, Matchers.notNullValue());
        assertThat("The map must contain at least one entry", conversions.isEmpty(), Matchers.is(false));

        // Verify that String can be converted to a few common target types
        Set<Class<?>> stringTargets = conversions.get(String.class);
        assertThat("String source should be present", stringTargets, Matchers.notNullValue());
        assertThat("String should be convertible to Integer", stringTargets, Matchers.hasItem(Integer.class));
        assertThat("String should be convertible to Long", stringTargets, Matchers.hasItem(Long.class));
        assertThat("String should be convertible to Boolean", stringTargets, Matchers.hasItem(Boolean.class));

        // Verify that Integer can be converted to String
        Set<Class<?>> integerTargets = conversions.get(Integer.class);
        assertThat("Integer source should be present", integerTargets, Matchers.notNullValue());
        assertThat("Integer should be convertible to String", integerTargets, Matchers.hasItem(String.class));

        // Verify that a non‑supported source returns null (or an empty set, depending on implementation)
        // Here we use a class that is unlikely to be a source type.
        assertThat("Unsupported source class should not be present",
                conversions.get(java.time.LocalDate.class), Matchers.nullValue());

        // Verify that the returned map is unmodifiable
        try {
            conversions.put(Double.class, Collections.emptySet());
            fail("Expected UnsupportedOperationException when modifying the conversions map");
        } catch (UnsupportedOperationException expected) {
            // Expected behaviour
        }

        // Verify that the target set for a known source is also unmodifiable
        try {
            stringTargets.add(Float.class);
            fail("Expected UnsupportedOperationException when modifying a target set");
        } catch (UnsupportedOperationException expected) {
            // Expected behaviour
        }
    }
}
