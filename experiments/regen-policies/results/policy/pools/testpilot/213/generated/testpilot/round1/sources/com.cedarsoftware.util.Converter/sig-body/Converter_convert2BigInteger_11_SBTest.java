package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import com.cedarsoftware.util.convert.CommonValues;
import com.cedarsoftware.util.convert.Convert;
import com.cedarsoftware.util.convert.DefaultConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;

/**
 * Tests for {@link Converter#convert2BigInteger(Object)}.
 * The test verifies both the null‑handling shortcut and the normal conversion
 * path for a few representative source types.
 */
public class Converter_convert2BigInteger_11_SBTest {

    @Test
    public void testConvert2BigInteger() {
        // 1. Null input should return BigInteger.ZERO (the shortcut path)
        assertEquals("Null input must yield ZERO", BigInteger.ZERO, Converter.convert2BigInteger(null));

        // 2. Integer input should be converted to a BigInteger with the same value
        Integer intValue = 42;
        BigInteger expectedFromInt = BigInteger.valueOf(intValue);
        assertEquals("Integer should be converted to matching BigInteger",
                expectedFromInt, Converter.convert2BigInteger(intValue));

        // 3. String input that represents a number should be converted correctly
        String numericString = "12345678901234567890";
        BigInteger expectedFromString = new BigInteger(numericString);
        assertEquals("Numeric String should be converted to matching BigInteger",
                expectedFromString, Converter.convert2BigInteger(numericString));

        // 4. A floating‑point number should be converted by truncating the fractional part
        Double doubleValue = 99.99;
        BigInteger expectedFromDouble = BigInteger.valueOf(doubleValue.longValue());
        assertEquals("Double should be converted to BigInteger via long truncation",
                expectedFromDouble, Converter.convert2BigInteger(doubleValue));
    }
}
