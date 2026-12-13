package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Tests the {@link Converter#allSupportedConversions()} method.
 */
public class Converter_allSupportedConversions_7_SBTest {

    @Test
    public void testAllSupportedConversions() {
        // Arrange – the Converter now requires a ConverterOptions instance
        Converter converter = new Converter(new ConverterOptions());

        // Act
        Map<Class<?>, Set<Class<?>>> all = converter.allSupportedConversions();

        // Assert – basic contract
        assertNotNull("The returned map must not be null", all);
        assertFalse("The map should contain at least one entry", all.isEmpty());

        // Assert – known conversion entries (the Cedar Converter ships with a set of default conversions)
        // 1. Conversions from String to common primitive wrapper types
        Set<Class<?>> fromString = all.get(String.class);
        assertNotNull("There should be a conversion entry for String.class", fromString);
        assertTrue("String should be convertible to Integer",   fromString.contains(Integer.class));
        assertTrue("String should be convertible to Long",      fromString.contains(Long.class));
        assertTrue("String should be convertible to Boolean", fromString.contains(Boolean.class));
        assertTrue("String should be convertible to Double",  fromString.contains(Double.class));

        // 2. Conversions from Integer to String and other numeric types
        Set<Class<?>> fromInteger = all.get(Integer.class);
        assertNotNull("There should be a conversion entry for Integer.class", fromInteger);
        assertTrue("Integer should be convertible to String", fromInteger.contains(String.class));
        assertTrue("Integer should be convertible to Long",   fromInteger.contains(Long.class));
        assertTrue("Integer should be convertible to Double", fromInteger.contains(Double.class));

        // Assert – map ordering (TreeMap with case‑insensitive class name comparator)
        List<Class<?>> keyList = new ArrayList<>(all.keySet());
        List<String> actualOrder = keyList.stream()
                                          .map(Class::getName)
                                          .collect(Collectors.toList());

        List<String> expectedOrder = new ArrayList<>(actualOrder);
        expectedOrder.sort(String.CASE_INSENSITIVE_ORDER);

        assertEquals("The map keys must be sorted case‑insensitively by class name",
                     expectedOrder, actualOrder);
    }
}
