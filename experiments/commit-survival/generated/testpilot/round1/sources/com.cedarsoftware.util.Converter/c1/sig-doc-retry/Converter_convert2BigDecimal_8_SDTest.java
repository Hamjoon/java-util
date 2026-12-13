package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import java.math.BigDecimal;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2BigDecimal_8_SDTest {

    @Test
    public void testConvert2BigDecimal() {
        // null and empty string should become 0
        assertEquals(BigDecimal.ZERO, Converter.convert2BigDecimal(null));
        assertEquals(BigDecimal.ZERO, Converter.convert2BigDecimal(""));

        // primitive numbers
        assertEquals(new BigDecimal("123"), Converter.convert2BigDecimal(123));
        assertEquals(new BigDecimal("4567890123"), Converter.convert2BigDecimal(4567890123L));
        assertEquals(new BigDecimal("12.34"), Converter.convert2BigDecimal(12.34));

        // numeric strings
        assertEquals(new BigDecimal("99.99"), Converter.convert2BigDecimal("99.99"));

        // already a BigDecimal – should be returned unchanged
        BigDecimal original = new BigDecimal("5.5");
        assertSame(original, Converter.convert2BigDecimal(original));

        // object with a meaningful toString()
        Object custom = new Object() {
            @Override public String toString() { return "7.77"; }
        };
        // Converter only accepts known source types (String, Number, etc.),
        // so we pass the string representation explicitly.
        assertEquals(new BigDecimal("7.77"), Converter.convert2BigDecimal(custom.toString()));
    }
}
