package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Converter#convertToByte(Object)}.
 */
public class Converter_convertToByte_23_SDTest {

    @Test
    public void testConvertToByte() {
        // null input should return null
        assertNull("null input must return null", Converter.convertToByte(null));

        // Byte input should be returned unchanged
        Byte originalByte = 5;
        assertEquals("Byte input should be returned unchanged", originalByte, Converter.convertToByte(originalByte));

        // Integer within byte range
        Integer intInRange = 100;
        assertEquals("Integer within byte range should be converted", Byte.valueOf(intInRange.byteValue()),
                Converter.convertToByte(intInRange));

        // Long within byte range
        Long longInRange = 127L;
        assertEquals("Long within byte range should be converted", Byte.valueOf((byte) 127),
                Converter.convertToByte(longInRange));

        // String numeric (including negative)
        String numericString = "-12";
        assertEquals("Numeric String should be converted", Byte.valueOf((byte) -12),
                Converter.convertToByte(numericString));

        // Out‑of‑range numeric value should cause IllegalArgumentException
        try {
            Converter.convertToByte(200); // 200 is outside the signed byte range (-128..127)
            fail("Expected IllegalArgumentException for out‑of‑range numeric value");
        } catch (Exception e) {
            assertThat("Exception type for out‑of‑range value", e, Matchers.instanceOf(IllegalArgumentException.class));
        }

        // Non‑numeric String should cause NumberFormatException
        try {
            Converter.convertToByte("not-a-number");
            fail("Expected NumberFormatException for non‑numeric String");
        } catch (Exception e) {
            assertThat("Exception type for non‑numeric String", e, Matchers.instanceOf(NumberFormatException.class));
        }
    }
}
