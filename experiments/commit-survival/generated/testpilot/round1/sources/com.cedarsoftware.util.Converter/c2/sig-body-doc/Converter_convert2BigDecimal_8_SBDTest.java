package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import java.math.BigDecimal;
import static org.junit.Assert.*;

public class Converter_convert2BigDecimal_8_SBDTest {

    @Test
    public void testConvert2BigDecimal() {
        // null should be converted to BigDecimal.ZERO
        assertEquals(BigDecimal.ZERO, Converter.convert2BigDecimal(null));

        // empty string should be converted to BigDecimal.ZERO
        assertEquals(BigDecimal.ZERO, Converter.convert2BigDecimal(""));

        // numeric string
        BigDecimal fromString = Converter.convert2BigDecimal("123.45");
        assertEquals(new BigDecimal("123.45"), fromString);

        // integer value
        BigDecimal fromInt = Converter.convert2BigDecimal(10);
        assertEquals(BigDecimal.valueOf(10), fromInt);

        // double value
        BigDecimal fromDouble = Converter.convert2BigDecimal(1.23);
        assertEquals(BigDecimal.valueOf(1.23), fromDouble);

        // already a BigDecimal
        BigDecimal original = new BigDecimal("999.99");
        BigDecimal fromBigDecimal = Converter.convert2BigDecimal(original);
        // should return the same value (scale may differ but value must be equal)
        assertEquals(0, original.compareTo(fromBigDecimal));
    }
}
