package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import com.cedarsoftware.util.convert.CommonValues;
import org.junit.Test;
import static org.junit.Assert.*;

import java.math.BigDecimal;

/**
 * Tests for {@link Converter#convert2long(Object)}.
 */
public class Converter_convert2long_29_SBTest {

    @Test
    public void testConvert2long() {
        // null should return the constant LONG_ZERO (0L)
        assertEquals(CommonValues.LONG_ZERO.longValue(), Converter.convert2long(null));

        // Direct numeric types
        assertEquals(123L, Converter.convert2long(Long.valueOf(123)));
        assertEquals(456L, Converter.convert2long(Integer.valueOf(456)));
        assertEquals(789L, Converter.convert2long(Short.valueOf((short) 789)));
        assertEquals(65L, Converter.convert2long(Byte.valueOf((byte) 321))); // (byte)321 == 65

        // String representations (including surrounding whitespace)
        assertEquals(1000L, Converter.convert2long("1000"));
        assertEquals(2000L, Converter.convert2long("  2000  "));

        // Boolean conversion – true → 1, false → 0
        assertEquals(1L, Converter.convert2long(Boolean.TRUE));
        assertEquals(0L, Converter.convert2long(Boolean.FALSE));

        // Floating‑point numbers are truncated toward zero
        assertEquals(3L, Converter.convert2long(3.9));
        assertEquals(-4L, Converter.convert2long(-4.7));

        // BigDecimal conversion
        assertEquals(5L, Converter.convert2long(new BigDecimal("5.2")));
        assertEquals(-6L, Converter.convert2long(new BigDecimal("-6.9")));
    }
}
