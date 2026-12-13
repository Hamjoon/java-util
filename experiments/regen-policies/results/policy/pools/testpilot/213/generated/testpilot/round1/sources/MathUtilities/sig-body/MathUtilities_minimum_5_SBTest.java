package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;

public class MathUtilities_minimum_5_SBTest {

    @Test
    public void testMinimum() {
        // Normal case: multiple positive numbers
        BigInteger[] values = {
                new BigInteger("12345678901234567890"),
                new BigInteger("-98765432109876543210"),
                new BigInteger("0"),
                new BigInteger("55555555555555555555")
        };
        BigInteger result = MathUtilities.minimum(values);
        assertEquals(new BigInteger("-98765432109876543210"), result);

        // Single element case
        BigInteger[] single = { new BigInteger("42") };
        assertEquals(new BigInteger("42"), MathUtilities.minimum(single));

        // All equal values
        BigInteger[] equal = {
                new BigInteger("100"),
                new BigInteger("100"),
                new BigInteger("100")
        };
        assertEquals(new BigInteger("100"), MathUtilities.minimum(equal));

        // Null entry should throw IllegalArgumentException
        BigInteger[] withNull = {
                new BigInteger("10"),
                null,
                new BigInteger("20")
        };
        try {
            MathUtilities.minimum(withNull);
            fail("Expected IllegalArgumentException for null entry");
        } catch (IllegalArgumentException e) {
            assertEquals("Cannot passed null BigInteger entry to minimum()", e.getMessage());
        }

        // Single null entry should also throw IllegalArgumentException
        BigInteger[] singleNull = { null };
        try {
            MathUtilities.minimum(singleNull);
            fail("Expected IllegalArgumentException for single null entry");
        } catch (IllegalArgumentException e) {
            assertEquals("Cannot passed null BigInteger entry to minimum()", e.getMessage());
        }
    }
}
