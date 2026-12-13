package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToShort_24_SDTest {

    @Test
    public void testConvertToShort() {
        // null input should return null
        assertNull(Converter.convertToShort(null));

        // direct Short input should be returned unchanged
        Short shortVal = 123;
        assertEquals(shortVal, Converter.convertToShort(shortVal));

        // Integer, Long and numeric String should be converted correctly
        assertEquals(shortVal, Converter.convertToShort(Integer.valueOf(123)));
        assertEquals(shortVal, Converter.convertToShort(Long.valueOf(123L)));
        assertEquals(shortVal, Converter.convertToShort("123"));

        // Non‑numeric String should cause an IllegalArgumentException
        try {
            Converter.convertToShort("abc");
            fail("Expected IllegalArgumentException for non‑numeric input");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
