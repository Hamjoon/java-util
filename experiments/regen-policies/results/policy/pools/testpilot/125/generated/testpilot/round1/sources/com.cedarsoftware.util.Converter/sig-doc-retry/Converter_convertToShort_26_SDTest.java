package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToShort_26_SDTest {

    @Test
    public void testConvertToShort() {
        // null input should return null
        assertNull(Converter.convertToShort(null));

        // Short input should be returned unchanged
        Short originalShort = 12;
        assertEquals(originalShort, Converter.convertToShort(originalShort));

        // Integer input should be converted via shortValue()
        Integer intValue = 12345;
        assertEquals(Short.valueOf(intValue.shortValue()), Converter.convertToShort(intValue));

        // String numeric input should be parsed to Short
        assertEquals(Short.valueOf((short) -321), Converter.convertToShort("-321"));

        // Invalid numeric string should throw IllegalArgumentException
        try {
            Converter.convertToShort("not-a-number");
            fail("Expected IllegalArgumentException for non‑numeric string");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
