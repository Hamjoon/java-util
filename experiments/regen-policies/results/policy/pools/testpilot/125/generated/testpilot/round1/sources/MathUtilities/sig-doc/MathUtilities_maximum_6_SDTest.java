package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;

public class MathUtilities_maximum_6_SDTest {

    @Test
    public void testMaximum() {
        // Mixed positive, zero and negative values
        BigInteger[] mixed = {
                new BigInteger("-5"),
                BigInteger.ZERO,
                new BigInteger("10"),
                new BigInteger("3")
        };
        BigInteger mixedResult = MathUtilities.maximum(mixed);
        assertEquals(new BigInteger("10"), mixedResult);

        // All negative values – the “largest” is the one closest to zero
        BigInteger[] allNegatives = {
                new BigInteger("-10"),
                new BigInteger("-2"),
                new BigInteger("-30")
        };
        BigInteger negativesResult = MathUtilities.maximum(allNegatives);
        assertEquals(new BigInteger("-2"), negativesResult);

        // Single‑element array – should return the element itself
        BigInteger single = new BigInteger("42");
        BigInteger singleResult = MathUtilities.maximum(single);
        assertEquals(single, singleResult);
    }
}
