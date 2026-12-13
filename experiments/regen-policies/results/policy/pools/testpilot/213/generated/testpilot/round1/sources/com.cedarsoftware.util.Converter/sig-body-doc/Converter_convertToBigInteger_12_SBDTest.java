package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import java.math.BigInteger;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToBigInteger_12_SBDTest {

    @Test
    public void testConvertToBigInteger() {
        // null input should return null
        assertNull("null input must return null", Converter.convertToBigInteger(null));

        // empty string should be interpreted as zero
        assertEquals("empty string must return BigInteger.ZERO",
                BigInteger.ZERO, Converter.convertToBigInteger(""));

        // numeric string conversion
        String bigNumberStr = "123456789012345678901234567890";
        assertEquals("numeric string conversion failed",
                new BigInteger(bigNumberStr), Converter.convertToBigInteger(bigNumberStr));

        // Integer conversion
        Integer intVal = 42;
        assertEquals("Integer conversion failed",
                BigInteger.valueOf(intVal), Converter.convertToBigInteger(intVal));

        // Long conversion
        Long longVal = 9_223_372_036_854_775_807L; // Long.MAX_VALUE
        assertEquals("Long conversion failed",
                BigInteger.valueOf(longVal), Converter.convertToBigInteger(longVal));

        // BigInteger input should be returned unchanged (equal value)
        BigInteger original = new BigInteger("999999999999999999999");
        assertEquals("BigInteger input should be returned unchanged",
                original, Converter.convertToBigInteger(original));
    }
}
