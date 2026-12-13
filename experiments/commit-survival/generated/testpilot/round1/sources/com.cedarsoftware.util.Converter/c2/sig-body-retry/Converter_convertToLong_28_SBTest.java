package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToLong_28_SBTest {

    @Test
    public void testConvertToLong() {
        // null input should return null
        assertNull("convertToLong(null) should be null", Converter.convertToLong(null));

        // Long instance should be returned unchanged
        Long longValue = 123L;
        assertEquals("convertToLong(Long) should return the same Long", longValue, Converter.convertToLong(longValue));

        // Integer should be converted to Long
        Integer intValue = 456;
        assertEquals("convertToLong(Integer) should convert to Long", Long.valueOf(456L), Converter.convertToLong(intValue));

        // String containing a valid number should be converted
        assertEquals("convertToLong(String) should parse numeric string", Long.valueOf(789L), Converter.convertToLong("789"));

        // String with surrounding whitespace is not trimmed by Converter.convertToLong;
        // it throws IllegalArgumentException, so we verify that behaviour.
        try {
            Converter.convertToLong(" 10 ");
            fail("convertToLong(\" 10 \") should have thrown IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            // expected exception – test passes
        }

        // Boolean values are not convertible to Long – expect null
        assertNull("convertToLong(Boolean) should be null", Converter.convertToLong(Boolean.TRUE));

        // Non‑numeric String should not be convertible – expect null
        assertNull("convertToLong(non‑numeric String) should be null", Converter.convertToLong("abc"));
    }
}
