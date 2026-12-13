package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import java.math.BigDecimal;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2BigDecimal_10_SDTest {

    @Test
    public void testConvert2BigDecimal() {
        // null and empty string should yield BigDecimal.ZERO
        assertEquals(BigDecimal.ZERO, Converter.convert2BigDecimal(null));
        assertEquals(BigDecimal.ZERO, Converter.convert2BigDecimal(""));

        // Integer conversion
        assertEquals(0, new BigDecimal("123").compareTo(Converter.convert2BigDecimal(123)));

        // Long conversion
        assertEquals(0, new BigDecimal("1234567890123").compareTo(Converter.convert2BigDecimal(1234567890123L)));

        // Double conversion – compare using compareTo to ignore scale differences
        assertEquals(0, new BigDecimal("12.34").compareTo(Converter.convert2BigDecimal(12.34)));

        // Numeric String conversion
        assertEquals(0, new BigDecimal("56.78").compareTo(Converter.convert2BigDecimal("56.78")));

        // Direct BigDecimal input – value must be unchanged
        BigDecimal original = new BigDecimal("9.99");
        assertEquals(0, original.compareTo(Converter.convert2BigDecimal(original)));

        // Object with a numeric toString()
        Object numericStringObj = new Object() {
            @Override public String toString() { return "100.01"; }
        };
        assertEquals(0, new BigDecimal("100.01").compareTo(Converter.convert2BigDecimal(numericStringObj)));
    }
}
