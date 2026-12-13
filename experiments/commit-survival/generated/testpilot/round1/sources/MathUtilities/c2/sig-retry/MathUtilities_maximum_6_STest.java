package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;

/**
 * Tests for {@link MathUtilities#maximum(BigInteger...)}.
 */
public class MathUtilities_maximum_6_STest {

    @Test
    public void testMaximum() {
        // Typical case – mixed positive values
        BigInteger[] normal = {
                new BigInteger("10"),
                new BigInteger("5"),
                new BigInteger("20")
        };
        assertEquals(new BigInteger("20"), MathUtilities.maximum(normal));

        // Edge case – null array should throw NullPointerException
        try {
            MathUtilities.maximum((BigInteger[]) null);
            fail("Expected NullPointerException for null array");
        } catch (NullPointerException ignored) {
            // expected
        }

        // Edge case – empty array should return null
        assertNull(MathUtilities.maximum(new BigInteger[0]));

        // Mixed null elements – nulls are ignored, max of remaining values is returned
        BigInteger[] withNulls = {
                new BigInteger("-5"),
                null,
                new BigInteger("0")
        };
        assertEquals(BigInteger.ZERO, MathUtilities.maximum(withNulls));

        // All elements null – should return null
        BigInteger[] allNull = { null, null };
        assertNull(MathUtilities.maximum(allNull));
    }
}
