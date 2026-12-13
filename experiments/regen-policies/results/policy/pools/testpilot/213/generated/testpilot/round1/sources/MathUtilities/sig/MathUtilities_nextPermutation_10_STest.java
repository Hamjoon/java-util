package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class MathUtilities_nextPermutation_10_STest {

    @Test
    public void testNextPermutation() {
        // Normal case: ascending list should advance to next lexicographic permutation
        List<Integer> list = new ArrayList<>(Arrays.asList(1, 2, 3));
        boolean hasNext = MathUtilities.nextPermutation(list);
        assertTrue("Expected a next permutation for [1,2,3]", hasNext);
        assertEquals(Arrays.asList(1, 3, 2), list);

        // Second call: should move to the next permutation again
        hasNext = MathUtilities.nextPermutation(list);
        assertTrue(hasNext);
        assertEquals(Arrays.asList(2, 1, 3), list);

        // Continue until the highest permutation is reached
        MathUtilities.nextPermutation(list); // -> [2,3,1]
        hasNext = MathUtilities.nextPermutation(list); // -> [3,1,2]
        assertTrue(hasNext);
        assertEquals(Arrays.asList(3, 1, 2), list);

        // Final permutation before wrap‑around
        hasNext = MathUtilities.nextPermutation(list); // -> [3,2,1]
        assertTrue(hasNext);
        assertEquals(Arrays.asList(3, 2, 1), list);

        // No further permutation: should return false and leave list unchanged
        hasNext = MathUtilities.nextPermutation(list);
        assertFalse("No next permutation should exist for the highest lexicographic order", hasNext);
        assertEquals(Arrays.asList(3, 2, 1), list);

        // Edge case: already highest permutation (descending order) returns false immediately
        List<Integer> descending = new ArrayList<>(Arrays.asList(5, 4, 3, 2, 1));
        hasNext = MathUtilities.nextPermutation(descending);
        assertFalse("Descending list should have no next permutation", hasNext);
        assertEquals(Arrays.asList(5, 4, 3, 2, 1), descending);

        // Edge case: empty list returns false
        List<Integer> empty = new ArrayList<>();
        hasNext = MathUtilities.nextPermutation(empty);
        assertFalse("Empty list should have no next permutation", hasNext);
        assertTrue("Empty list should remain empty", empty.isEmpty());

        // Edge case: single‑element list returns false
        List<Integer> single = new ArrayList<>(Collections.singletonList(42));
        hasNext = MathUtilities.nextPermutation(single);
        assertFalse("Single‑element list should have no next permutation", hasNext);
        assertEquals(Collections.singletonList(42), single);
    }
}
