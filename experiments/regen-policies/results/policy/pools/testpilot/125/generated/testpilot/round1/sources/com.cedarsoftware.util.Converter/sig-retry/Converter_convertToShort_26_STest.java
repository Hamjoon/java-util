package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToShort_26_STest {

    @Test
    public void testConvertToShortValidValues() {
        // direct Short instance
        Short s = Short.valueOf((short) 7);
        assertEquals(s, Converter.convertToShort(s));

        // numeric types within Short range
        assertEquals(s, Converter.convertToShort(Integer.valueOf(7)));
        assertEquals(s, Converter.convertToShort(Long.valueOf(7L)));
        assertEquals(s, Converter.convertToShort(Float.valueOf(7.0f)));
        assertEquals(s, Converter.convertToShort(Double.valueOf(7.0)));

        // numeric String
        assertEquals(s, Converter.convertToShort("7"));

        // boolean values
        assertEquals(Short.valueOf((short) 1), Converter.convertToShort(Boolean.TRUE));
        assertEquals(Short.valueOf((short) 0), Converter.convertToShort(Boolean.FALSE));

        // null input should yield null
        assertNull(Converter.convertToShort(null));
    }

    @Test
    public void testConvertToShortInvalidStringThrowsException() {
        try {
            Converter.convertToShort("not a number");
            fail("Expected IllegalArgumentException for non‑numeric string");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }

    @Test
    public void testConvertToShortOverflowThrowsException() {
        try {
            Converter.convertToShort(Integer.valueOf(40000));
            fail("Expected IllegalArgumentException for value outside Short range");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }
}
