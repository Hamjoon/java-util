package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class MathUtilities_nextPermutation_10_SDUTest {

    @Test
    public void testNextPermutation() {
        // Prepare the initial list and a container for all generated permutations
        List<Integer> list = new ArrayList<>(Arrays.asList(1, 2, 3));
        List<List<Integer>> actualPermutations = new ArrayList<>();
        actualPermutations.add(new ArrayList<>(list)); // first (original) permutation

        // Generate subsequent permutations using the method under test
        while (MathUtilities.nextPermutation(list)) {
            actualPermutations.add(new ArrayList<>(list));
        }

        // Expected lexicographic order of permutations for [1,2,3]
        List<List<Integer>> expectedPermutations = Arrays.asList(
                Arrays.asList(1, 2, 3),
                Arrays.asList(1, 3, 2),
                Arrays.asList(2, 1, 3),
                Arrays.asList(2, 3, 1),
                Arrays.asList(3, 1, 2),
                Arrays.asList(3, 2, 1)
        );

        // Verify that all permutations were produced in the correct order
        assertEquals("Number of permutations generated is incorrect",
                expectedPermutations.size(), actualPermutations.size());
        assertEquals("Permutation sequence does not match expected lexicographic order",
                expectedPermutations, actualPermutations);

        // After the loop the list should be the last permutation
        assertEquals("List should be the final permutation after exhaustion",
                Arrays.asList(3, 2, 1), list);

        // Calling nextPermutation on the final permutation must return false and leave the list unchanged
        assertFalse("nextPermutation should return false when no further permutations exist",
                MathUtilities.nextPermutation(list));
        assertEquals("List should remain unchanged after a false return",
                Arrays.asList(3, 2, 1), list);

        // Verify that passing a null list throws NullPointerException (as the implementation does not guard against null)
        try {
            MathUtilities.nextPermutation(null);
            fail("Expected NullPointerException when list is null");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
