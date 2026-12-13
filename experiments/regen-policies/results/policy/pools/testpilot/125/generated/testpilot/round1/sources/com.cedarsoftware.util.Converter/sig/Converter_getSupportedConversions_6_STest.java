package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link Converter#getSupportedConversions()}.
 */
public class Converter_getSupportedConversions_6_STest {

    @Test
    public void testGetSupportedConversions() {
        // Obtain the map of supported conversions
        Map<String, Set<String>> conversions = Converter.getSupportedConversions();

        // The map itself must not be null and should contain at least one entry
        assertNotNull("The conversions map must not be null", conversions);
        assertFalse("The conversions map should contain entries", conversions.isEmpty());

        // Verify that a well‑known source type is present (String)
        String stringKey = String.class.getName();
        Set<String> stringTargets = conversions.get(stringKey);
        assertNotNull("Conversions for java.lang.String should be present", stringTargets);
        assertFalse("Target set for java.lang.String should not be empty", stringTargets.isEmpty());

        // Verify that a typical conversion (String → Integer) is reported
        String integerTarget = Integer.class.getName();
        assertTrue(
                "java.lang.String should be convertible to java.lang.Integer",
                stringTargets.contains(integerTarget)
        );

        // Verify that a conversion from Integer to String is also reported
        String integerKey = Integer.class.getName();
        Set<String> integerTargets = conversions.get(integerKey);
        assertNotNull("Conversions for java.lang.Integer should be present", integerTargets);
        assertTrue(
                "java.lang.Integer should be convertible to java.lang.String",
                integerTargets.contains(stringKey)
        );

        // Spot‑check that a primitive wrapper conversion (Long → Double) exists
        String longKey = Long.class.getName();
        Set<String> longTargets = conversions.get(longKey);
        assertNotNull("Conversions for java.lang.Long should be present", longTargets);
        assertTrue(
                "java.lang.Long should be convertible to java.lang.Double",
                longTargets.contains(Double.class.getName())
        );
    }
}
