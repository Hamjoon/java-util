package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2byte_21_SBTest {

    @Test
    public void testConvert2byte() {
        // null should return the default byte value 0
        assertEquals((byte) 0, Converter.convert2byte(null));

        // numeric types
        assertEquals((byte) 42, Converter.convert2byte(Integer.valueOf(42)));
        assertEquals((byte) -5, Converter.convert2byte(Long.valueOf(-5L)));
        assertEquals((byte) 7, Converter.convert2byte(Double.valueOf(7.9))); // truncates toward zero

        // String that represents a number
        assertEquals((byte) 123, Converter.convert2byte("123"));

        // Boolean values
        assertEquals((byte) 1, Converter.convert2byte(Boolean.TRUE));
        assertEquals((byte) 0, Converter.convert2byte(Boolean.FALSE));

        // Character (its numeric Unicode value)
        assertEquals((byte) 'A', Converter.convert2byte('A'));
    }
}
