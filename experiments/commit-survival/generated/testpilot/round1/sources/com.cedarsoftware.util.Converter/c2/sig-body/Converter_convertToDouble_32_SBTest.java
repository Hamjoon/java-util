package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToDouble_32_SBTest {

    @Test
    public void testConvertToDouble() {
        // null input should return null
        assertNull(Converter.convertToDouble(null));

        // numeric wrapper types
        assertEquals(Double.valueOf(42.0), Converter.convertToDouble(Integer.valueOf(42)));
        assertEquals(Double.valueOf(1234567890123L), Converter.convertToDouble(Long.valueOf(1234567890123L)));

        // numeric strings
        assertEquals(Double.valueOf(2.718), Converter.convertToDouble("2.718"));

        // special string values
        Double nan = Converter.convertToDouble("NaN");
        assertNotNull(nan);
        assertTrue(Double.isNaN(nan));

        // booleans
        assertEquals(Double.valueOf(1.0), Converter.convertToDouble(Boolean.TRUE));
        assertEquals(Double.valueOf(0.0), Converter.convertToDouble(Boolean.FALSE));

        // invalid string should result in NumberFormatException
        try {
            Converter.convertToDouble("not a number");
            fail("Expected NumberFormatException for non‑numeric string");
        } catch (NumberFormatException ignored) {
            // expected outcome
        }
    }
}
