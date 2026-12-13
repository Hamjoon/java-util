package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToShort_24_STest {

    @Test
    public void testConvertToShort() {
        // null input should return null
        assertNull(Converter.convertToShort(null));

        // Already a Short should be returned unchanged (value equality)
        Short original = 123;
        assertEquals(original, Converter.convertToShort(original));

        // Integer within Short range
        assertEquals(Short.valueOf((short) 12345), Converter.convertToShort(Integer.valueOf(12345)));

        // Double – fractional part should be discarded
        assertEquals(Short.valueOf((short) 12), Converter.convertToShort(Double.valueOf(12.34)));

        // Numeric String
        assertEquals(Short.valueOf((short) -7), Converter.convertToShort("-7"));

        // Boolean true/false should map to 1/0
        assertEquals(Short.valueOf((short) 1), Converter.convertToShort(Boolean.TRUE));
        assertEquals(Short.valueOf((short) 0), Converter.convertToShort(Boolean.FALSE));
    }
}
