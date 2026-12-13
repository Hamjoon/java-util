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
import java.math.BigInteger;

/**
 * Tests for {@link Converter#allSupportedConversions()}.
 */
public class Converter_allSupportedConversions_7_STest {

    @Test
    public void testAllSupportedConversions() {
        // Arrange – create a Converter with default options
        Converter converter = new Converter(new ConverterOptions());

        // Act
        Map<Class<?>, Set<Class<?>>> conversions = converter.allSupportedConversions();

        // Assert – basic sanity
        assertNotNull("The conversion map must not be null", conversions);
        assertFalse("The conversion map must contain at least one entry", conversions.isEmpty());

        // Assert – known source types are present
        assertTrue("Conversions for String should be present", conversions.containsKey(String.class));
        assertTrue("Conversions for Integer should be present", conversions.containsKey(Integer.class));

        // Assert – expected target types for String
        Set<Class<?>> stringTargets = conversions.get(String.class);
        assertNotNull("Target set for String must not be null", stringTargets);
        assertThat("String should be convertible to common numeric and boolean types",
                stringTargets,
                Matchers.hasItems(
                        Integer.class,
                        Long.class,
                        Boolean.class,
                        Double.class,
                        Float.class,
                        BigDecimal.class,
                        BigInteger.class,
                        java.util.Date.class,
                        java.sql.Timestamp.class));

        // Assert – expected target types for Integer
        Set<Class<?>> integerTargets = conversions.get(Integer.class);
        assertNotNull("Target set for Integer must not be null", integerTargets);
        assertThat("Integer should be convertible to String and other numeric types",
                integerTargets,
                Matchers.hasItems(
                        String.class,
                        Long.class,
                        Double.class,
                        Float.class,
                        BigDecimal.class,
                        BigInteger.class));

        // Assert – a conversion that should NOT be present
        Set<Class<?>> objectTargets = conversions.get(Object.class);
        if (objectTargets != null) {
            assertFalse("Object should not be directly convertible to Integer",
                    objectTargets.contains(Integer.class));
        }
    }
}
