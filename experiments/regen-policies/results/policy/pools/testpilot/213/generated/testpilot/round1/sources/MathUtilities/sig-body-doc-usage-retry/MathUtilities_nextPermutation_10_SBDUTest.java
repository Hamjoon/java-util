package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class MathUtilities_nextPermutation_10_SBDUTest {

    @Test
    public void testNextPermutation() {
        // ----- 1. Verify full permutation sequence for [1,2,3] -----
        List<Integer> list = new ArrayList<>(Arrays.asList(1, 2, 3));
        List<List<Integer>> actual = new ArrayList<>();
        // capture the initial ordering
        actual.add(new ArrayList<>(list));
        while (MathUtilities.nextPermutation(list)) {
            actual.add(new ArrayList<>(list));
        }
        // Expected lexicographic permutations
        List<List<Integer>> expectedPermutations = Arrays.asList(
                Arrays.asList(1, 2, 3),
                Arrays.asList(1, 3, 2),
                Arrays.asList(2, 1, 3),
                Arrays.asList(2, 3, 1),
                Arrays.asList(3, 1, 2),
                Arrays.asList(3, 2, 1)
        );
        assertEquals("All permutations of [1,2,3] should be generated in order", expectedPermutations, actual);
        // after the last permutation the method must have returned false
        assertFalse("nextPermutation should return false when no further permutation exists", MathUtilities.nextPermutation(list));

        // ----- 2. Empty list returns false and remains unchanged -----
        List<Integer> empty = new ArrayList<>();
        assertFalse("Empty list should have no next permutation", MathUtilities.nextPermutation(empty));
        assertTrue("Empty list must stay empty", empty.isEmpty());

        // ----- 3. Single‑element list returns false and stays unchanged -----
        List<String> single = new ArrayList<>(Collections.singletonList("only"));
        assertFalse("Single‑element list should have no next permutation", MathUtilities.nextPermutation(single));
        assertEquals("Single‑element list must stay unchanged", Collections.singletonList("only"), single);

        // ----- 4. Null argument throws IllegalArgumentException -----
        try {
            MathUtilities.nextPermutation(null);
            fail("Calling nextPermutation with null should throw IllegalArgumentException");
        } catch (IllegalArgumentException ignored) {
            // expected path
        }
    }
}
