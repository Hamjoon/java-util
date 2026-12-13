package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.math.BigDecimal;

/**
 * Tests for {@link Converter#convert2long(Object)}.
 */
public class Converter_convert2long_28_SDTest {

    @Test
    public void testConvert2long() {
        // null → 0
        assertEquals(0L, Converter.convert2long(null));

        // primitive wrapper numbers
        assertEquals(42L, Converter.convert2long(Integer.valueOf(42)));
        assertEquals(-17L, Converter.convert2long(Long.valueOf(-17L)));
        assertEquals(3L, Converter.convert2long(Double.valueOf(3.14))); // truncates toward zero
        assertEquals(5L, Converter.convert2long(Float.valueOf(5.9f)));

        // BigDecimal – should keep the integral part
        assertEquals(1234567890123456789L,
                Converter.convert2long(new BigDecimal("1234567890123456789.987")));

        // numeric strings
        assertEquals(0L, Converter.convert2long("0"));
        assertEquals(99L, Converter.convert2long("99"));
        assertEquals(-123L, Converter.convert2long("-123"));

        // boolean values – true → 1, false → 0
        assertEquals(1L, Converter.convert2long(Boolean.TRUE));
        assertEquals(0L, Converter.convert2long(Boolean.FALSE));

        // character – its Unicode code point is used
        assertEquals((long) 'A', Converter.convert2long(Character.valueOf('A')));
    }
}
