package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import java.math.BigDecimal;
import static org.junit.Assert.*;

public class Converter_convertToBigDecimal_10_SBTest {

    @Test
    public void testConvertToBigDecimal() {
        // null input should return null
        assertNull("null should convert to null", Converter.convertToBigDecimal(null));

        // String representation of a decimal number
        assertEquals("String \"123.45\" should convert correctly",
                new BigDecimal("123.45"),
                Converter.convertToBigDecimal("123.45"));

        // Integer conversion
        assertEquals("Integer 10 should convert to BigDecimal 10",
                new BigDecimal("10"),
                Converter.convertToBigDecimal(10));

        // Double conversion (exact representation)
        assertEquals("Double 10.5 should convert to BigDecimal 10.5",
                new BigDecimal("10.5"),
                Converter.convertToBigDecimal(10.5));

        // Invalid numeric string should throw a NumberFormatException (or IllegalArgumentException)
        try {
            Converter.convertToBigDecimal("not-a-number");
            fail("Expected an exception for non‑numeric string");
        } catch (Exception e) {
            assertTrue("Exception should be NumberFormatException or IllegalArgumentException",
                    e instanceof NumberFormatException || e instanceof IllegalArgumentException);
        }
    }
}
