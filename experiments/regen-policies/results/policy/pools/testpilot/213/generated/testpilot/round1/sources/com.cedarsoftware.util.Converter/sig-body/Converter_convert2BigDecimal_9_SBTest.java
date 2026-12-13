package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.math.BigDecimal;

import static org.junit.Assert.*;

public class Converter_convert2BigDecimal_9_SBTest {

    @Test
    public void testConvert2BigDecimal() {
        // null input should return BigDecimal.ZERO
        assertEquals("Null should convert to ZERO", BigDecimal.ZERO, Converter.convert2BigDecimal(null));

        // Integer conversion
        Integer intValue = 42;
        BigDecimal expectedInt = BigDecimal.valueOf(intValue);
        assertEquals("Integer conversion failed", expectedInt, Converter.convert2BigDecimal(intValue));

        // Long conversion
        Long longValue = 123456789L;
        BigDecimal expectedLong = BigDecimal.valueOf(longValue);
        assertEquals("Long conversion failed", expectedLong, Converter.convert2BigDecimal(longValue));

        // String conversion (valid numeric string)
        String numericString = "9876.54321";
        BigDecimal expectedString = new BigDecimal(numericString);
        assertEquals("String conversion failed", expectedString, Converter.convert2BigDecimal(numericString));

        // Double conversion (note: double may introduce rounding, use valueOf for exact representation)
        Double doubleValue = 3.14159;
        BigDecimal expectedDouble = BigDecimal.valueOf(doubleValue);
        assertEquals("Double conversion failed", expectedDouble, Converter.convert2BigDecimal(doubleValue));
    }
}
