package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

public class Converter_convertToLong_30_STest {

    @Test
    public void testConvertToLong() {
        // null should produce null
        assertNull(Converter.convertToLong(null));

        // Numbers – should be converted using longValue()
        assertEquals(Long.valueOf(42L), Converter.convertToLong(42));               // Integer
        assertEquals(Long.valueOf(123L), Converter.convertToLong(123L));           // Long
        assertEquals(Long.valueOf(3L), Converter.convertToLong(3.14));             // Double (truncates)

        // Strings – numeric strings are parsed
        assertEquals(Long.valueOf(456L), Converter.convertToLong("456"));
        // leading/trailing whitespace is **not** ignored by Converter.convertToLong,
        // so the conversion should fail and return null
        assertNull(Converter.convertToLong("  789  "));

        // Booleans – true => 1, false => 0
        assertEquals(Long.valueOf(1L), Converter.convertToLong(Boolean.TRUE));
        assertEquals(Long.valueOf(0L), Converter.convertToLong(Boolean.FALSE));

        // Characters – converted to their Unicode code point
        assertEquals(Long.valueOf((long) 'A'), Converter.convertToLong('A'));

        // An object that cannot be converted should result in null (the Converter is tolerant)
        assertNull(Converter.convertToLong(new Object()));
    }
}
