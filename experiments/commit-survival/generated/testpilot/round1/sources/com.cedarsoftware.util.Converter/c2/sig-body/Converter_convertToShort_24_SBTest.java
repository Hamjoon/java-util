package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.math.BigDecimal;
import java.math.BigInteger;

/**
 * Tests for {@link Converter#convertToShort(Object)}.
 */
public class Converter_convertToShort_24_SBTest {

    @Test
    public void testConvertToShort() {
        // null should return null
        assertNull(Converter.convertToShort(null));

        // Direct Short instance
        Short s = 5;
        assertEquals(s, Converter.convertToShort(s));

        // Primitive numeric types
        assertEquals(Short.valueOf((short) 123), Converter.convertToShort(123));          // int
        assertEquals(Short.valueOf((short) -10), Converter.convertToShort(-10L));        // long
        assertEquals(Short.valueOf((short) 7), Converter.convertToShort(7.0));           // double
        assertEquals(Short.valueOf((short) 8), Converter.convertToShort(8.0f));         // float
        assertEquals(Short.valueOf((short) 9), Converter.convertToShort((byte) 9));       // byte

        // String containing a numeric value
        assertEquals(Short.valueOf((short) 8), Converter.convertToShort("8"));

        // BigInteger and BigDecimal
        assertEquals(Short.valueOf((short) 9), Converter.convertToShort(new BigInteger("9")));
        assertEquals(Short.valueOf((short) 10), Converter.convertToShort(new BigDecimal("10")));
    }
}
