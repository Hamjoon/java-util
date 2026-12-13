package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToDouble_33_SDTest {

    @Test
    public void testConvertToDouble() {
        // null input should return null
        assertNull("null input must return null", Converter.convertToDouble(null));

        // Double input should be returned unchanged (value‑wise)
        Double originalDouble = 5.5;
        Double convertedDouble = Converter.convertToDouble(originalDouble);
        assertNotNull("Double input must not return null", convertedDouble);
        assertEquals("Double value should be preserved", originalDouble, convertedDouble);

        // Integer input should be converted to a Double with the same numeric value
        Integer intValue = 10;
        Double fromInt = Converter.convertToDouble(intValue);
        assertNotNull("Integer input must not return null", fromInt);
        assertEquals("Integer should be converted to Double", 10.0, fromInt, 0.0);

        // String containing a valid number should be parsed to Double
        String numericString = "3.14159";
        Double fromString = Converter.convertToDouble(numericString);
        assertNotNull("Numeric String input must not return null", fromString);
        assertEquals("String numeric value should be parsed correctly", 3.14159, fromString, 0.000001);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConvertToDoubleInvalidString() {
        // String that cannot be parsed should throw IllegalArgumentException
        Converter.convertToDouble("not-a-number");
    }
}
