package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class Converter_allSupportedConversions_7_STest {

    @Test
    public void testAllSupportedConversions() {
        // Arrange – create a fresh Converter instance with default options
        Converter converter = new Converter(new ConverterOptions());

        // Act – retrieve the map of all supported source‑to‑target conversions
        Map<Class<?>, Set<Class<?>>> allConversions = converter.allSupportedConversions();

        // Assert – the map itself must be non‑null and contain entries
        assertNotNull("The conversion map must not be null", allConversions);
        assertFalse("The conversion map must contain at least one entry", allConversions.isEmpty());

        // 1. Verify that String can be converted to a handful of common target types
        Set<Class<?>> stringTargets = allConversions.get(String.class);
        assertNotNull("String should be a source type in the conversion map", stringTargets);
        assertThat("String should be convertible to Integer", stringTargets, hasItem(Integer.class));
        assertThat("String should be convertible to Long",    stringTargets, hasItem(Long.class));
        assertThat("String should be convertible to Boolean",stringTargets, hasItem(Boolean.class));
        assertThat("String should be convertible to Double", stringTargets, hasItem(Double.class));

        // 2. Verify the reverse direction – Integer can be converted to String
        Set<Class<?>> integerTargets = allConversions.get(Integer.class);
        assertNotNull("Integer should be a source type in the conversion map", integerTargets);
        assertThat("Integer should be convertible to String", integerTargets, hasItem(String.class));

        // 3. Verify that Boolean can be converted to String as well
        Set<Class<?>> booleanTargets = allConversions.get(Boolean.class);
        assertNotNull("Boolean should be a source type in the conversion map", booleanTargets);
        assertThat("Boolean should be convertible to String", booleanTargets, hasItem(String.class));

        // 4. Spot‑check that a type with no registered converters (e.g., Thread) is absent
        assertNull("Thread should not appear as a source type", allConversions.get(Thread.class));
    }
}
