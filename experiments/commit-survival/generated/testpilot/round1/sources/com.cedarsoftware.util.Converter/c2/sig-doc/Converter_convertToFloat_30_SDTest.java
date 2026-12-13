package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToFloat_30_SDTest {

    @Test
    public void testConvertToFloat() {
        // null input should return null
        assertNull("null input must return null", Converter.convertToFloat(null));

        // Integer input should be converted to Float preserving the numeric value
        Float fromInt = Converter.convertToFloat(Integer.valueOf(42));
        assertNotNull("Integer conversion returned null", fromInt);
        assertEquals("Integer conversion incorrect", 42.0f, fromInt.floatValue(), 0.000001f);

        // Double input should be converted to Float with appropriate rounding
        Float fromDouble = Converter.convertToFloat(Double.valueOf(3.14159));
        assertNotNull("Double conversion returned null", fromDouble);
        assertEquals("Double conversion incorrect", 3.14159f, fromDouble.floatValue(), 0.000001f);

        // Float input should be returned unchanged (or equal)
        Float originalFloat = Float.valueOf(7.5f);
        Float fromFloat = Converter.convertToFloat(originalFloat);
        assertNotNull("Float conversion returned null", fromFloat);
        assertEquals("Float conversion incorrect", originalFloat, fromFloat);

        // String containing a valid number should be parsed to Float
        Float fromString = Converter.convertToFloat("2.71828");
        assertNotNull("String conversion returned null", fromString);
        assertEquals("String conversion incorrect", 2.71828f, fromString.floatValue(), 0.000001f);
    }
}
