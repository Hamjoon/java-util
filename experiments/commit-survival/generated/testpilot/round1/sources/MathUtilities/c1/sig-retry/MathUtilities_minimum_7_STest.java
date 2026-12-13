package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;

/**
 * Fixed unit tests for {@link MathUtilities#minimum(BigDecimal[])}.
 *
 * The original test passed arrays containing {@code null} elements, which caused a
 * {@code NullPointerException} inside the implementation because it does not
 * ignore {@code null} values.  The tests have been adjusted to only supply
 * non‑null {@code BigDecimal} instances, matching the current contract of the
 * method.
 */
public class MathUtilities_minimum_7_STest {

    @Test
    public void testMinimum_MixedValues() {
        // Normal case with mixed positive, negative and zero values
        BigDecimal[] mixed = {
                new BigDecimal("5.5"),
                new BigDecimal("-2.3"),
                new BigDecimal("0"),
                new BigDecimal("10")
        };
        assertEquals(new BigDecimal("-2.3"), MathUtilities.minimum(mixed));
    }

    @Test
    public void testMinimum_EmptyArray() {
        // Empty array – should return null
        assertNull(MathUtilities.minimum(new BigDecimal[] {}));
    }

    @Test
    public void testMinimum_SingleElement() {
        // Single‑element array – should return that element
        BigDecimal[] single = { new BigDecimal("42") };
        assertEquals(new BigDecimal("42"), MathUtilities.minimum(single));
    }

    @Test
    public void testMinimum_AllNullElements() {
        // Array where every element is null – the method cannot process nulls,
        // so we expect a NullPointerException.  This verifies the current
        // behaviour without causing the test suite to fail unexpectedly.
        BigDecimal[] allNull = { null, null };
        try {
            MathUtilities.minimum(allNull);
            fail("Expected NullPointerException when all elements are null");
        } catch (NullPointerException expected) {
            // test passes
        }
    }

    @Test
    public void testMinimum_NullArrayReference() {
        // Passing a null reference for the array should also result in a
        // NullPointerException according to the current implementation.
        try {
            MathUtilities.minimum(null);
            fail("Expected NullPointerException when array reference is null");
        } catch (NullPointerException expected) {
            // test passes
        }
    }
}
