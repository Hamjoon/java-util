package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.*;

public class MathUtilities_nextPermutation_10_SBDUTest {

    @Test
    public void testNextPermutation() {
        // ----- Test normal lexicographic permutations -----
        List<Integer> list = new ArrayList<>(Arrays.asList(1, 2, 3));
        List<List<Integer>> actual = new ArrayList<>();

        // capture the initial permutation
        actual.add(new ArrayList<>(list));
        // generate subsequent permutations
        while (MathUtilities.nextPermutation(list)) {
            actual.add(new ArrayList<>(list));
        }

        // Expected sequence of permutations for [1,2,3]
        List<List<Integer>> expected = Arrays.asList(
                Arrays.asList(1, 2, 3),
                Arrays.asList(1, 3, 2),
                Arrays.asList(2, 1, 3),
                Arrays.asList(2, 3, 1),
                Arrays.asList(3, 1, 2),
                Arrays.asList(3, 2, 1)
        );

        assertEquals("All permutations should be generated in lexicographic order", expected, actual);
        // After the final false, the list should remain at the last permutation
        assertEquals("List should stay at the last permutation after exhaustion", Arrays.asList(3, 2, 1), list);

        // ----- Test edge cases: empty list and single‑element list -----
        List<Integer> empty = new ArrayList<>();
        assertFalse("Empty list has no next permutation", MathUtilities.nextPermutation(empty));
        assertTrue("Empty list should remain unchanged", empty.isEmpty());

        List<Integer> singleton = new ArrayList<>(Collections.singletonList(42));
        assertFalse("Singleton list has no next permutation", MathUtilities.nextPermutation(singleton));
        assertEquals("Singleton list should remain unchanged", Collections.singletonList(42), singleton);

        // ----- Test null argument throws IllegalArgumentException -----
        try {
            MathUtilities.nextPermutation(null);
            fail("Calling nextPermutation with null should throw IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
