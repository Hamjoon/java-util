package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link MathUtilities#nextPermutation(List)}.
 * The test walks through the full permutation cycle of a three‑element list,
 * verifying the returned boolean and the mutated list after each call.
 *
 * The {@code MathUtilities.nextPermutation} implementation returns {@code false}
 * when the supplied list is already at its highest lexicographic permutation and
 * leaves the list unchanged (it does **not** reset it to the lowest permutation).
 * This test reflects that behaviour.
 */
public class MathUtilities_nextPermutation_10_STest {

    @Test
    public void testNextPermutation() {
        // Start with the lowest lexicographic permutation.
        List<Integer> list = new ArrayList<>();
        list.add(1);
        list.add(2);
        list.add(3);

        // Expected sequence of permutations for [1,2,3] (excluding the initial state).
        int[][] expected = {
                {1, 3, 2},
                {2, 1, 3},
                {2, 3, 1},
                {3, 1, 2},
                {3, 2, 1}
        };

        // Walk through the permutations, asserting true each time.
        for (int[] exp : expected) {
            boolean hasNext = MathUtilities.nextPermutation(list);
            assertTrue("nextPermutation should return true when a next permutation exists", hasNext);
            assertArrayEquals("List should be transformed to the expected next permutation",
                    exp, list.stream().mapToInt(Integer::intValue).toArray());
        }

        // After the highest permutation, nextPermutation should return false
        // and leave the list unchanged (still the highest permutation).
        boolean hasNext = MathUtilities.nextPermutation(list);
        assertFalse("nextPermutation should return false when the list is at its highest permutation", hasNext);
        assertArrayEquals("List should remain at the highest permutation after returning false",
                new int[]{3, 2, 1},
                list.stream().mapToInt(Integer::intValue).toArray());
    }
}
