package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;

public class MathUtilities_minimum_5_SDUTest {

    @Test
    public void testMinimum() {
        // Normal case: multiple values
        BigInteger[] many = {
                new BigInteger("10"),
                new BigInteger("5"),
                new BigInteger("20")
        };
        assertEquals(new BigInteger("5"), MathUtilities.minimum(many));

        // Single element array should return that element
        assertEquals(BigInteger.ZERO, MathUtilities.minimum(BigInteger.ZERO));

        // Null element inside the array must cause IllegalArgumentException
        try {
            MathUtilities.minimum(new BigInteger[]{BigInteger.ONE, null, new BigInteger("2")});
            fail("Expected IllegalArgumentException when array contains null");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }

        // Passing a null array (i.e., varargs null) must also cause IllegalArgumentException
        try {
            MathUtilities.minimum((BigInteger[]) null);
            fail("Expected IllegalArgumentException when the array itself is null");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
