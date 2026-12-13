package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;

/**
 * Tests for {@link MathUtilities#minimum(BigInteger...)}.
 */
public class MathUtilities_minimum_5_STest {

    @Test
    public void testMinimum() {
        // Test with a mixture of positive, zero, and negative values
        BigInteger[] mixedValues = new BigInteger[] {
                new BigInteger("12345678901234567890"),
                BigInteger.ZERO,
                new BigInteger("-9999999999999999999"),
                new BigInteger("42")
        };
        BigInteger expectedMixedMin = new BigInteger("-9999999999999999999");
        assertEquals("Minimum of mixed values should be the most negative number",
                expectedMixedMin, MathUtilities.minimum(mixedValues));

        // Test with a single element array – the result should be that element itself
        BigInteger[] singleValue = new BigInteger[] { new BigInteger("7777777777777777777") };
        assertEquals("Minimum of a single-element array should be that element",
                singleValue[0], MathUtilities.minimum(singleValue));

        // Test with duplicate minimum values – the method should still return the correct minimum
        BigInteger[] duplicateMins = new BigInteger[] {
                new BigInteger("-100"),
                new BigInteger("-100"),
                new BigInteger("0"),
                new BigInteger("100")
        };
        assertEquals("Minimum with duplicate minima should be the duplicated value",
                new BigInteger("-100"), MathUtilities.minimum(duplicateMins));
    }
}
