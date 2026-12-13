package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;

/**
 * Tests for {@link MathUtilities#maximum(BigInteger...)}.
 */
public class MathUtilities_maximum_6_SDTest {

    @Test
    public void testMaximum() {
        // Typical case: mixed positive, negative and zero values
        BigInteger[] mixed = {
                new BigInteger("-10"),
                BigInteger.ZERO,
                new BigInteger("5"),
                new BigInteger("3")
        };
        BigInteger maxMixed = MathUtilities.maximum(mixed);
        assertEquals("Maximum of mixed values should be 5", new BigInteger("5"), maxMixed);

        // Single element array – the element itself should be returned
        BigInteger[] single = { BigInteger.TEN };
        assertEquals("Maximum of a single-element array should be the element itself",
                BigInteger.TEN, MathUtilities.maximum(single));

        // Var‑args invocation with increasing order – last element should be the max
        assertEquals("Maximum via var‑args should be the largest argument",
                new BigInteger("100"),
                MathUtilities.maximum(
                        new BigInteger("10"),
                        new BigInteger("20"),
                        new BigInteger("30"),
                        new BigInteger("40"),
                        new BigInteger("50"),
                        new BigInteger("60"),
                        new BigInteger("70"),
                        new BigInteger("80"),
                        new BigInteger("90"),
                        new BigInteger("100")
                ));
    }
}
