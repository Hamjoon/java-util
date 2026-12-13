package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;

public class MathUtilities_maximum_6_STest {

    @Test
    public void testMaximum() {
        // Typical case – mixed positive values
        BigInteger[] mixedPos = {
                new BigInteger("10"),
                new BigInteger("20"),
                new BigInteger("5")
        };
        assertEquals(new BigInteger("20"), MathUtilities.maximum(mixedPos));

        // Negative values – the “largest” is the one closest to zero
        BigInteger[] negatives = {
                new BigInteger("-10"),
                new BigInteger("-2"),
                new BigInteger("-30")
        };
        assertEquals(new BigInteger("-2"), MathUtilities.maximum(negatives));

        // Array containing null elements – nulls should be ignored
        BigInteger[] withNulls = {
                null,
                new BigInteger("7"),
                null,
                new BigInteger("3")
        };
        assertEquals(new BigInteger("7"), MathUtilities.maximum(withNulls));

        // All elements are null – result should be null
        BigInteger[] allNull = { null, null };
        assertNull(MathUtilities.maximum(allNull));

        // Empty array – result should be null
        assertNull(MathUtilities.maximum(new BigInteger[0]));

        // Null var‑args – should throw NullPointerException
        try {
            MathUtilities.maximum((BigInteger[]) null);
            fail("Expected NullPointerException when passing null var‑args");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
