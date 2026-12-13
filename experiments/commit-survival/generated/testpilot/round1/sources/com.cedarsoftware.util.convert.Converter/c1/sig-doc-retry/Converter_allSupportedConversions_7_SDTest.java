package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Map;
import java.util.Set;

/**
 * Tests the {@link Converter#allSupportedConversions()} method.
 */
public class Converter_allSupportedConversions_7_SDTest {

    @Test
    public void testAllSupportedConversions() {
        // Arrange – create a fresh Converter instance with default options
        ConverterOptions options = new ConverterOptions(); // default configuration
        Converter converter = new Converter(options);

        // Act – retrieve the map of all supported conversions
        Map<Class<?>, Set<Class<?>>> conversions = converter.allSupportedConversions();

        // Assert – basic sanity checks
        assertNotNull("The conversion map must not be null", conversions);
        assertFalse("The conversion map should contain at least one entry", conversions.isEmpty());

        // The library is expected to support conversions from String to a variety of target types.
        assertTrue("Conversions for String should be present", conversions.containsKey(String.class));

        Set<Class<?>> stringTargets = conversions.get(String.class);
        assertNotNull("Target set for String must not be null", stringTargets);
        assertFalse("Target set for String should not be empty", stringTargets.isEmpty());

        // Verify a few well‑known String → target conversions
        assertThat("String should be convertible to Integer", stringTargets, hasItem(Integer.class));
        assertThat("String should be convertible to Long",    stringTargets, hasItem(Long.class));
        assertThat("String should be convertible to Boolean",stringTargets, hasItem(Boolean.class));
        assertThat("String should be convertible to Double", stringTargets, hasItem(Double.class));
        assertThat("String should be convertible to java.util.Date", stringTargets, hasItem(java.util.Date.class));

        // Verify that a primitive wrapper can be converted to String
        assertTrue("Conversions for Integer should be present", conversions.containsKey(Integer.class));
        Set<Class<?>> integerTargets = conversions.get(Integer.class);
        assertNotNull("Target set for Integer must not be null", integerTargets);
        assertThat("Integer should be convertible to String", integerTargets, hasItem(String.class));

        // Verify that a class with no known conversions is not present (e.g., Void)
        assertFalse("Void should not have any conversion entries", conversions.containsKey(Void.class));
    }
}
