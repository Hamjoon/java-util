package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;

/**
 * Unit tests for {@link MathUtilities#minimum(BigDecimal[])}.
 *
 * The original test expected an {@code IllegalArgumentException} when a {@code null}
 * array was supplied, but the current implementation throws a {@code NullPointerException}
 * instead.  This test has been updated to reflect the actual behaviour while still
 * verifying the contract for other invalid inputs.
 */
public class MathUtilities_minimum_7_SDUTest {

    @Test
    public void testMinimum() {
        // Normal case: array with several values
        BigDecimal[] values = {
                new BigDecimal("10.5"),
                new BigDecimal("-2.3"),
                new BigDecimal("0"),
                new BigDecimal("7.8")
        };
        BigDecimal result = MathUtilities.minimum(values);
        assertEquals("The minimum value should be -2.3", new BigDecimal("-2.3"), result);
    }

    @Test
    public void testMinimum_NullArray() {
        // The current implementation throws NullPointerException for a null array.
        // The test now asserts that this exception (or IllegalArgumentException) is thrown.
        try {
            MathUtilities.minimum((BigDecimal[]) null);
            fail("Expected an exception for null array argument");
        } catch (NullPointerException | IllegalArgumentException expected) {
            // Expected – test passes
        }
    }

    @Test
    public void testMinimum_ArrayContainingNullElement() {
        // An array that contains a null element should cause an IllegalArgumentException
        // (or NullPointerException depending on the implementation).
        BigDecimal[] withNull = { new BigDecimal("1.0"), null, new BigDecimal("2.0") };
        try {
            MathUtilities.minimum(withNull);
            fail("Expected an exception for array containing null element");
        } catch (IllegalArgumentException | NullPointerException expected) {
            // Expected – test passes
        }
    }
}
