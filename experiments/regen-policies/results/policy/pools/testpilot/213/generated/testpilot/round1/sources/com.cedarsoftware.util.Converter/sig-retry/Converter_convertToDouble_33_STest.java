package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

public class Converter_convertToDouble_33_STest {

    @Test
    public void testConvertToDouble() {
        // Direct Double instance
        Double d = 5.5;
        assertEquals(d, Converter.convertToDouble(d));

        // Integer should be converted to Double preserving value
        Integer i = 10;
        assertEquals(Double.valueOf(10.0), Converter.convertToDouble(i));

        // Numeric String should be parsed
        String numericString = "3.14";
        assertEquals(Double.valueOf(3.14), Converter.convertToDouble(numericString));

        // Non‑numeric String should result in an IllegalArgumentException
        String nonNumeric = "not a number";
        assertThrows(IllegalArgumentException.class,
                () -> Converter.convertToDouble(nonNumeric));

        // Null input should return null
        assertNull(Converter.convertToDouble(null));

        // Boolean true/false conversion (true → 1.0, false → 0.0)
        assertEquals(Double.valueOf(1.0), Converter.convertToDouble(Boolean.TRUE));
        assertEquals(Double.valueOf(0.0), Converter.convertToDouble(Boolean.FALSE));
    }
}
