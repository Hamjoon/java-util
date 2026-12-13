package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class MathUtilities_nextPermutation_10_SBDTest {

    @Test
    public void testNextPermutation() {
        // Prepare the initial list and the expected sequence of permutations.
        List<Integer> list = new ArrayList<>(Arrays.asList(1, 2, 3));
        List<List<Integer>> expected = Arrays.asList(
                Arrays.asList(1, 2, 3),
                Arrays.asList(1, 3, 2),
                Arrays.asList(2, 1, 3),
                Arrays.asList(2, 3, 1),
                Arrays.asList(3, 1, 2),
                Arrays.asList(3, 2, 1)
        );

        // Collect the actual permutations produced by nextPermutation.
        List<List<Integer>> actual = new ArrayList<>();
        actual.add(new ArrayList<>(list));               // initial state
        while (MathUtilities.nextPermutation(list)) {    // generate subsequent states
            actual.add(new ArrayList<>(list));
        }

        // Verify the full sequence matches the expected lexicographic order.
        assertEquals("Permutation sequence does not match expected order", expected, actual);

        // After exhausting permutations the list should be the last (descending) permutation.
        assertEquals(Arrays.asList(3, 2, 1), list);

        // A further call must return false and leave the list unchanged.
        boolean more = MathUtilities.nextPermutation(list);
        assertFalse("Expected no further permutations", more);
        assertEquals("List should remain unchanged after false return", Arrays.asList(3, 2, 1), list);

        // Verify that a null argument results in IllegalArgumentException.
        try {
            MathUtilities.nextPermutation(null);
            fail("Expected IllegalArgumentException for null list");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
