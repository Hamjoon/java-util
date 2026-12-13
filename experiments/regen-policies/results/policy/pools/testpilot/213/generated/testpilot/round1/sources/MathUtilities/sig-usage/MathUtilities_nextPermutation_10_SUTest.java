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
        do {
            // store a copy of the current state
            actual.add(new ArrayList<>(list));
        } while (MathUtilities.nextPermutation(list));

        // Expected permutations in lexicographic order
        List<List<Integer>> expected = Arrays.asList(
                Arrays.asList(1, 2, 3),
                Arrays.asList(1, 3, 2),
                Arrays.asList(2, 1, 3),
                Arrays.asList(2, 3, 1),
                Arrays.asList(3, 1, 2),
                Arrays.asList(3, 2, 1)
        );

        // Assert: we obtained exactly the expected permutations
        assertEquals("Number of permutations generated is incorrect", expected.size(), actual.size());
        assertEquals("Permutations are not in the expected order", expected, actual);

        // After the final permutation, nextPermutation should return false and leave the list unchanged
        assertFalse("nextPermutation should return false when no further permutation exists", MathUtilities.nextPermutation(list));
        assertEquals("List should remain at the last permutation after a false return", expected.get(expected.size() - 1), list);
    }
}
