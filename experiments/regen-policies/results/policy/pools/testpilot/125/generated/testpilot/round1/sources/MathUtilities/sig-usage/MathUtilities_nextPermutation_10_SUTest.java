package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class MathUtilities_nextPermutation_10_SUTest {

    @Test
    public void testNextPermutation() {
        // Arrange: start with the smallest lexicographic permutation
        List<Integer> list = new ArrayList<>(Arrays.asList(1, 2, 3));

        // Act: generate all permutations using nextPermutation
        List<List<Integer>> actual = new ArrayList<>();
        actual.add(new ArrayList<>(list));               // first (initial) permutation
        while (MathUtilities.nextPermutation(list)) {
            actual.add(new ArrayList<>(list));           // copy after each successful call
        }

        // Expected permutations in lexicographic order
        List<List<Integer>> expected = Arrays.asList(
                Arrays.asList(1, 2, 3),
                Arrays.asList(1, 3, 2),
                Arrays.asList(2, 1, 3),
                Arrays.asList(2, 3, 1),
                Arrays.asList(3, 1, 2),
                Arrays.asList(3, 2, 1)
        );

        // Assert: the generated sequence matches the expected one
        assertEquals("Number of permutations generated", expected.size(), actual.size());
        assertEquals("All permutations should be in lexicographic order", expected, actual);

        // After the last permutation, nextPermutation must return false and leave the list unchanged
        assertFalse("nextPermutation should return false when no further permutation exists", 
                    MathUtilities.nextPermutation(list));
        assertEquals("List should remain at the final permutation after false return",
                     Arrays.asList(3, 2, 1), list);
    }
}
