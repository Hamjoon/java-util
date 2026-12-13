package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;

public class MathUtilities_nextPermutation_10_SBDTest {

    @Test
    public void testNextPermutation() {
        // Initial list – the classic 3‑element set
        List<Integer> list = new ArrayList<>(Arrays.asList(1, 2, 3));

        // All permutations in lexicographic order for [1,2,3]
        List<List<Integer>> expected = Arrays.asList(
                Arrays.asList(1, 2, 3),
                Arrays.asList(1, 3, 2),
                Arrays.asList(2, 1, 3),
                Arrays.asList(2, 3, 1),
                Arrays.asList(3, 1, 2),
                Arrays.asList(3, 2, 1)
        );

        // Verify the starting state matches the first expected permutation
        assertEquals("Initial list should match first expected permutation", expected.get(0), list);

        // Walk through the permutations, checking the return value and the mutated list
        for (int i = 1; i < expected.size(); i++) {
            boolean hasNext = MathUtilities.nextPermutation(list);
            assertTrue("nextPermutation should return true for step " + i, hasNext);
            assertEquals("Permutation at step " + i + " is incorrect", expected.get(i), list);
        }

        // After the final permutation, the method must return false and leave the list unchanged
        boolean noMore = MathUtilities.nextPermutation(list);
        assertFalse("nextPermutation should return false when no further permutations exist", noMore);
        assertEquals("List should remain at the last permutation after false return",
                expected.get(expected.size() - 1), list);
    }
}
