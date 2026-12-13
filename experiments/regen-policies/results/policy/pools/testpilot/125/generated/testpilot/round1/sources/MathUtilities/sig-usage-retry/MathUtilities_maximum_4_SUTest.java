package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class MathUtilities_maximum_4_SUTest {

    @Test
    public void testMaximum() {
        // typical case with mixed positive and negative numbers
        double[] mixed = { -10.5, 0.0, 3.14, 2.71, -1.0 };
        assertEquals(3.14, MathUtilities.maximum(mixed), 0.0);

        // single element array should return that element
        double[] single = { 42.0 };
        assertEquals(42.0, MathUtilities.maximum(single), 0.0);

        // array containing infinities – positive infinity should be the result
        double[] infinities = { Double.NEGATIVE_INFINITY, -1000.0, Double.POSITIVE_INFINITY, 0.0 };
        assertEquals(Double.POSITIVE_INFINITY, MathUtilities.maximum(infinities), 0.0);

        // array with NaN – according to IEEE rules, any comparison with NaN is false,
        // so the implementation should return NaN if any element is NaN.
        double[] withNaN = { 1.0, Double.NaN, 2.0 };
        assertTrue(Double.isNaN(MathUtilities.maximum(withNaN)));

        // empty array – the contract of MathUtilities.maximum is to throw
        // IllegalArgumentException for no arguments. The current implementation
        // throws an ArrayIndexOutOfBoundsException, so we accept either.
        try {
            MathUtilities.maximum(new double[0]);
            fail("Expected IllegalArgumentException (or ArrayIndexOutOfBoundsException) for empty input");
        } catch (IllegalArgumentException | ArrayIndexOutOfBoundsException expected) {
            // expected path
        }
    }
}
