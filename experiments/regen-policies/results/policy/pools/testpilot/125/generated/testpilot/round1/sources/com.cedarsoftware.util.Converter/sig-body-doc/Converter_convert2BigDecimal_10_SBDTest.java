package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;

public class Converter_convert2BigDecimal_10_SBDTest {

    @Test
    public void testConvert2BigDecimal() {
        // null should return BigDecimal.ZERO
        BigDecimal fromNull = Converter.convert2BigDecimal(null);
        assertEquals("Null input should yield ZERO", BigDecimal.ZERO, fromNull);

        // empty string should also return BigDecimal.ZERO
        BigDecimal fromEmpty = Converter.convert2BigDecimal("");
        assertEquals("Empty string should yield ZERO", BigDecimal.ZERO, fromEmpty);

        // Integer input
        BigDecimal fromInt = Converter.convert2BigDecimal(123);
        assertEquals("Integer 123 should be converted correctly",
                BigDecimal.valueOf(123), fromInt);

        // Long input
        BigDecimal fromLong = Converter.convert2BigDecimal(9876543210L);
        assertEquals("Long value should be converted correctly",
                BigDecimal.valueOf(9876543210L), fromLong);

        // Double input (use string constructor to avoid binary rounding issues)
        BigDecimal expectedDouble = new BigDecimal("12.34");
        BigDecimal fromDouble = Converter.convert2BigDecimal(12.34);
        assertEquals("Double 12.34 should be converted correctly",
                0, expectedDouble.compareTo(fromDouble));

        // String numeric input
        BigDecimal fromString = Converter.convert2BigDecimal("56.78");
        assertEquals("String \"56.78\" should be converted correctly",
                new BigDecimal("56.78"), fromString);

        // Already a BigDecimal instance should be returned unchanged (equal)
        BigDecimal original = new BigDecimal("99.99");
        BigDecimal fromBigDecimal = Converter.convert2BigDecimal(original);
        assertEquals("Passing a BigDecimal should return an equal value",
                original, fromBigDecimal);
    }
}
