package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Comparator;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import static org.junit.Assert.*;

public class Converter_allSupportedConversions_8_SBDTest {

    @Test
    public void testAllSupportedConversions() throws Exception {
        // The Converter class now requires a ConverterOptions instance.
        ConverterOptions options = new ConverterOptions();
        Converter converter = new Converter(options);

        // Invoke the method we are testing
        Map<Class<?>, Set<Class<?>>> actual = converter.allSupportedConversions();

        // -----------------------------------------------------------------
        // Build the expected map by reflecting into the private static fields
        // that the implementation uses (CONVERSION_DB and USER_DB).
        // -----------------------------------------------------------------
        // The fields are expected to be of type Map<Class<?>, Set<Class<?>>>.
        // They may be private, so we make them accessible.
        Field conversionDbField = Converter.class.getDeclaredField("CONVERSION_DB");
        conversionDbField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<Class<?>>> conversionDb =
                (Map<Class<?>, Set<Class<?>>> ) conversionDbField.get(null);

        Field userDbField = Converter.class.getDeclaredField("USER_DB");
        userDbField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<Class<?>>> userDb =
                (Map<Class<?>, Set<Class<?>>> ) userDbField.get(null);

        // Build the expected map exactly as the implementation does:
        // a TreeMap ordered by the class name.
        Map<Class<?>, Set<Class<?>>> expected = new TreeMap<>(Comparator.comparing(Class::getName));

        // Helper to merge a source map into the expected map
        java.util.function.BiConsumer<Map<Class<?>, Set<Class<?>>>, Map<Class<?>, Set<Class<?>>>> merge =
                (src, dst) -> {
                    if (src == null) return;
                    for (Map.Entry<Class<?>, Set<Class<?>>> e : src.entrySet()) {
                        Class<?> source = e.getKey();
                        Set<Class<?>> targets = e.getValue();
                        // If the source already exists, union the target sets
                        dst.computeIfAbsent(source, k -> new java.util.HashSet<>())
                           .addAll(targets);
                    }
                };

        // Merge both internal DBs
        merge.accept(conversionDb, expected);
        merge.accept(userDb, expected);

        // -----------------------------------------------------------------
        // Verify that the method returns exactly the same data structure.
        // -----------------------------------------------------------------
        assertNotNull("Result map must not be null", actual);
        assertEquals("The size of the conversion map is incorrect", expected.size(), actual.size());
        assertEquals("The conversion map content differs from the expected", expected, actual);
    }
}
