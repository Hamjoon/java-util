package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class MathUtilities_nextPermutation_10_SBUTest {

    @Test
    public void testNextPermutation() {
        // Prepare a list with three distinct, comparable elements.
        List<Integer> list = new ArrayList<>(Arrays.asList(1, 2, 3));

        // Collect every permutation produced by successive calls.
        List<List<Integer>> actualPermutations = new ArrayList<>();
        do {
            // Store a copy because the list will be mutated by nextPermutation.
            actualPermutations.add(new ArrayList<>(list));
        } while (MathUtilities.nextPermutation(list));

        // Expected permutations in lexicographic order.
        List<List<Integer>> expectedPermutations = Arrays.asList(
                Arrays.asList(1, 2, 3),
                Arrays.asList(1, 3, 2),
                Arrays.asList(2, 1, 3),
                Arrays.asList(2, 3, 1),
                Arrays.asList(3, 1, 2),
                Arrays.asList(3, 2, 1)
        );

        // Verify that we obtained exactly the expected permutations.
        assertEquals("Number of permutations generated is incorrect", expectedPermutations.size(), actualPermutations.size());
        for (int i = 0; i < expectedPermutations.size(); i++) {
            assertEquals("Permutation at index " + i + " differs", expectedPermutations.get(i), actualPermutations.get(i));
        }

        // After the final permutation the list should be in descending order
        // and a further call must return false without changing the list.
        List<Integer> afterLast = new ArrayList<>(list); // should be [3,2,1]
        assertEquals("List should be the last permutation after loop", Arrays.asList(3, 2, 1), afterLast);
        boolean noMore = MathUtilities.nextPermutation(list);
        assertFalse("nextPermutation should return false when no further permutations exist", noMore);
        assertEquals("List must remain unchanged after a false return", afterLast, list);

        // Edge case: empty list – should immediately return false and stay unchanged.
        List<Integer> empty = new ArrayList<>();
        assertFalse("Empty list should have no permutations", MathUtilities.nextPermutation(empty));
        assertTrue("Empty list must remain empty", empty.isEmpty());

        // Edge case: single‑element list – also should return false.
        List<Integer> singleton = new ArrayList<>(Arrays.asList(42));
        assertFalse("Singleton list should have no permutations", MathUtilities.nextPermutation(singleton));
        assertEquals("Singleton list must remain unchanged", Arrays.asList(42), singleton);
    }
}
