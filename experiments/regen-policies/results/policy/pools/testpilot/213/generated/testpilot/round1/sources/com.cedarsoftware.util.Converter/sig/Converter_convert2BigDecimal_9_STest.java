package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import com.cedarsoftware.util.convert.CommonValues;
import com.cedarsoftware.util.convert.Convert;
import com.cedarsoftware.util.convert.DefaultConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.math.BigDecimal;

/**
 * Tests for {@link Converter#convert2BigDecimal(Object)}.
 */
public class Converter_convert2BigDecimal_9_STest {

    @Test
    public void testConvert2BigDecimal() {
        // null input should return null
        assertNull("null should convert to null", Converter.convert2BigDecimal(null));

        // Already a BigDecimal should be returned unchanged (or equal)
        BigDecimal bd = new BigDecimal("987.654");
        assertSame("BigDecimal instance should be returned as‑is", bd, Converter.convert2BigDecimal(bd));

        // Integer conversion
        Integer intVal = 42;
        BigDecimal expectedInt = new BigDecimal("42");
        assertEquals("Integer should convert to equivalent BigDecimal",
                expectedInt, Converter.convert2BigDecimal(intVal));

        // Long conversion
        Long longVal = 1234567890123L;
        BigDecimal expectedLong = new BigDecimal("1234567890123");
        assertEquals("Long should convert to equivalent BigDecimal",
                expectedLong, Converter.convert2BigDecimal(longVal));

        // Double conversion – note that the conversion uses the string representation
        Double doubleVal = 3.14;
        BigDecimal expectedDouble = new BigDecimal("3.14");
        assertEquals("Double should convert to equivalent BigDecimal",
                expectedDouble, Converter.convert2BigDecimal(doubleVal));

        // String conversion (plain numeric)
        String numericString = "  555.777  ";
        BigDecimal expectedString = new BigDecimal("555.777");
        assertEquals("Numeric String should convert to equivalent BigDecimal (trimmed)",
                expectedString, Converter.convert2BigDecimal(numericString));

        // String conversion (non‑numeric) – should return null rather than throwing
        String nonNumeric = "not a number";
        assertNull("Non‑numeric String should convert to null",
                Converter.convert2BigDecimal(nonNumeric));

        // Boolean conversion – defined by the library to be 1 for true, 0 for false
        assertEquals("Boolean true should become 1",
                BigDecimal.ONE, Converter.convert2BigDecimal(Boolean.TRUE));
        assertEquals("Boolean false should become 0",
                BigDecimal.ZERO, Converter.convert2BigDecimal(Boolean.FALSE));

        // An unsupported type (e.g., an Object) should result in null
        Object unsupported = new Object();
        assertNull("Unsupported type should convert to null",
                Converter.convert2BigDecimal(unsupported));
    }
}
