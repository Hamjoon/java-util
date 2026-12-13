package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import static org.junit.Assert.*;

public class Converter_allSupportedConversions_8_SBTest {

    @Test
    public void testAllSupportedConversions() throws Exception {
        // Arrange – create a Converter instance with default options and invoke the method under test
        Converter converter = new Converter(new ConverterOptions());
        Map<Class<?>, Set<Class<?>>> actual = converter.allSupportedConversions();

        // Act – build the expected map by reflecting the internal conversion databases
        // The Converter class keeps two static maps: CONVERSION_DB and USER_DB
        Field convDbField = Converter.class.getDeclaredField("CONVERSION_DB");
        convDbField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<Class<?>>> convDb = (Map<Class<?>, Set<Class<?>>>) convDbField.get(null);

        Field userDbField = Converter.class.getDeclaredField("USER_DB");
        userDbField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<Class<?>>> userDb = (Map<Class<?>, Set<Class<?>>>) userDbField.get(null);

        // Build the expected map exactly as Converter#allSupportedConversions does
        Map<Class<?>, Set<Class<?>>> expected = new TreeMap<>(Comparator.comparing(Class::getName));

        // Helper to merge a source map into the expected map
        java.util.function.Consumer<Map<Class<?>, Set<Class<?>>>> merge = sourceMap -> {
            if (sourceMap == null) return;
            for (Map.Entry<Class<?>, Set<Class<?>>> entry : sourceMap.entrySet()) {
                Class<?> from = entry.getKey();
                Set<Class<?>> tos = entry.getValue();
                if (tos == null) continue;
                Set<Class<?>> targetSet = expected.computeIfAbsent(from, k -> new HashSet<>());
                targetSet.addAll(tos);
            }
        };

        merge.accept(convDb);
        merge.accept(userDb);

        // Assert – the method should return a map equal to the one we built manually
        assertNotNull("Resulting map must not be null", actual);
        assertEquals("The size of the conversion map is incorrect", expected.size(), actual.size());
        assertEquals("The content of the conversion map does not match the expected data", expected, actual);
    }
}
