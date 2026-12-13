package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToShort_26_SBDTest {

    @Test
    public void testConvertToShort() {
        // null input should return null
        assertNull(Converter.convertToShort(null));

        // Numeric types
        assertEquals(Short.valueOf((short) 123), Converter.convertToShort(123));          // Integer
        assertEquals(Short.valueOf((short) 456), Converter.convertToShort(456L));       // Long
        assertEquals(Short.valueOf((short) 12), Converter.convertToShort(12.9));        // Double (truncates)

        // String that represents a number
        assertEquals(Short.valueOf((short) -7), Converter.convertToShort("-7"));

        // Boolean values (true -> 1, false -> 0)
        assertEquals(Short.valueOf((short) 1), Converter.convertToShort(Boolean.TRUE));
        assertEquals(Short.valueOf((short) 0), Converter.convertToShort(Boolean.FALSE));
    }
}
