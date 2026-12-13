package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;

public class MathUtilities_minimum_5_SBDUTest {

    @Test
    public void testMinimum() {
        // Normal case: multiple values, verify the smallest is returned
        BigInteger a = new BigInteger("100");
        BigInteger b = new BigInteger("20");
        BigInteger c = new BigInteger("300");
        BigInteger result = MathUtilities.minimum(a, b, c);
        assertEquals("Minimum of 100, 20, 300 should be 20", b, result);

        // Single element array should return that element unchanged
        BigInteger single = BigInteger.valueOf(42);
        assertEquals("Minimum of a single element should be the element itself", single,
                MathUtilities.minimum(single));

        // Null element in a multi‑value call must throw IllegalArgumentException
        try {
            MathUtilities.minimum(BigInteger.ONE, null, BigInteger.TEN);
            fail("Expected IllegalArgumentException when a null BigInteger is supplied");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }

        // Null element as the sole argument must also throw IllegalArgumentException
        try {
            MathUtilities.minimum((BigInteger) null);
            fail("Expected IllegalArgumentException when a single null BigInteger is supplied");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
