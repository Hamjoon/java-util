package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.math.BigDecimal;
import java.util.Date;
import java.util.concurrent.atomic.AtomicInteger;

public class Converter_isSimpleTypeConversionSupported_3_SBUTest {

    @Test
    public void testIsSimpleTypeConversionSupported() {
        // Positive cases – conversions that the Cedar Converter supports as “simple” types
        assertTrue("String → Integer should be supported",
                Converter.isSimpleTypeConversionSupported(String.class, Integer.class));
        assertTrue("Integer → Long should be supported",
                Converter.isSimpleTypeConversionSupported(Integer.class, Long.class));
        assertTrue("String → BigDecimal should be supported",
                Converter.isSimpleTypeConversionSupported(String.class, BigDecimal.class));
        assertTrue("String → AtomicInteger should be supported",
                Converter.isSimpleTypeConversionSupported(String.class, AtomicInteger.class));
        assertTrue("String → Date should be supported",
                Converter.isSimpleTypeConversionSupported(String.class, Date.class));

        // Negative cases – conversions that are not considered simple type conversions
        assertFalse("String → Thread should NOT be supported",
                Converter.isSimpleTypeConversionSupported(String.class, Thread.class));
        assertFalse("Object → String should NOT be supported",
                Converter.isSimpleTypeConversionSupported(Object.class, String.class));
    }
}
