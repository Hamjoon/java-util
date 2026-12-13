package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Collections;
import java.util.Map;
import java.util.Set;

/**
 * Tests the {@link Converter#allSupportedConversions()} method.
 */
public class Converter_allSupportedConversions_7_SDTest {

    @Test
    public void testAllSupportedConversions() {
        // Arrange – create a Converter with default options
        ConverterOptions options = new ConverterOptions();   // default options
        Converter converter = new Converter(options);

        // Act
        Map<Class<?>, Set<Class<?>>> conversions = converter.allSupportedConversions();

        // Assert – map is not null and contains expected keys
        assertNotNull("The conversions map must not be null", conversions);
        assertThat("The map should contain a key for String.class", conversions.keySet(),
                Matchers.hasItem(String.class));

        // Assert – known conversion from String to Integer exists
        Set<Class<?>> stringTargets = conversions.get(String.class);
        assertNotNull("Target set for String.class must not be null", stringTargets);
        assertThat("String should be convertible to Integer", stringTargets,
                Matchers.hasItem(Integer.class));
        assertThat("String should be convertible to Long", stringTargets,
                Matchers.hasItem(Long.class));
        assertThat("String should be convertible to Boolean", stringTargets,
                Matchers.hasItem(Boolean.class));

        // Assert – a class that is not convertible (e.g., Thread) is not present
        assertFalse("Thread.class should not be a source key", conversions.containsKey(Thread.class));

        // Assert – the returned map is unmodifiable
        try {
            conversions.put(Double.class, Collections.emptySet());
            fail("Expected UnsupportedOperationException when modifying the conversions map");
        } catch (UnsupportedOperationException expected) {
            // expected behavior
        }

        // Assert – the target sets themselves are also unmodifiable
        try {
            stringTargets.add(Float.class);
            fail("Expected UnsupportedOperationException when modifying a target set");
        } catch (UnsupportedOperationException expected) {
            // expected behavior
        }
    }
}
