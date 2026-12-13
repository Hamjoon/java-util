package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;
import java.util.Set;

/**
 * Tests the {@link Converter#getSupportedConversions()} method.
 */
public class Converter_getSupportedConversions_8_SDTest {

    @Test
    public void testGetSupportedConversions() {
        // Arrange – create a Converter with default options (required constructor argument)
        ConverterOptions options = new ConverterOptions();          // default configuration
        Converter converter = new Converter(options);

        // Act
        Map<String, Set<String>> conversions = converter.getSupportedConversions();

        // Assert – the map itself must be non‑null and contain entries
        assertNotNull("Supported conversions map should not be null", conversions);
        assertFalse("Supported conversions map should not be empty", conversions.isEmpty());

        // Assert – there must be a set of target types for java.lang.String
        Set<String> stringTargets = conversions.get(String.class.getName());
        assertNotNull("Conversion targets for java.lang.String should be present", stringTargets);
        assertFalse("Conversion targets for java.lang.String should not be empty", stringTargets.isEmpty());

        // Assert – a typical conversion (String → Integer) must be listed
        assertTrue(
                "String should be convertible to Integer",
                stringTargets.contains(Integer.class.getName())
        );

        // Additional sanity check: Integer → String should also be present
        Set<String> integerTargets = conversions.get(Integer.class.getName());
        assertNotNull("Conversion targets for java.lang.Integer should be present", integerTargets);
        assertTrue(
                "Integer should be convertible to String",
                integerTargets.contains(String.class.getName())
        );
    }
}
