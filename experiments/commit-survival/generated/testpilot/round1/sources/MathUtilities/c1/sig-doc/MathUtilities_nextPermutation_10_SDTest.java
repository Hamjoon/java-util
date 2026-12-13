package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class MathUtilities_nextPermutation_10_SDTest {

    @Test
    public void testNextPermutation() {
        // Starting permutation
        List<Integer> list = new ArrayList<>(Arrays.asList(1, 2, 3));

        // Expected sequence of permutations for [1,2,3]
        List<List<Integer>> expected = Arrays.asList(
                Arrays.asList(1, 3, 2),
                Arrays.asList(2, 1, 3),
                Arrays.asList(2, 3, 1),
                Arrays.asList(3, 1, 2),
                Arrays.asList(3, 2, 1)
        );

        // Verify each call returns true and mutates the list to the expected next permutation
        for (List<Integer> exp : expected) {
            boolean hasNext = MathUtilities.nextPermutation(list);
            assertTrue("nextPermutation should return true while permutations remain", hasNext);
            assertEquals("List should be mutated to the next permutation", exp, list);
        }

        // After the final permutation, nextPermutation must return false and leave the list unchanged
        List<Integer> beforeLast = new ArrayList<>(list);
        boolean hasNext = MathUtilities.nextPermutation(list);
        assertFalse("nextPermutation should return false after the last permutation", hasNext);
        assertEquals("List should remain unchanged after returning false", beforeLast, list);
    }
}
