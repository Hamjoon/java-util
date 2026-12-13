package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class MathUtilities_nextPermutation_10_SDUTest {

    @Test
    public void testNextPermutation() {
        // 1. Verify the full lexicographic sequence for [1,2,3]
        List<Integer> list = new ArrayList<>(Arrays.asList(1, 2, 3));
        List<List<Integer>> actual = new ArrayList<>();

        do {
            // capture a snapshot of the current permutation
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

        // 2. After the last permutation the method must return false
        // (the loop already exited because nextPermutation returned false)
        // Verify that calling it again on the final permutation returns false
        boolean afterLast = MathUtilities.nextPermutation(list);
        assertFalse("Calling nextPermutation after the final permutation must return false", afterLast);

        // 3. Verify that a null argument throws IllegalArgumentException
        try {
            MathUtilities.nextPermutation(null);
            fail("Expected IllegalArgumentException for null argument");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }

        // 4. Verify behavior for an empty list (should return false and leave list unchanged)
        List<Integer> empty = new ArrayList<>();
        boolean emptyResult = MathUtilities.nextPermutation(empty);
        assertFalse("nextPermutation on an empty list should return false", emptyResult);
        assertTrue("Empty list should remain empty", empty.isEmpty());
    }
}
