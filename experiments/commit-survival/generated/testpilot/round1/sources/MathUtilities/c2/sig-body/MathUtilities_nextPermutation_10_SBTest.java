package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class MathUtilities_nextPermutation_10_SBTest {

    @Test
    public void testNextPermutation() {
        // Start with the first lexicographic permutation of three elements.
        List<Integer> list = new ArrayList<>(Arrays.asList(1, 2, 3));

        // The first call should succeed and produce the next permutation.
        assertTrue(MathUtilities.nextPermutation(list));
        assertEquals(Arrays.asList(1, 3, 2), list);

        // Continue calling until no further permutations exist.
        int trueCount = 0;
        while (MathUtilities.nextPermutation(list)) {
            trueCount++;
        }

        // For three distinct elements there are 6 permutations total.
        // We have already observed 1 true result above, so the loop should
        // see the remaining 4 true results before the final false.
        assertEquals(4, trueCount);

        // After the loop the list must be the last (descending) permutation.
        assertEquals(Arrays.asList(3, 2, 1), list);

        // No further permutation should be possible.
        assertFalse(MathUtilities.nextPermutation(list));
    }
}
