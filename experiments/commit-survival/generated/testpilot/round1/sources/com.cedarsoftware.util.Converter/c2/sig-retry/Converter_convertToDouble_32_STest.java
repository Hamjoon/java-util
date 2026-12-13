package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

public class Converter_convertToDouble_32_STest {

    @Test
    public void testConvertToDouble() {
        // Numeric types
        assertEquals(Double.valueOf(5.0), Converter.convertToDouble(5));               // Integer
        assertEquals(Double.valueOf(5.0), Converter.convertToDouble(5L));              // Long
        assertEquals(Double.valueOf(5.0), Converter.convertToDouble(5.0f));            // Float
        assertEquals(Double.valueOf(5.0), Converter.convertToDouble(5.0d));            // Double

        // String representations of numbers
        assertEquals(Double.valueOf(5.0), Converter.convertToDouble("5"));
        assertEquals(Double.valueOf(5.5), Converter.convertToDouble("5.5"));
        assertTrue(Double.isNaN(Converter.convertToDouble("NaN")));

        // Null handling
        assertNull(Converter.convertToDouble(null));

        // Unparsable string should throw IllegalArgumentException
        try {
            Converter.convertToDouble("not-a-number");
            fail("Expected IllegalArgumentException for unparsable string");
        } catch (IllegalArgumentException ignored) {
            // expected
        }
    }
}
