package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class MathUtilities_maximum_4_SBTest {

    @Test
    public void testMaximum() {
        // Typical mixed values
        double[] mixed = {1.2, 3.4, -5.6, 2.2};
        double maxMixed = MathUtilities.maximum(mixed);
        assertEquals(3.4, maxMixed, 0.0);

        // Single element array
        double[] single = {42.0};
        assertEquals(42.0, MathUtilities.maximum(single), 0.0);

        // All negative values
        double[] negatives = {-10.0, -3.5, -7.2};
        assertEquals(-3.5, MathUtilities.maximum(negatives), 0.0);

        // Duplicate maximum values
        double[] duplicateMax = {5.0, 5.0, 2.0};
        assertEquals(5.0, MathUtilities.maximum(duplicateMax), 0.0);

        // Empty array should throw an ArrayIndexOutOfBoundsException
        try {
            MathUtilities.maximum(new double[0]);
            fail("Expected ArrayIndexOutOfBoundsException for empty array");
        } catch (ArrayIndexOutOfBoundsException e) {
            // Expected exception
        }
    }
}
