package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Tests for {@link Converter#isSimpleTypeConversionSupported(Class, Class)}.
 */
public class Converter_isSimpleTypeConversionSupported_5_SUTest {

    @Test
    public void testIsSimpleTypeConversionSupported() {
        // The Converter class requires a ConverterOptions instance for construction.
        Converter converter = new Converter(new ConverterOptions());

        // Positive cases – built‑in simple type conversions
        assertTrue("String → Integer should be supported",
                converter.isSimpleTypeConversionSupported(String.class, Integer.class));
        assertTrue("Integer → String should be supported",
                converter.isSimpleTypeConversionSupported(Integer.class, String.class));
        assertTrue("String → BigDecimal should be supported",
                converter.isSimpleTypeConversionSupported(String.class, BigDecimal.class));
        assertTrue("String → AtomicInteger should be supported",
                converter.isSimpleTypeConversionSupported(String.class, AtomicInteger.class));

        // Same‑type conversion is trivially supported
        assertTrue("String → String should be supported",
                converter.isSimpleTypeConversionSupported(String.class, String.class));

        // Negative cases – types that are not considered “simple” by the converter
        assertFalse("List → String should NOT be supported",
                converter.isSimpleTypeConversionSupported(List.class, String.class));
        assertFalse("String → List should NOT be supported",
                converter.isSimpleTypeConversionSupported(String.class, List.class));
        assertFalse("Object → String should NOT be supported",
                converter.isSimpleTypeConversionSupported(Object.class, String.class));
        assertFalse("String → Object should NOT be supported",
                converter.isSimpleTypeConversionSupported(String.class, Object.class));
    }
}
