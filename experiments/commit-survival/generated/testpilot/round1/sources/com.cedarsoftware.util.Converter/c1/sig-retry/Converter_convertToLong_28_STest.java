package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToLong_28_STest {

    @Test
    public void testConvertToLong() {
        // null input should return null
        assertNull(Converter.convertToLong(null));

        // Direct Long instance
        Long longValue = 123L;
        assertEquals(longValue, Converter.convertToLong(longValue));

        // Integer should be converted to Long
        assertEquals(Long.valueOf(456L), Converter.convertToLong(Integer.valueOf(456)));

        // Double should be truncated to Long
        assertEquals(Long.valueOf(789L), Converter.convertToLong(Double.valueOf(789.99)));

        // Numeric String (no surrounding whitespace) should be parsed
        assertEquals(Long.valueOf(321L), Converter.convertToLong("321"));

        // String with surrounding whitespace is **not** trimmed by Converter → returns null
        assertNull(Converter.convertToLong(" 654 "));

        // Non‑numeric String cannot be converted → null
        assertNull(Converter.convertToLong("abc"));

        // Boolean true → 1, false → 0
        assertEquals(Long.valueOf(1L), Converter.convertToLong(Boolean.TRUE));
        assertEquals(Long.valueOf(0L), Converter.convertToLong(Boolean.FALSE));
    }
}
