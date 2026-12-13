package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class MathUtilities_minimum_1_SBTest {

    @Test
    public void testMinimum() {
        // Typical case with mixed positive numbers
        long[] mixed = {5L, 3L, 9L, 1L, 7L};
        assertThat(MathUtilities.minimum(mixed), Matchers.is(1L));

        // Case with negative numbers and zero
        long[] negatives = {0L, -10L, 4L, -3L, 2L};
        assertThat(MathUtilities.minimum(negatives), Matchers.is(-10L));

        // Single-element array should return that element
        long[] single = {42L};
        assertThat(MathUtilities.minimum(single), Matchers.is(42L));

        // All elements equal
        long[] equal = {8L, 8L, 8L, 8L};
        assertThat(MathUtilities.minimum(equal), Matchers.is(8L));

        // Verify that an empty array throws ArrayIndexOutOfBoundsException
        try {
            MathUtilities.minimum(new long[0]);
            fail("Expected ArrayIndexOutOfBoundsException for empty array");
        } catch (ArrayIndexOutOfBoundsException e) {
            // expected
        }
    }
}
