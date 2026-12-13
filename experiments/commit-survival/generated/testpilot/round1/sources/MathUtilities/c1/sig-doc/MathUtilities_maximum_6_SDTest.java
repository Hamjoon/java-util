package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;

public class MathUtilities_maximum_6_SDTest {

    @Test
    public void testMaximum() {
        // Typical case: mixed positive, negative and zero values
        BigInteger[] mixed = {
                new BigInteger("5"),
                new BigInteger("-3"),
                new BigInteger("0"),
                new BigInteger("10"),
                new BigInteger("2")
        };
        BigInteger result = MathUtilities.maximum(mixed);
        assertEquals("Maximum of mixed array should be 10", new BigInteger("10"), result);

        // Single‑element array should return that element
        BigInteger[] single = { new BigInteger("-100") };
        assertEquals("Maximum of single‑element array should be the element itself",
                new BigInteger("-100"), MathUtilities.maximum(single));

        // Array containing duplicate maximum values
        BigInteger[] duplicates = {
                new BigInteger("7"),
                new BigInteger("7"),
                new BigInteger("3")
        };
        assertEquals("Maximum should be the duplicated highest value",
                new BigInteger("7"), MathUtilities.maximum(duplicates));

        // Null argument should result in a NullPointerException (as per typical contract)
        try {
            MathUtilities.maximum((BigInteger[]) null);
            fail("Expected NullPointerException when passing null array");
        } catch (NullPointerException expected) {
            // expected – test passes
        }
    }
}
