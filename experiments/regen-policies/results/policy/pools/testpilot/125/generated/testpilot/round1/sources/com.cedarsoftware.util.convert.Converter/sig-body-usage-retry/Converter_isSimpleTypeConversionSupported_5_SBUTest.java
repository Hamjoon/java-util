package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Test suite for {@link Converter#isSimpleTypeConversionSupported(Class, Class)}.
 * <p>
 * The original test failed because {@link Converter} no longer has a no‑arg constructor.
 * It now requires a {@link ConverterOptions} instance.  This fixed version supplies a
 * default {@code ConverterOptions} object so the test can compile and run.
 */
public class Converter_isSimpleTypeConversionSupported_5_SBUTest {

    @Test
    public void testIsSimpleTypeConversionSupported() {
        // The Converter now requires a ConverterOptions instance.
        ConverterOptions options = new ConverterOptions();
        Converter converter = new Converter(options);

        // Simple direct conversion (String -> Integer) should be supported
        assertTrue("String to Integer should be supported",
                converter.isSimpleTypeConversionSupported(String.class, Integer.class));

        // Target is a collection type – should be rejected
        assertFalse("String to List should NOT be supported (collection target)",
                converter.isSimpleTypeConversionSupported(String.class, List.class));

        // Source is Number.class – special handling maps to Long conversion
        assertTrue("Number to Long should be supported via special case",
                converter.isSimpleTypeConversionSupported(Number.class, Long.class));

        // Source is an array – should be rejected
        assertFalse("int[] to String should NOT be supported (array source)",
                converter.isSimpleTypeConversionSupported(int[].class, String.class));

        // Built‑in JDK simple types – Date, BigDecimal, AtomicInteger
        assertTrue("String to Date should be supported",
                converter.isSimpleTypeConversionSupported(String.class, Date.class));
        assertTrue("String to BigDecimal should be supported",
                converter.isSimpleTypeConversionSupported(String.class, BigDecimal.class));
        assertTrue("String to AtomicInteger should be supported",
                converter.isSimpleTypeConversionSupported(String.class, AtomicInteger.class));
    }
}
