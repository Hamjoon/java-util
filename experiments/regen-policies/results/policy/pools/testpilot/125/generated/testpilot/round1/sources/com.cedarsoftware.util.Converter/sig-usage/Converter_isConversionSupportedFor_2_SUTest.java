package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.math.BigDecimal;
import java.util.Date;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.*;

public class Converter_isConversionSupportedFor_2_SUTest {

    // A simple subclass of Date to verify that inheritance is taken into account.
    public static class MyDate extends Date { }

    @Test
    public void testIsConversionSupportedFor() {
        // Positive cases – conversions that are known to be supported by the library.
        assertTrue("String → Integer should be supported", Converter.isConversionSupportedFor(String.class, Integer.class));
        assertTrue("String → Long should be supported", Converter.isConversionSupportedFor(String.class, Long.class));
        assertTrue("String → BigDecimal should be supported", Converter.isConversionSupportedFor(String.class, BigDecimal.class));
        assertTrue("String → Date should be supported", Converter.isConversionSupportedFor(String.class, Date.class));
        assertTrue("String → MyDate (subclass of Date) should be supported via inheritance", Converter.isConversionSupportedFor(String.class, MyDate.class));
        assertTrue("AtomicInteger → Integer (simple type conversion) should be supported", Converter.isConversionSupportedFor(AtomicInteger.class, Integer.class));

        // Negative cases – conversions that are not supported.
        assertFalse("String → Thread should NOT be supported", Converter.isConversionSupportedFor(String.class, Thread.class));
        assertFalse("Object → String should NOT be supported (no conversion defined)", Converter.isConversionSupportedFor(Object.class, String.class));
        assertFalse("Date → AtomicInteger should NOT be supported", Converter.isConversionSupportedFor(Date.class, AtomicInteger.class));
    }
}
