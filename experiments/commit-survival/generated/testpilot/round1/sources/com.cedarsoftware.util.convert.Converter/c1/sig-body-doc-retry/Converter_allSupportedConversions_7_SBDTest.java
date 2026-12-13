package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Map;
import java.util.Set;
import java.math.BigDecimal;
import java.util.Date;

/**
 * Tests the {@link Converter#allSupportedConversions()} method.
 */
public class Converter_allSupportedConversions_7_SBDTest {

    @Test
    public void testAllSupportedConversions() {
        // Arrange – create a Converter with default options (no custom configuration needed)
        Converter converter = new Converter(new ConverterOptions());

        // Act
        Map<Class<?>, Set<Class<?>>> all = converter.allSupportedConversions();

        // Assert – basic contract
        assertNotNull("The returned map must not be null", all);
        assertFalse("The returned map must contain at least one entry", all.isEmpty());

        // Assert – known source classes are present
        assertTrue("String.class should be a source type", all.containsKey(String.class));
        assertTrue("Integer.class should be a source type", all.containsKey(Integer.class));

        // Assert – a few expected target conversions for String
        Set<Class<?>> fromString = all.get(String.class);
        assertNotNull("Target set for String must not be null", fromString);
        assertThat("String should be convertible to Integer, Boolean, BigDecimal and Date",
                fromString,
                Matchers.hasItems(Integer.class, Boolean.class, BigDecimal.class, Date.class));

        // Assert – a few expected target conversions for Integer
        Set<Class<?>> fromInteger = all.get(Integer.class);
        assertNotNull("Target set for Integer must not be null", fromInteger);
        assertThat("Integer should be convertible to String, Long, Double and BigDecimal",
                fromInteger,
                Matchers.hasItems(String.class, Long.class, Double.class, BigDecimal.class));
    }
}
