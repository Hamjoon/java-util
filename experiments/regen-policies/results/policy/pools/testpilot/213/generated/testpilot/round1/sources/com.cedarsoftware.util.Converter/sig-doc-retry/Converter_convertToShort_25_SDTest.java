package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToShort_25_SDTest {

    @Test
    public void testConvertToShort() {
        // null input should return null
        assertNull(Converter.convertToShort(null));

        // Short input should be returned unchanged
        Short originalShort = 123;
        assertEquals(originalShort, Converter.convertToShort(originalShort));

        // Integer within Short range
        Integer intVal = 123;
        assertEquals(Short.valueOf((short) 123), Converter.convertToShort(intVal));

        // Long within Short range
        Long longVal = 123L;
        assertEquals(Short.valueOf((short) 123), Converter.convertToShort(longVal));

        // String containing a valid short number
        String strVal = "123";
        assertEquals(Short.valueOf((short) 123), Converter.convertToShort(strVal));

        // Boolean true should become 1, false should become 0
        assertEquals(Short.valueOf((short) 1), Converter.convertToShort(Boolean.TRUE));
        assertEquals(Short.valueOf((short) 0), Converter.convertToShort(Boolean.FALSE));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConvertToShortUnsupportedObject() {
        // A non‑convertible object should cause an IllegalArgumentException
        Object garbage = new Object();
        Converter.convertToShort(garbage);
    }
}
