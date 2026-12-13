package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;

/**
 * Tests for {@link Converter#convert2BigInteger(Object)}.
 */
public class Converter_convert2BigInteger_11_SBDTest {

    @Test
    public void testConvert2BigInteger() {
        // null should be converted to BigInteger.ZERO
        assertEquals(BigInteger.ZERO, Converter.convert2BigInteger(null));

        // empty string should be converted to BigInteger.ZERO
        assertEquals(BigInteger.ZERO, Converter.convert2BigInteger(""));

        // numeric string should be parsed correctly
        String bigNumberStr = "123456789012345678901234567890";
        BigInteger expectedFromString = new BigInteger(bigNumberStr);
        assertEquals(expectedFromString, Converter.convert2BigInteger(bigNumberStr));

        // Integer should be converted correctly
        Integer intVal = 42;
        assertEquals(BigInteger.valueOf(intVal), Converter.convert2BigInteger(intVal));

        // Long should be converted correctly
        Long longVal = 9_223_372_036_854_775_807L; // Long.MAX_VALUE
        assertEquals(BigInteger.valueOf(longVal), Converter.convert2BigInteger(longVal));

        // BigInteger should be returned unchanged (or at least equal)
        BigInteger original = new BigInteger("-98765432109876543210");
        assertEquals(original, Converter.convert2BigInteger(original));
    }
}
