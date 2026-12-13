package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;

public class MathUtilities_nextPermutation_10_SDTest {

    @Test
    public void testNextPermutation() {
        // 1. Null argument should throw NullPointerException (as per current implementation)
        try {
            MathUtilities.nextPermutation(null);
            fail("Expected NullPointerException for null list");
        } catch (NullPointerException ignored) {
            // expected
        }

        // 2. Empty list – no next permutation
        List<Integer> empty = new ArrayList<>();
        assertFalse("Empty list should have no next permutation", MathUtilities.nextPermutation(empty));
        assertTrue("Empty list must remain unchanged", empty.isEmpty());

        // 3. Single‑element list – no next permutation
        List<Integer> single = new ArrayList<>(Arrays.asList(42));
        assertFalse("Single‑element list should have no next permutation", MathUtilities.nextPermutation(single));
        assertEquals("Single‑element list must remain unchanged", Arrays.asList(42), single);

        // 4. Full permutation sequence for [1, 2, 3]
        List<Integer> list = new ArrayList<>(Arrays.asList(1, 2, 3));
        List<List<Integer>> expected = Arrays.asList(
                Arrays.asList(1, 2, 3),
                Arrays.asList(1, 3, 2),
                Arrays.asList(2, 1, 3),
                Arrays.asList(2, 3, 1),
                Arrays.asList(3, 1, 2),
                Arrays.asList(3, 2, 1)
        );

        List<List<Integer>> actual = new ArrayList<>();
        // first permutation is the initial ordering
        actual.add(new ArrayList<>(list));
        while (MathUtilities.nextPermutation(list)) {
            actual.add(new ArrayList<>(list));
        }

        assertEquals("Permutation sequence does not match expected lexicographic order", expected, actual);
        // after the last permutation, another call must return false
        assertFalse("No further permutation should exist after the last one", MathUtilities.nextPermutation(list));
    }
}
