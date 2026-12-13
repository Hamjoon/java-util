package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import java.math.BigDecimal;
import static org.junit.Assert.*;

public class Converter_convertToBigDecimal_11_SBTest {

    @Test
    public void testConvertToBigDecimal() {
        // null input should return null
        assertNull(Converter.convertToBigDecimal(null));

        // Integer conversion
        BigDecimal intResult = Converter.convertToBigDecimal(Integer.valueOf(123));
        assertEquals(new BigDecimal("123"), intResult);

        // Long conversion
        BigDecimal longResult = Converter.convertToBigDecimal(Long.valueOf(456L));
        assertEquals(new BigDecimal("456"), longResult);

        // String conversion
        BigDecimal strResult = Converter.convertToBigDecimal("78.90");
        assertEquals(new BigDecimal("78.90"), strResult);

        // Double conversion – compare using compareTo to avoid binary‑float rounding differences
        BigDecimal doubleResult = Converter.convertToBigDecimal(Double.valueOf(12.34));
        assertEquals(0, new BigDecimal("12.34").compareTo(doubleResult));

        // Already a BigDecimal – should return the same instance
        BigDecimal original = new BigDecimal("99.99");
        assertSame(original, Converter.convertToBigDecimal(original));
    }
}
