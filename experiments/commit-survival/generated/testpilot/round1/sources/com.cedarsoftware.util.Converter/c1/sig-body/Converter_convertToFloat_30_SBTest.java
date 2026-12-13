package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToFloat_30_SBTest {

    @Test
    public void testConvertToFloat() {
        // null input should return null
        assertNull(Converter.convertToFloat(null));

        // Integer to Float
        assertEquals(Float.valueOf(5f), Converter.convertToFloat(Integer.valueOf(5)));

        // Long to Float
        assertEquals(Float.valueOf(10f), Converter.convertToFloat(Long.valueOf(10L)));

        // Double to Float (checking value, allowing normal float rounding)
        Float fromDouble = Converter.convertToFloat(Double.valueOf(3.14));
        assertEquals(Float.valueOf(3.14f), fromDouble);

        // String numeric to Float
        assertEquals(Float.valueOf(2.71f), Converter.convertToFloat("2.71"));
    }
}
