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
        // Arrange: start with the smallest lexicographic permutation
        List<Integer> list = new ArrayList<>(Arrays.asList(1, 2, 3));

        // Act: generate all permutations using the utility method
        List<List<Integer>> observed = new ArrayList<>();
        do {
            // capture a snapshot of the current state
            observed.add(new ArrayList<>(list));
        } while (MathUtilities.nextPermutation(list));

        // Assert: we should have exactly 6 permutations (3! = 6)
        List<List<Integer>> expected = Arrays.asList(
                Arrays.asList(1, 2, 3),
                Arrays.asList(1, 3, 2),
                Arrays.asList(2, 1, 3),
                Arrays.asList(2, 3, 1),
                Arrays.asList(3, 1, 2),
                Arrays.asList(3, 2, 1)
        );
        assertEquals("Number of permutations generated", expected.size(), observed.size());
        for (int i = 0; i < expected.size(); i++) {
            assertEquals("Permutation at index " + i, expected.get(i), observed.get(i));
        }

        // After the loop, the list should be left in the last permutation (descending order)
        assertEquals("List should be the last permutation after exhaustion", Arrays.asList(3, 2, 1), list);

        // Calling nextPermutation once more must return false and leave the list unchanged
        boolean result = MathUtilities.nextPermutation(list);
        assertFalse("nextPermutation should return false when no further permutation exists", result);
        assertEquals("List must remain unchanged after false return", Arrays.asList(3, 2, 1), list);
    }
}
