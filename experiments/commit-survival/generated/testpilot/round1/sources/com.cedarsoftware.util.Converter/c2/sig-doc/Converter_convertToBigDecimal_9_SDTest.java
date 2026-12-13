package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import java.math.BigDecimal;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToBigDecimal_9_SDTest {

    @Test
    public void testConvertToBigDecimal() {
        // null input should return null
        assertNull(Converter.convertToBigDecimal(null));

        // empty string should be treated as zero
        assertEquals(BigDecimal.ZERO, Converter.convertToBigDecimal(""));

        // numeric string
        BigDecimal fromString = Converter.convertToBigDecimal("123.45");
        assertEquals(new BigDecimal("123.45"), fromString);

        // integer
        BigDecimal fromInt = Converter.convertToBigDecimal(Integer.valueOf(10));
        assertEquals(BigDecimal.valueOf(10), fromInt);

        // long
        BigDecimal fromLong = Converter.convertToBigDecimal(Long.valueOf(5L));
        assertEquals(BigDecimal.valueOf(5), fromLong);

        // double (use compareTo to avoid scale differences)
        BigDecimal fromDouble = Converter.convertToBigDecimal(Double.valueOf(2.5));
        assertEquals(0, fromDouble.compareTo(BigDecimal.valueOf(2.5)));

        // already a BigDecimal – should return an equal value (may be same instance or equal)
        BigDecimal original = new BigDecimal("99.99");
        BigDecimal fromBigDecimal = Converter.convertToBigDecimal(original);
        assertEquals(0, original.compareTo(fromBigDecimal));
    }
}
