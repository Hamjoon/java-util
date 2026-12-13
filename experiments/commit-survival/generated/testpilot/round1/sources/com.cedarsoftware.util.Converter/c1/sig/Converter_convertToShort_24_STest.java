package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToShort_24_STest {

    @Test
    public void testConvertToShort() {
        // null input should return null
        assertNull("null should convert to null", Converter.convertToShort(null));

        // Integer to Short
        Short fromInt = Converter.convertToShort(Integer.valueOf(123));
        assertEquals("Integer 123 should convert to Short 123", Short.valueOf((short) 123), fromInt);

        // Long to Short
        Short fromLong = Converter.convertToShort(Long.valueOf(321L));
        assertEquals("Long 321 should convert to Short 321", Short.valueOf((short) 321), fromLong);

        // Double to Short (truncates fractional part)
        Short fromDouble = Converter.convertToShort(Double.valueOf(12.9));
        assertEquals("Double 12.9 should convert to Short 12", Short.valueOf((short) 12), fromDouble);

        // Numeric String to Short
        Short fromString = Converter.convertToShort("456");
        assertEquals("String \"456\" should convert to Short 456", Short.valueOf((short) 456), fromString);

        // Boolean true to Short (1)
        Short fromTrue = Converter.convertToShort(Boolean.TRUE);
        assertEquals("Boolean TRUE should convert to Short 1", Short.valueOf((short) 1), fromTrue);

        // Boolean false to Short (0)
        Short fromFalse = Converter.convertToShort(Boolean.FALSE);
        assertEquals("Boolean FALSE should convert to Short 0", Short.valueOf((short) 0), fromFalse);
    }
}
