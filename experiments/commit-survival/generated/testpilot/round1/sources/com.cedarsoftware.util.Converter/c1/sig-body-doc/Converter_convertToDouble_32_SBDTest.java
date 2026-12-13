package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToDouble_32_SBDTest {

    @Test
    public void testConvertToDouble() {
        // null input should return null
        assertNull("convertToDouble(null) should return null", Converter.convertToDouble(null));

        // Integer to Double
        Double fromInt = Converter.convertToDouble(Integer.valueOf(5));
        assertEquals("Integer 5 should convert to Double 5.0", Double.valueOf(5.0), fromInt);

        // Long to Double
        Double fromLong = Converter.convertToDouble(Long.valueOf(10L));
        assertEquals("Long 10 should convert to Double 10.0", Double.valueOf(10.0), fromLong);

        // Double (already a Double) should be unchanged
        Double originalDouble = Double.valueOf(2.5);
        Double fromDouble = Converter.convertToDouble(originalDouble);
        assertEquals("Double 2.5 should remain Double 2.5", originalDouble, fromDouble);

        // String numeric representation to Double
        Double fromString = Converter.convertToDouble("7.89");
        assertEquals("String \"7.89\" should convert to Double 7.89", Double.valueOf(7.89), fromString);
    }
}
