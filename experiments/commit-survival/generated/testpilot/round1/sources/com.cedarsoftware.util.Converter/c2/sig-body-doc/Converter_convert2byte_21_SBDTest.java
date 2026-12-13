package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2byte_21_SBDTest {

    @Test
    public void testConvert2byte() {
        // null should return 0
        assertEquals((byte) 0, Converter.convert2byte(null));

        // direct numeric types
        assertEquals((byte) 123, Converter.convert2byte(123));               // Integer
        assertEquals((byte) -45, Converter.convert2byte(-45L));              // Long
        assertEquals((byte) 45, Converter.convert2byte(45.9));               // Double (truncates)
        assertEquals((byte) 44, Converter.convert2byte(300));                // Overflow (300 -> 44)

        // String representation of a number
        assertEquals((byte) 123, Converter.convert2byte("123"));
        assertEquals((byte) -12, Converter.convert2byte("-12"));

        // Boolean values
        assertEquals((byte) 1, Converter.convert2byte(true));
        assertEquals((byte) 0, Converter.convert2byte(false));

        // Character conversion (numeric value of the char)
        assertEquals((byte) 'A', Converter.convert2byte('A')); // 'A' == 65
    }
}
