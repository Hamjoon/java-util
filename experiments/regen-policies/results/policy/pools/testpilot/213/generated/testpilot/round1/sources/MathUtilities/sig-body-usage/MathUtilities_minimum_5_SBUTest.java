package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;

public class MathUtilities_minimum_5_SBUTest {

    @Test
    public void testMinimum() {
        // single non‑null value should be returned unchanged
        BigInteger one = BigInteger.ONE;
        assertEquals("Minimum of a single element should be the element itself",
                     one, MathUtilities.minimum(one));

        // multiple values – verify the smallest is returned
        BigInteger ten = BigInteger.TEN;
        BigInteger five = BigInteger.valueOf(5);
        BigInteger minusTwo = BigInteger.valueOf(-2);
        assertEquals("Minimum of several elements should be the smallest",
                     minusTwo, MathUtilities.minimum(ten, five, minusTwo, one));

        // null element inside var‑args should cause IllegalArgumentException
        try {
            MathUtilities.minimum(one, null, ten);
            fail("Expected IllegalArgumentException when a null BigInteger is supplied");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }

        // a single null argument should also cause IllegalArgumentException
        try {
            MathUtilities.minimum((BigInteger) null);
            fail("Expected IllegalArgumentException when a single null BigInteger is supplied");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
