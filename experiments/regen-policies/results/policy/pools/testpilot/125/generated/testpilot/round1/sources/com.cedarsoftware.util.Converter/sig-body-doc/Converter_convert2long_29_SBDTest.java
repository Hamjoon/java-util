package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2long_29_SBDTest {

    @Test
    public void testConvert2long() {
        // null should return 0
        assertEquals(0L, Converter.convert2long(null));

        // Integer conversion
        assertEquals(42L, Converter.convert2long(Integer.valueOf(42)));

        // Long conversion (already a long)
        assertEquals(1234567890123L, Converter.convert2long(Long.valueOf(1234567890123L)));

        // Double conversion (truncates toward zero)
        assertEquals(99L, Converter.convert2long(Double.valueOf(99.9)));

        // String numeric conversion
        assertEquals(-77L, Converter.convert2long("-77"));

        // Boolean true should convert to 1, false to 0 (as per typical conversion rules)
        assertEquals(1L, Converter.convert2long(Boolean.TRUE));
        assertEquals(0L, Converter.convert2long(Boolean.FALSE));

        // Char conversion – the numeric value of the character
        assertEquals((long) 'A', Converter.convert2long(Character.valueOf('A')));
    }
}
