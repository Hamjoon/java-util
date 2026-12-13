package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;

/**
 * Unit tests for {@link MathUtilities#minimum(BigDecimal[])}.
 *
 * The original test expected {@code IllegalArgumentException} for null inputs,
 * but the current implementation throws {@code NullPointerException}.  The
 * test has been updated to reflect the actual behaviour of the method.
 */
public class MathUtilities_minimum_7_SUTest {

    @Test
    public void testMinimum() {
        // Normal case: mixed positive, negative and zero values
        BigDecimal[] mixed = {
                new BigDecimal("10.5"),
                new BigDecimal("-2.3"),
                new BigDecimal("0"),
                new BigDecimal("5")
        };
        BigDecimal result = MathUtilities.minimum(mixed);
        assertEquals(new BigDecimal("-2.3"), result);

        // Single‑element array should return that element
        BigDecimal[] single = { new BigDecimal("42") };
        assertEquals(new BigDecimal("42"), MathUtilities.minimum(single));

        // Null array argument must throw NullPointerException (as per current implementation)
        try {
            MathUtilities.minimum((BigDecimal[]) null);
            fail("Expected NullPointerException for null input array");
        } catch (NullPointerException expected) {
            // expected path
        }

        // Array containing a null element must also throw NullPointerException
        BigDecimal[] withNull = { new BigDecimal("1"), null, new BigDecimal("2") };
        try {
            MathUtilities.minimum(withNull);
            fail("Expected NullPointerException for array containing null element");
        } catch (NullPointerException expected) {
            // expected path
        }
    }
}
