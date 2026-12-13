package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.*;

public class Converter_isSimpleTypeConversionSupported_5_SDUTest {

    @Test
    public void testIsSimpleTypeConversionSupported() {
        // Arrange – create a Converter instance with default options
        Converter converter = new Converter(new ConverterOptions());

        // Simple type conversions that are known to be supported by Cedar's Converter
        assertTrue("String → Integer should be supported",
                converter.isSimpleTypeConversionSupported(String.class, Integer.class));
        assertTrue("Integer → String should be supported",
                converter.isSimpleTypeConversionSupported(Integer.class, String.class));
        assertTrue("String → Boolean should be supported",
                converter.isSimpleTypeConversionSupported(String.class, Boolean.class));
        assertTrue("String → Date should be supported",
                converter.isSimpleTypeConversionSupported(String.class, Date.class));
        assertTrue("BigDecimal → String should be supported",
                converter.isSimpleTypeConversionSupported(BigDecimal.class, String.class));
        assertTrue("AtomicInteger → String should be supported",
                converter.isSimpleTypeConversionSupported(AtomicInteger.class, String.class));

        // Conversions that are *not* simple type conversions (collections, arrays, unrelated types)
        assertFalse("String → List should NOT be supported as a simple type conversion",
                converter.isSimpleTypeConversionSupported(String.class, List.class));
        assertFalse("String → int[] should NOT be supported as a simple type conversion",
                converter.isSimpleTypeConversionSupported(String.class, int[].class));
        assertFalse("String → Thread should NOT be supported as a simple type conversion",
                converter.isSimpleTypeConversionSupported(String.class, Thread.class));

        // Verify that the method is symmetric for the same source and target (should be true for identity)
        assertTrue("String → String (identity) should be supported",
                converter.isSimpleTypeConversionSupported(String.class, String.class));
    }
}
