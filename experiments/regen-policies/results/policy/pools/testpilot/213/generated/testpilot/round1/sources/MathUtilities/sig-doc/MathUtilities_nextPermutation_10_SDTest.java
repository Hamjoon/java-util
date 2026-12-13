package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class MathUtilities_nextPermutation_10_SDTest {

    @Test
    public void testNextPermutation() {
        // ----- Verify the full sequence of permutations for [1,2,3] -----
        List<Integer> list = new ArrayList<>(Arrays.asList(1, 2, 3));
        List<List<Integer>> actual = new ArrayList<>();

        // Capture each permutation produced by nextPermutation
        do {
            actual.add(new ArrayList<>(list));
        } while (MathUtilities.nextPermutation(list));

        List<List<Integer>> expected = Arrays.asList(
                Arrays.asList(1, 2, 3),
                Arrays.asList(1, 3, 2),
                Arrays.asList(2, 1, 3),
                Arrays.asList(2, 3, 1),
                Arrays.asList(3, 1, 2),
                Arrays.asList(3, 2, 1)
        );

        assertEquals("All permutations should be generated in lexicographic order", expected, actual);

        // ----- After the last permutation, the method should return false and leave the list unchanged -----
        assertFalse("No further permutation should exist", MathUtilities.nextPermutation(list));
        assertEquals("List should remain at the final permutation", Arrays.asList(3, 2, 1), list);

        // ----- Null argument must throw IllegalArgumentException -----
        try {
            MathUtilities.nextPermutation(null);
            fail("Expected IllegalArgumentException when list is null");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
