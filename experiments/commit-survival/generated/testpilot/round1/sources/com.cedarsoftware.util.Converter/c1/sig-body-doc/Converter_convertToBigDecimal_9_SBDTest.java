package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import java.math.BigDecimal;
import static org.junit.Assert.*;

public class Converter_convertToBigDecimal_9_SBDTest {

    @Test
    public void testConvertToBigDecimal() {
        // null input should return null
        assertNull(Converter.convertToBigDecimal(null));

        // empty string should be treated as zero
        assertEquals(BigDecimal.ZERO, Converter.convertToBigDecimal(""));

        // numeric string conversion
        BigDecimal fromString = Converter.convertToBigDecimal("123.45");
        assertEquals(new BigDecimal("123.45"), fromString);

        // integer conversion
        BigDecimal fromInt = Converter.convertToBigDecimal(100);
        assertEquals(new BigDecimal("100"), fromInt);

        // double conversion (uses BigDecimal.valueOf to avoid floating‑point surprises)
        BigDecimal fromDouble = Converter.convertToBigDecimal(12.34);
        assertEquals(BigDecimal.valueOf(12.34), fromDouble);

        // already a BigDecimal – should return an equal value (not necessarily the same instance)
        BigDecimal original = new BigDecimal("9.87");
        BigDecimal fromBigDecimal = Converter.convertToBigDecimal(original);
        assertEquals(original, fromBigDecimal);
    }
}
