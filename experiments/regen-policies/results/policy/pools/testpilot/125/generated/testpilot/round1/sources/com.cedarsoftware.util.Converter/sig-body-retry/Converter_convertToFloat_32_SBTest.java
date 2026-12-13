package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

public class Converter_convertToFloat_32_SBTest {

    @Test
    public void testConvertToFloat() {
        // null input should return null
        assertNull(Converter.convertToFloat(null));

        // Integer to Float conversion
        assertEquals(Float.valueOf(5f), Converter.convertToFloat(Integer.valueOf(5)));

        // Double to Float conversion (loss of precision is expected)
        assertEquals(Float.valueOf(5.5f), Converter.convertToFloat(Double.valueOf(5.5)));

        // String numeric to Float conversion
        assertEquals(Float.valueOf(3.14f), Converter.convertToFloat("3.14"));

        // Non‑convertible object should result in an IllegalArgumentException
        assertThrows(IllegalArgumentException.class,
                () -> Converter.convertToFloat(new Object()));
    }
}
