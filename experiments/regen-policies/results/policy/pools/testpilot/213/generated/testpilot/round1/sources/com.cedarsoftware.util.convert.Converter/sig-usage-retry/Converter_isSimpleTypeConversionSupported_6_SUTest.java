package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.math.BigDecimal;
import java.util.Date;
import java.util.concurrent.atomic.AtomicInteger;

public class Converter_isSimpleTypeConversionSupported_6_SUTest {

    @Test
    public void testIsSimpleTypeConversionSupported() {
        // The Converter class now requires a ConverterOptions instance.
        ConverterOptions options = new ConverterOptions();
        Converter converter = new Converter(options);

        // ---- Positive cases (should be supported) ----
        // String → Integer
        assertTrue("String → Integer should be supported",
                converter.isSimpleTypeConversionSupported(String.class, Integer.class));

        // String → Long
        assertTrue("String → Long should be supported",
                converter.isSimpleTypeConversionSupported(String.class, Long.class));

        // String → Double
        assertTrue("String → Double should be supported",
                converter.isSimpleTypeConversionSupported(String.class, Double.class));

        // String → Boolean
        assertTrue("String → Boolean should be supported",
                converter.isSimpleTypeConversionSupported(String.class, Boolean.class));

        // String → Date
        assertTrue("String → Date should be supported",
                converter.isSimpleTypeConversionSupported(String.class, Date.class));

        // String → BigDecimal
        assertTrue("String → BigDecimal should be supported",
                converter.isSimpleTypeConversionSupported(String.class, BigDecimal.class));

        // String → AtomicInteger
        assertTrue("String → AtomicInteger should be supported",
                converter.isSimpleTypeConversionSupported(String.class, AtomicInteger.class));

        // ---- Negative cases (should NOT be supported) ----
        // String → Object (no simple conversion defined)
        assertFalse("String → Object should NOT be supported",
                converter.isSimpleTypeConversionSupported(String.class, Object.class));

        // Integer → String (reverse direction is not a simple conversion)
        assertFalse("Integer → String should NOT be supported",
                converter.isSimpleTypeConversionSupported(Integer.class, String.class));

        // ArrayList → Integer (completely unrelated types)
        assertFalse("ArrayList → Integer should NOT be supported",
                converter.isSimpleTypeConversionSupported(java.util.ArrayList.class, Integer.class));

        // Date → String (conversion direction not covered by simple type conversion)
        assertFalse("Date → String should NOT be supported",
                converter.isSimpleTypeConversionSupported(Date.class, String.class));
    }
}
