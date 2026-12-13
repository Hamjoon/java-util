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
        // Typical mixed values
        BigInteger[] mixed = {
                new BigInteger("-10"),
                BigInteger.ZERO,
                new BigInteger("5"),
                new BigInteger("100")
        };
        assertEquals(new BigInteger("100"), MathUtilities.maximum(mixed));

        // All negative values
        BigInteger[] negatives = {
                new BigInteger("-200"),
                new BigInteger("-3"),
                new BigInteger("-50")
        };
        assertEquals(new BigInteger("-3"), MathUtilities.maximum(negatives));

        // Single element array
        BigInteger[] single = { new BigInteger("42") };
        assertEquals(new BigInteger("42"), MathUtilities.maximum(single));

        // Array containing duplicate maximum values
        BigInteger[] duplicates = {
                new BigInteger("7"),
                new BigInteger("7"),
                new BigInteger("3")
        };
        assertEquals(new BigInteger("7"), MathUtilities.maximum(duplicates));
    }
}
