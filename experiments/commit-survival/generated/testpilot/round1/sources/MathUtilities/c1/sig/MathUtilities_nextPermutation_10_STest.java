package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class MathUtilities_nextPermutation_10_STest {

    @Test
    public void testNextPermutation() {
        // Normal case: iterate through all permutations of [1,2,3]
        List<Integer> list = new ArrayList<>(Arrays.asList(1, 2, 3));

        // First call – should move to the next permutation [1,3,2]
        boolean hasNext = MathUtilities.nextPermutation(list);
        assertTrue("First call should return true", hasNext);
        assertEquals("After first call list should be [1,3,2]", Arrays.asList(1, 3, 2), list);

        // Expected remaining permutations in lexicographic order
        List<List<Integer>> expected = Arrays.asList(
                Arrays.asList(2, 1, 3),
                Arrays.asList(2, 3, 1),
                Arrays.asList(3, 1, 2),
                Arrays.asList(3, 2, 1)
        );

        for (List<Integer> exp : expected) {
            hasNext = MathUtilities.nextPermutation(list);
            assertTrue("Should have a next permutation", hasNext);
            assertEquals("Permutation mismatch", exp, list);
        }

        // After the last permutation, nextPermutation should return false and leave the list unchanged
        hasNext = MathUtilities.nextPermutation(list);
        assertFalse("No further permutation should exist", hasNext);
        assertEquals("List should remain the highest permutation", Arrays.asList(3, 2, 1), list);

        // Edge case: empty list – should return false and stay empty
        List<Integer> empty = new ArrayList<>();
        assertFalse("Empty list has no next permutation", MathUtilities.nextPermutation(empty));
        assertTrue("Empty list should remain empty", empty.isEmpty());

        // Edge case: single-element list – should return false and stay unchanged
        List<Integer> single = new ArrayList<>(Collections.singletonList(42));
        assertFalse("Single-element list has no next permutation", MathUtilities.nextPermutation(single));
        assertEquals("Single-element list should remain unchanged", Collections.singletonList(42), single);
    }
}
