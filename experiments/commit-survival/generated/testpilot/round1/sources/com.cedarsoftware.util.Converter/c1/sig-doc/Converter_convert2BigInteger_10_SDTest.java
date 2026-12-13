package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import java.math.BigInteger;
import static org.junit.Assert.*;

public class Converter_convert2BigInteger_10_SDTest {

    @Test
    public void testConvert2BigInteger() {
        // null and empty string should yield BigInteger.ZERO
        assertEquals(BigInteger.ZERO, Converter.convert2BigInteger(null));
        assertEquals(BigInteger.ZERO, Converter.convert2BigInteger(""));

        // String containing a valid integer representation
        String bigNumberString = "12345678901234567890";
        assertEquals(new BigInteger(bigNumberString), Converter.convert2BigInteger(bigNumberString));

        // Primitive wrapper numbers
        assertEquals(BigInteger.valueOf(42), Converter.convert2BigInteger(Integer.valueOf(42)));
        assertEquals(BigInteger.valueOf(1234567890123L), Converter.convert2BigInteger(Long.valueOf(1234567890123L)));

        // Already a BigInteger – should be returned unchanged
        BigInteger original = new BigInteger("999999999999999999999");
        assertEquals(original, Converter.convert2BigInteger(original));
    }
}
