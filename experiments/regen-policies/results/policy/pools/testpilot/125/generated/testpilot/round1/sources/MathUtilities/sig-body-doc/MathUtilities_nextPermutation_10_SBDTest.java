package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class MathUtilities_nextPermutation_10_SBDTest {

    @Test
    public void testNextPermutation() {
        // ----- Normal case: generate all permutations of [1,2,3] -----
        List<Integer> list = new ArrayList<>(Arrays.asList(1, 2, 3));
        List<List<Integer>> observed = new ArrayList<>();
        observed.add(new ArrayList<>(list));               // first (initial) permutation
        while (MathUtilities.nextPermutation(list)) {
            observed.add(new ArrayList<>(list));           // capture each subsequent permutation
        }

        List<List<Integer>> expected = Arrays.asList(
                Arrays.asList(1, 2, 3),
                Arrays.asList(1, 3, 2),
                Arrays.asList(2, 1, 3),
                Arrays.asList(2, 3, 1),
                Arrays.asList(3, 1, 2),
                Arrays.asList(3, 2, 1)
        );
        assertEquals("All lexicographic permutations should be produced", expected, observed);

        // After the last permutation the method must return false and leave the list unchanged
        assertFalse("No further permutation should exist", MathUtilities.nextPermutation(list));
        assertEquals("List should remain at the final permutation", Arrays.asList(3, 2, 1), list);

        // ----- Edge case: empty list -----
        List<Integer> empty = new ArrayList<>();
        assertFalse("Empty list has no next permutation", MathUtilities.nextPermutation(empty));
        assertTrue("Empty list should stay empty", empty.isEmpty());

        // ----- Edge case: null argument -----
        try {
            MathUtilities.nextPermutation(null);
            fail("Calling nextPermutation with null should throw IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
