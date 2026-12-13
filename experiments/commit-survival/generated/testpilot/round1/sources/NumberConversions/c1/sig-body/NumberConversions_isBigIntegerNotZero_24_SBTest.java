package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;

public class NumberConversions_isBigIntegerNotZero_24_SBTest {

    @Test
    public void testIsBigIntegerNotZero() {
        // Zero should return false
        BigInteger zero = BigInteger.ZERO;
        assertFalse(NumberConversions.isBigIntegerNotZero(zero, null));

        // Positive non‑zero should return true
        BigInteger positive = BigInteger.ONE;
        assertTrue(NumberConversions.isBigIntegerNotZero(positive, null));

        // Negative non‑zero should also return true
        BigInteger negative = BigInteger.valueOf(-5);
        assertTrue(NumberConversions.isBigIntegerNotZero(negative, null));

        // Passing a non‑BigInteger should throw ClassCastException
        try {
            NumberConversions.isBigIntegerNotZero(Integer.valueOf(5), null);
            fail("Expected ClassCastException when input is not a BigInteger");
        } catch (ClassCastException expected) {
            // expected exception
        }
    }
}
