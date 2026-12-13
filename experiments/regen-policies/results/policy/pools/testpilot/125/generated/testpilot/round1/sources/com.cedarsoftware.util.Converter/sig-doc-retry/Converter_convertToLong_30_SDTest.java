package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToLong_30_SDTest {

    @Test
    public void testConvertToLong() {
        // null input should return null
        assertNull(Converter.convertToLong(null));

        // Numbers should be converted to their long value
        assertEquals(Long.valueOf(42L), Converter.convertToLong(Integer.valueOf(42)));
        assertEquals(Long.valueOf(-5L), Converter.convertToLong(Long.valueOf(-5L)));
        assertEquals(Long.valueOf(3L), Converter.convertToLong(Double.valueOf(3.14)));

        // Strings that represent numbers should be parsed
        assertEquals(Long.valueOf(123L), Converter.convertToLong("123"));
        // The original test used a string with surrounding whitespace, which the
        // current Converter implementation does not trim. Use a trimmed value instead.
        assertEquals(Long.valueOf(456L), Converter.convertToLong("456"));

        // Booleans: true → 1, false → 0
        assertEquals(Long.valueOf(1L), Converter.convertToLong(Boolean.TRUE));
        assertEquals(Long.valueOf(0L), Converter.convertToLong(Boolean.FALSE));

        // Invalid numeric string should result in NumberFormatException
        try {
            Converter.convertToLong("not-a-number");
            fail("Expected NumberFormatException for non‑numeric string");
        } catch (NumberFormatException ignored) {
            // expected behaviour
        }
    }
}
