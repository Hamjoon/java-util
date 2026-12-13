package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import java.util.Map;
import java.util.Set;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Converter#allSupportedConversions()}.
 */
public class Converter_allSupportedConversions_8_STest {

    @Test
    public void testAllSupportedConversions() {
        // Arrange – create a Converter with default options
        ConverterOptions options = new ConverterOptions();   // uses the no‑arg constructor
        Converter converter = new Converter(options);

        // Act
        Map<Class<?>, Set<Class<?>>> conversions = converter.allSupportedConversions();

        // Assert – basic contract
        assertNotNull("The conversion map must not be null", conversions);
        assertFalse("The conversion map should contain at least one entry", conversions.isEmpty());

        // Assert – known conversion: String → Integer
        assertTrue("Conversions should contain a key for String.class", conversions.containsKey(String.class));
        Set<Class<?>> stringTargets = conversions.get(String.class);
        assertNotNull("Target set for String.class must not be null", stringTargets);
        assertThat("String should be convertible to Integer", stringTargets, Matchers.hasItem(Integer.class));

        // Assert – known conversion: Integer → String
        assertTrue("Conversions should contain a key for Integer.class", conversions.containsKey(Integer.class));
        Set<Class<?>> integerTargets = conversions.get(Integer.class);
        assertNotNull("Target set for Integer.class must not be null", integerTargets);
        assertThat("Integer should be convertible to String", integerTargets, Matchers.hasItem(String.class));

        // Assert – the sets are indeed Set instances and contain no null elements
        for (Map.Entry<Class<?>, Set<Class<?>>> entry : conversions.entrySet()) {
            assertNotNull("Source class key must not be null", entry.getKey());
            Set<Class<?>> targets = entry.getValue();
            assertNotNull("Target set must not be null for source " + entry.getKey(), targets);
            assertFalse("Target set must not be empty for source " + entry.getKey(), targets.isEmpty());
            assertFalse("Target set must not contain null for source " + entry.getKey(), targets.contains(null));
        }
    }
}
