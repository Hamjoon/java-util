package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.math.BigInteger;

import static org.junit.Assert.*;

public class Converter_convert2BigInteger_10_SBDTest {

    @Test
    public void testConvert2BigInteger() {
        // null should become BigInteger.ZERO
        assertEquals(BigInteger.ZERO, Converter.convert2BigInteger(null));

        // empty string should become BigInteger.ZERO
        assertEquals(BigInteger.ZERO, Converter.convert2BigInteger(""));

        // numeric string should be parsed correctly
        assertEquals(new BigInteger("12345"), Converter.convert2BigInteger("12345"));

        // Integer instance should be converted correctly
        assertEquals(BigInteger.valueOf(42), Converter.convert2BigInteger(Integer.valueOf(42)));

        // Long instance should be converted correctly
        assertEquals(BigInteger.valueOf(1234567890123L), Converter.convert2BigInteger(Long.valueOf(1234567890123L)));

        // Double that represents a whole number should be converted to that integer value
        assertEquals(BigInteger.valueOf(12), Converter.convert2BigInteger(Double.valueOf(12.0)));

        // Passing a BigInteger should return an equal BigInteger (not necessarily the same instance)
        BigInteger original = new BigInteger("999");
        assertEquals(original, Converter.convert2BigInteger(original));
    }
}
