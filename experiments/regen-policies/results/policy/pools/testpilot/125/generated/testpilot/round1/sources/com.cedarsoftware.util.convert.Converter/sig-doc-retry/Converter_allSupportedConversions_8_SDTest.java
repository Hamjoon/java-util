package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import java.util.Map;
import java.util.Set;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link Converter#allSupportedConversions()} method.
 */
public class Converter_allSupportedConversions_8_SDTest {

    @Test
    public void testAllSupportedConversions() {
        // Arrange – create a fresh Converter instance with default options
        Converter converter = new Converter(new ConverterOptions());

        // Act – retrieve the map of all supported conversions
        Map<Class<?>, Set<Class<?>>> conversions = converter.allSupportedConversions();

        // Assert – the map must be non‑null and contain entries
        assertNotNull("The conversions map should not be null", conversions);
        assertFalse("The conversions map should not be empty", conversions.isEmpty());

        // ---- Verify conversions for String source ----
        Set<Class<?>> stringTargets = conversions.get(String.class);
        assertNotNull("String should be a source class in the map", stringTargets);
        // Common numeric and boolean targets that the library supports
        assertThat(stringTargets, hasItems(Integer.class, Long.class, Double.class, Boolean.class, Float.class));

        // ---- Verify conversions for Integer source ----
        Set<Class<?>> integerTargets = conversions.get(Integer.class);
        assertNotNull("Integer should be a source class in the map", integerTargets);
        // Integer can be converted to its string representation and to other numeric types
        assertThat(integerTargets, hasItems(String.class, Long.class, Double.class, Float.class, Short.class, Byte.class));

        // ---- Verify that an unrelated class is not present ----
        assertNull("Thread should not appear as a source class in the map", conversions.get(Thread.class));
    }
}
