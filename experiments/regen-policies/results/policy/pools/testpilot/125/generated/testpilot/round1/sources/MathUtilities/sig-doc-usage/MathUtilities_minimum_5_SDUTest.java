package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;

public class MathUtilities_minimum_5_SDUTest {

    @Test
    public void testMinimum() {
        // Normal case – verify the smallest value is returned
        BigInteger[] values = {
                new BigInteger("10"),
                new BigInteger("5"),
                new BigInteger("20")
        };
        BigInteger min = MathUtilities.minimum(values);
        assertEquals(new BigInteger("5"), min);

        // Null element inside the array should cause IllegalArgumentException
        try {
            MathUtilities.minimum(new BigInteger[]{BigInteger.ONE, null, new BigInteger("2")});
            fail("Expected IllegalArgumentException when array contains null");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }

        // Passing a single null (i.e., a null var‑args array) should also cause IllegalArgumentException
        try {
            MathUtilities.minimum((BigInteger) null);
            fail("Expected IllegalArgumentException when argument itself is null");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
