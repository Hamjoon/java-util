package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class MathUtilities_minimum_3_STest {

    @Test
    public void testMinimum() {
        // Normal case with mixed positive and negative numbers
        double[] mixed = {3.5, -2.1, 0.0, 7.8};
        assertEquals(-2.1, MathUtilities.minimum(mixed), 0.0);

        // Single‑element array should return that element
        double[] single = {5.0};
        assertEquals(5.0, MathUtilities.minimum(single), 0.0);

        // Array with duplicate minimum values
        double[] duplicateMin = {2.0, 2.0, 3.0};
        assertEquals(2.0, MathUtilities.minimum(duplicateMin), 0.0);

        // Passing a null array should result in a NullPointerException
        try {
            MathUtilities.minimum((double[]) null);
            fail("Expected NullPointerException when passing null array");
        } catch (NullPointerException expected) {
            // Expected exception – test passes
        }
    }
}
