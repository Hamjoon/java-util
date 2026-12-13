package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link Converter#getSupportedConversions()}.
 *
 * The original test expected the map to be keyed by class name strings, but the
 * actual {@code Converter.getSupportedConversions()} method returns a map
 * keyed by {@code Class<?>} objects.  This version uses the correct key type
 * and verifies a few representative conversions.
 */
public class Converter_getSupportedConversions_6_STest {

    @Test
    public void testGetSupportedConversions() {
        // Obtain the map of supported conversions
        Map<Class<?>, Set<Class<?>>> conversions = Converter.getSupportedConversions();

        // The map itself must not be null and should contain at least one entry
        assertNotNull("The conversions map must not be null", conversions);
        assertFalse("The conversions map should contain entries", conversions.isEmpty());

        // Verify that a well‑known source type is present (String)
        Set<Class<?>> stringTargets = conversions.get(String.class);
        assertNotNull("Conversions for java.lang.String should be present", stringTargets);
        assertFalse("Target set for java.lang.String should not be empty", stringTargets.isEmpty());

        // Verify that a typical conversion (String → Integer) is reported
        assertTrue(
                "java.lang.String should be convertible to java.lang.Integer",
                stringTargets.contains(Integer.class)
        );

        // Verify that a conversion from Integer to String is also reported
        Set<Class<?>> integerTargets = conversions.get(Integer.class);
        assertNotNull("Conversions for java.lang.Integer should be present", integerTargets);
        assertTrue(
                "java.lang.Integer should be convertible to java.lang.String",
                integerTargets.contains(String.class)
        );

        // Spot‑check that a primitive wrapper conversion (Long → Double) exists
        Set<Class<?>> longTargets = conversions.get(Long.class);
        assertNotNull("Conversions for java.lang.Long should be present", longTargets);
        assertTrue(
                "java.lang.Long should be convertible to java.lang.Double",
                longTargets.contains(Double.class)
        );
    }
}
