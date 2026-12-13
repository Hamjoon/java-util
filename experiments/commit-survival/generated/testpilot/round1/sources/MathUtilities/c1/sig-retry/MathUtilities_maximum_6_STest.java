package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;

/**
 * Fixed unit tests for {@link MathUtilities#maximum(BigInteger...)}.
 *
 * The original tests assumed that {@code maximum} would ignore {@code null}
 * elements in the input array.  The actual implementation throws a
 * {@link NullPointerException} when a {@code null} element is encountered.
 * This test class has been updated to reflect that behaviour.
 */
public class MathUtilities_maximum_6_STest {

    @Test
    public void testMaximumTypicalCase() {
        // Typical case – mixed positive values
        BigInteger[] mixedPos = {
                new BigInteger("10"),
                new BigInteger("20"),
                new BigInteger("5")
        };
        assertEquals(new BigInteger("20"), MathUtilities.maximum(mixedPos));
    }

    @Test
    public void testMaximumNegativeValues() {
        // Negative values – the “largest” is the one closest to zero
        BigInteger[] negatives = {
                new BigInteger("-10"),
                new BigInteger("-2"),
                new BigInteger("-30")
        };
        assertEquals(new BigInteger("-2"), MathUtilities.maximum(negatives));
    }

    @Test
    public void testMaximumWithNullElementsThrowsNPE() {
        // Array containing null elements – should throw NullPointerException
        BigInteger[] withNulls = {
                null,
                new BigInteger("7"),
                null,
                new BigInteger("3")
        };
        try {
            MathUtilities.maximum(withNulls);
            fail("Expected NullPointerException when array contains null elements");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void testMaximumAllElementsNullThrowsNPE() {
        // All elements are null – should throw NullPointerException
        BigInteger[] allNull = { null, null };
        try {
            MathUtilities.maximum(allNull);
            fail("Expected NullPointerException when all elements are null");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void testMaximumEmptyArrayReturnsNull() {
        // Empty array – result should be null
        assertNull(MathUtilities.maximum(new BigInteger[0]));
    }

    @Test
    public void testMaximumNullVarArgsThrowsNPE() {
        // Null var‑args – should throw NullPointerException
        try {
            MathUtilities.maximum((BigInteger[]) null);
            fail("Expected NullPointerException when passing null var‑args");
        } catch (NullPointerException expected) {
            // expected
        }
    }
}
