package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class Converter_convert2AtomicLong_37_SBTest {

    @Test
    public void testConvert2AtomicLong() {
        // 1. Null input should yield an AtomicLong with value 0
        AtomicLong resultNull = Converter.convert2AtomicLong(null);
        assertNotNull("Result must not be null", resultNull);
        assertEquals("Null conversion should produce 0", 0L, resultNull.get());

        // 2. Integer input should be converted to the same numeric value
        AtomicLong resultInt = Converter.convert2AtomicLong(Integer.valueOf(42));
        assertNotNull(resultInt);
        assertEquals("Integer conversion failed", 42L, resultInt.get());

        // 3. String input that represents a number should be parsed correctly
        AtomicLong resultString = Converter.convert2AtomicLong("12345");
        assertNotNull(resultString);
        assertEquals("String conversion failed", 12345L, resultString.get());

        // 4. Long input should be passed through unchanged
        AtomicLong resultLong = Converter.convert2AtomicLong(Long.valueOf(9876543210L));
        assertNotNull(resultLong);
        assertEquals("Long conversion failed", 9876543210L, resultLong.get());

        // 5. BigInteger input should be converted to its long value
        AtomicLong resultBigInt = Converter.convert2AtomicLong(new BigInteger("999999999"));
        assertNotNull(resultBigInt);
        assertEquals("BigInteger conversion failed", 999999999L, resultBigInt.get());
    }
}
