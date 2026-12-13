package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import java.math.BigDecimal;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToBigDecimal_9_STest {

    @Test
    public void testConvertToBigDecimal() {
        // null input should return null
        assertNull(Converter.convertToBigDecimal(null));

        // Already a BigDecimal should be returned unchanged (same instance)
        BigDecimal bd = new BigDecimal("12345.6789");
        assertSame(bd, Converter.convertToBigDecimal(bd));

        // Integer, Long, Short, Byte
        assertEquals(new BigDecimal(42), Converter.convertToBigDecimal(Integer.valueOf(42)));
        assertEquals(new BigDecimal(1234567890123L), Converter.convertToBigDecimal(Long.valueOf(1234567890123L)));
        assertEquals(new BigDecimal((short) 7), Converter.convertToBigDecimal(Short.valueOf((short) 7)));
        assertEquals(new BigDecimal((byte) 3), Converter.convertToBigDecimal(Byte.valueOf((byte) 3)));

        // Float and Double – the current implementation converts Float via its exact binary value,
        // so we compare against the string representation produced by Float.toString().
        assertEquals(new BigDecimal(Float.toString(3.14f)),
                     Converter.convertToBigDecimal(Float.valueOf(3.14f)));
        // Double conversion already uses the exact string representation, so the original expectation holds.
        assertEquals(new BigDecimal("2.718281828459045"),
                     Converter.convertToBigDecimal(Double.valueOf(2.718281828459045)));

        // Numeric strings (including leading/trailing whitespace)
        assertEquals(new BigDecimal("1000"), Converter.convertToBigDecimal("1000"));
        assertEquals(new BigDecimal("-250.75"), Converter.convertToBigDecimal("  -250.75  "));

        // Boolean values – true maps to 1, false maps to 0
        assertEquals(BigDecimal.ONE, Converter.convertToBigDecimal(Boolean.TRUE));
        assertEquals(BigDecimal.ZERO, Converter.convertToBigDecimal(Boolean.FALSE));

        // Non‑numeric string should result in null (conversion failure)
        assertNull(Converter.convertToBigDecimal("not a number"));
    }
}
