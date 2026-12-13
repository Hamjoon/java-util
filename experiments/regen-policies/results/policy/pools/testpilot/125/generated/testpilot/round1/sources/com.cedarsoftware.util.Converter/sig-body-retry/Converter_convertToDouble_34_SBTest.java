package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;

public class Converter_convertToDouble_34_SBTest {

    @Test
    public void testConvertToDoubleValidValues() {
        // null input should return null
        assertNull(Converter.convertToDouble(null));

        // Integer conversion
        assertEquals(Double.valueOf(42.0), Converter.convertToDouble(Integer.valueOf(42)));

        // Long conversion (value within Double precision range)
        assertEquals(Double.valueOf(1234567890123L), Converter.convertToDouble(Long.valueOf(1234567890123L)));

        // Float conversion
        assertEquals(Double.valueOf(2.5), Converter.convertToDouble(Float.valueOf(2.5f)));

        // Double conversion (should return the same value)
        Double original = Double.valueOf(-3.14);
        assertEquals(original, Converter.convertToDouble(original));

        // String numeric conversion
        assertEquals(Double.valueOf(3.14), Converter.convertToDouble("3.14"));

        // String with surrounding whitespace
        assertEquals(Double.valueOf(10.0), Converter.convertToDouble(" 10 "));

        // BigDecimal conversion
        BigDecimal bd = new BigDecimal("123.456");
        assertEquals(Double.valueOf(123.456), Converter.convertToDouble(bd));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConvertToDoubleInvalidString() {
        // String that cannot be parsed as a number should throw IllegalArgumentException
        Converter.convertToDouble("not a number");
    }
}
