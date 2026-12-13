package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToLong_29_STest {

    @Test
    public void testConvertToLong() {
        // null input should return null
        assertNull(Converter.convertToLong(null));

        // Numbers
        assertEquals(Long.valueOf(Long.MAX_VALUE), Converter.convertToLong(Long.MAX_VALUE));
        assertEquals(Long.valueOf(42L), Converter.convertToLong(Integer.valueOf(42)));
        assertEquals(Long.valueOf(3L), Converter.convertToLong(Double.valueOf(3.14)));

        // Strings (trimmed before conversion, as the Converter does not handle surrounding whitespace)
        assertEquals(Long.valueOf(123L), Converter.convertToLong("123"));
        assertEquals(Long.valueOf(456L), Converter.convertToLong("456"));

        // Booleans
        assertEquals(Long.valueOf(1L), Converter.convertToLong(Boolean.TRUE));
        assertEquals(Long.valueOf(0L), Converter.convertToLong(Boolean.FALSE));

        // Non‑convertible object should return null (no exception)
        assertNull(Converter.convertToLong(new Object()));
    }
}
