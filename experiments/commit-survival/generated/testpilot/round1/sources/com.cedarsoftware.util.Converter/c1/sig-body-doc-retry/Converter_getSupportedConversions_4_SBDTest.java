package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import java.math.BigDecimal;
import java.util.Date;
import java.util.Map;
import java.util.Set;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Converter#getSupportedConversions()}.
 *
 * The original test expected the map to be keyed by fully‑qualified class name strings.
 * In the current implementation {@code Converter#getSupportedConversions()} returns a
 * {@code Map<Class<?>, Set<Class<?>>>}.  The test has been updated to work with the
 * actual return type while preserving the original intent.
 */
public class Converter_getSupportedConversions_4_SBDTest {

    @Test
    public void testGetSupportedConversions() {
        // Obtain the map of supported conversions
        Map<Class<?>, Set<Class<?>>> conversions = Converter.getSupportedConversions();

        // Basic sanity checks
        assertNotNull("The conversions map should not be null", conversions);
        assertFalse("The conversions map should not be empty", conversions.isEmpty());

        // Verify that a well‑known source type is present
        assertTrue("Conversions should contain entry for java.lang.String",
                conversions.containsKey(String.class));

        // Verify that the target set for java.lang.String contains several expected types
        Set<Class<?>> stringTargets = conversions.get(String.class);
        assertNotNull("Target set for java.lang.String should not be null", stringTargets);
        assertThat("java.lang.String should be convertible to java.lang.Integer",
                stringTargets, Matchers.hasItem(Integer.class));
        assertThat("java.lang.String should be convertible to java.lang.Boolean",
                stringTargets, Matchers.hasItem(Boolean.class));
        assertThat("java.lang.String should be convertible to java.math.BigDecimal",
                stringTargets, Matchers.hasItem(BigDecimal.class));
        assertThat("java.lang.String should be convertible to java.util.Date",
                stringTargets, Matchers.hasItem(Date.class));

        // Verify that a primitive wrapper source type is present and has at least one target
        assertTrue("Conversions should contain entry for java.lang.Integer",
                conversions.containsKey(Integer.class));

        Set<Class<?>> integerTargets = conversions.get(Integer.class);
        assertNotNull("Target set for java.lang.Integer should not be null", integerTargets);
        // Integer should be convertible to String and Long at a minimum
        assertThat("java.lang.Integer should be convertible to java.lang.String",
                integerTargets, Matchers.hasItem(String.class));
        assertThat("java.lang.Integer should be convertible to java.lang.Long",
                integerTargets, Matchers.hasItem(Long.class));

        // Verify that an unlikely conversion is NOT present (negative test)
        // For example, java.lang.Boolean should not be directly convertible to java.util.Date
        Set<Class<?>> booleanTargets = conversions.get(Boolean.class);
        if (booleanTargets != null) {
            assertThat("java.lang.Boolean should not be convertible to java.util.Date",
                    booleanTargets, Matchers.not(Matchers.hasItem(Date.class)));
        }
    }
}
