package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import com.cedarsoftware.util.convert.CommonValues;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2long_28_SBDTest {

    @Test
    public void testConvert2long() {
        // null should return the constant LONG_ZERO (which is 0L)
        assertEquals(CommonValues.LONG_ZERO.longValue(), Converter.convert2long(null));

        // Integer conversion
        Integer intVal = 42;
        assertEquals(42L, Converter.convert2long(intVal));

        // Long conversion (already a long)
        Long longVal = 1234567890123L;
        assertEquals(1234567890123L, Converter.convert2long(longVal));

        // Double conversion – should truncate toward zero
        Double doubleVal = 12.99;
        assertEquals(12L, Converter.convert2long(doubleVal));

        // String conversion – numeric string
        String numericString = "98765";
        assertEquals(98765L, Converter.convert2long(numericString));

        // String conversion – negative numeric string
        String negativeString = "-321";
        assertEquals(-321L, Converter.convert2long(negativeString));

        // Boolean conversion – true should become 1, false should become 0
        assertEquals(1L, Converter.convert2long(Boolean.TRUE));
        assertEquals(0L, Converter.convert2long(Boolean.FALSE));

        // Unconvertible type – should throw a RuntimeException (ConvertException)
        try {
            Converter.convert2long(new Object());
            fail("Expected an exception when converting an unsupported type");
        } catch (RuntimeException ignored) {
            // Expected path – the exact exception type is ConvertException which extends RuntimeException
        }
    }
}
