package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;

public class MathUtilities_nextPermutation_10_SDTest {

    @Test
    public void testNextPermutation() {
        // Starting permutation
        List<Integer> list = new ArrayList<>(Arrays.asList(1, 2, 3));

        // Expected successive permutations in lexicographic order
        int[][] expected = {
                {1, 3, 2},
                {2, 1, 3},
                {2, 3, 1},
                {3, 1, 2},
                {3, 2, 1}
        };

        // Verify each call returns true and produces the correct next permutation
        for (int[] exp : expected) {
            boolean hasNext = MathUtilities.nextPermutation(list);
            assertTrue("Expected another permutation, but method returned false.", hasNext);
            assertEquals("Permutation does not match expected value.",
                         Arrays.asList(exp[0], exp[1], exp[2]), list);
        }

        // After the last permutation, the method should return false and leave the list unchanged
        // (i.e., still the highest lexicographic permutation).
        boolean hasNext = MathUtilities.nextPermutation(list);
        assertFalse("Expected no further permutations, but method returned true.", hasNext);
        assertEquals("List should remain at the last permutation after exhaustion.",
                     Arrays.asList(3, 2, 1), list);
    }
}
