package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;

public class MathUtilities_maximum_6_SBTest {

    @Test
    public void testMaximum() {
        // Normal case: multiple positive values
        BigInteger[] values = new BigInteger[] {
                new BigInteger("1"),
                new BigInteger("5"),
                new BigInteger("3")
        };
        BigInteger result = MathUtilities.maximum(values);
        assertEquals("Maximum of [1,5,3] should be 5", new BigInteger("5"), result);

        // Single element case
        BigInteger single = new BigInteger("42");
        assertEquals("Maximum of single-element array should be the element itself",
                single, MathUtilities.maximum(new BigInteger[]{single}));

        // Null entry should cause IllegalArgumentException
        try {
            MathUtilities.maximum(new BigInteger[]{new BigInteger("10"), null, new BigInteger("20")});
            fail("Expected IllegalArgumentException when a null entry is present");
        } catch (IllegalArgumentException e) {
            assertEquals("Cannot passed null BigInteger entry to maximum()", e.getMessage());
        }

        // Single null entry should also cause IllegalArgumentException
        try {
            MathUtilities.maximum(new BigInteger[]{null});
            fail("Expected IllegalArgumentException when the only entry is null");
        } catch (IllegalArgumentException e) {
            assertEquals("Cannot passed null BigInteger entry to maximum()", e.getMessage());
        }
    }
}
