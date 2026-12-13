package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Map;
import java.util.Set;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Tests the {@link Converter#allSupportedConversions()} method.
 */
public class Converter_allSupportedConversions_7_SBDTest {

    @Test
    public void testAllSupportedConversions() {
        // Arrange
        Converter converter = new Converter();

        // Act
        Map<Class<?>, Set<Class<?>>> conversions = converter.allSupportedConversions();

        // Assert – map is non‑null and contains entries
        assertNotNull("The conversion map must not be null", conversions);
        assertFalse("The conversion map must contain at least one entry", conversions.isEmpty());

        // Assert – a known source class (String) is present and has at least one target conversion
        Set<Class<?>> stringTargets = conversions.get(String.class);
        assertNotNull("String.class should be a key in the conversion map", stringTargets);
        assertFalse("String.class should map to at least one target type", stringTargets.isEmpty());

        // Assert – common conversion from String to Integer is registered
        assertThat("String should be convertible to Integer", stringTargets,
                Matchers.hasItem(Integer.class));

        // Assert – the map is ordered case‑insensitively by the class name (TreeMap comparator)
        List<String> classNames = conversions.keySet()
                .stream()
                .map(Class::getName)
                .collect(Collectors.toList());

        for (int i = 1; i < classNames.size(); i++) {
            String previous = classNames.get(i - 1);
            String current  = classNames.get(i);
            assertTrue(
                    "Map keys must be sorted case‑insensitively: \"" + previous + "\" should precede \"" + current + "\"",
                    previous.compareToIgnoreCase(current) <= 0
            );
        }
    }
}
