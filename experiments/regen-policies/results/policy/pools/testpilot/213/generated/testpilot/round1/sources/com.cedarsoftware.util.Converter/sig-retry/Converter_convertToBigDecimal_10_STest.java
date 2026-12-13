package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import java.math.BigDecimal;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToBigDecimal_10_STest {

    @Test
    public void testConvertToBigDecimal() {
        // null input should return null
        assertNull(Converter.convertToBigDecimal(null));

        // Numbers
        assertEquals(BigDecimal.valueOf(123), Converter.convertToBigDecimal(123));
        assertEquals(BigDecimal.valueOf(1234567890123L), Converter.convertToBigDecimal(1234567890123L));
        assertEquals(BigDecimal.valueOf(12.34), Converter.convertToBigDecimal(12.34));

        // Strings (no surrounding whitespace)
        assertEquals(new BigDecimal("45.67"), Converter.convertToBigDecimal("45.67"));

        // Whitespace‑surrounded strings are not supported by the current implementation
        try {
            Converter.convertToBigDecimal("  89.01  ");
            fail("Expected IllegalArgumentException for whitespace‑surrounded string");
        } catch (IllegalArgumentException ignored) {
            // expected path
        }

        // Booleans
        assertEquals(BigDecimal.ONE, Converter.convertToBigDecimal(Boolean.TRUE));
        assertEquals(BigDecimal.ZERO, Converter.convertToBigDecimal(Boolean.FALSE));

        // Unsupported type should throw IllegalArgumentException
        try {
            Converter.convertToBigDecimal(new Object());
            fail("Expected IllegalArgumentException for unsupported type");
        } catch (IllegalArgumentException ignored) {
            // expected path
        }
    }
}
