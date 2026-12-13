package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

public class Converter_convert2int_25_SDTest {

    @Test
    public void testConvert2int() {
        // null should become 0
        assertEquals(0, Converter.convert2int(null));

        // Numbers should be converted via intValue()
        assertEquals(42, Converter.convert2int(Integer.valueOf(42)));
        assertEquals(-7, Converter.convert2int(Long.valueOf(-7L)));
        assertEquals(3, Converter.convert2int(Double.valueOf(3.14))); // truncates toward zero

        // Booleans: true -> 1, false -> 0
        assertEquals(1, Converter.convert2int(Boolean.TRUE));
        assertEquals(0, Converter.convert2int(Boolean.FALSE));

        // Strings that represent numbers
        assertEquals(123, Converter.convert2int("123"));
        assertEquals(-456, Converter.convert2int("-456"));
        assertEquals(0, Converter.convert2int("0"));

        // Strings that do NOT represent numbers should throw IllegalArgumentException
        assertThrows(IllegalArgumentException.class,
                () -> Converter.convert2int("not a number"));
        assertThrows(IllegalArgumentException.class,
                () -> Converter.convert2int("123abc"));
        assertThrows(IllegalArgumentException.class,
                () -> Converter.convert2int(""));

        // Mixed type: CharSequence implementation other than String
        assertEquals(77, Converter.convert2int(new StringBuilder("77")));

        // Edge case: very large number that overflows int – should be truncated to int range
        long big = Integer.MAX_VALUE + 100L;
        assertEquals((int) big, Converter.convert2int(Long.valueOf(big)));
    }
}
