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
        // Start with the lowest lexicographic permutation
        List<Integer> list = new ArrayList<>(Arrays.asList(1, 2, 3));

        // Expected permutations after each successful call to nextPermutation
        List<List<Integer>> expected = Arrays.asList(
                Arrays.asList(1, 3, 2),
                Arrays.asList(2, 1, 3),
                Arrays.asList(2, 3, 1),
                Arrays.asList(3, 1, 2),
                Arrays.asList(3, 2, 1)
        );

        // Verify that the method returns true and produces the correct next permutation
        for (int i = 0; i < expected.size(); i++) {
            boolean hasNext = MathUtilities.nextPermutation(list);
            assertTrue("Expected true on iteration " + i, hasNext);
            assertEquals("Permutation mismatch on iteration " + i, expected.get(i), list);
        }

        // After the final permutation the method should return false and leave the list unchanged
        boolean hasNext = MathUtilities.nextPermutation(list);
        assertFalse("Expected false when no further permutations exist", hasNext);
        assertEquals("List should remain at the highest permutation", Arrays.asList(3, 2, 1), list);
    }
}
