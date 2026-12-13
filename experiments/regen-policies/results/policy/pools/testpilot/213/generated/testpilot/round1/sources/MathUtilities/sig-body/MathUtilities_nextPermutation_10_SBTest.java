package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link MathUtilities#nextPermutation(List)}.
 * The test verifies both the successful generation of the next lexicographic
 * permutation and the termination condition when the list is already at its
 * highest (descending) permutation.
 */
public class MathUtilities_nextPermutation_10_SBTest {

    @Test
    public void testNextPermutation() {
        // ---- Normal progression -------------------------------------------------
        // Start with the lowest permutation of three elements.
        List<Integer> list = new ArrayList<>();
        list.add(1);
        list.add(2);
        list.add(3);

        // 1) 1 2 3  -> 1 3 2
        assertTrue("First call should produce next permutation", MathUtilities.nextPermutation(list));
        assertEquals("After first call", List.of(1, 3, 2), list);

        // 2) 1 3 2  -> 2 1 3
        assertTrue(MathUtilities.nextPermutation(list));
        assertEquals(List.of(2, 1, 3), list);

        // 3) 2 1 3  -> 2 3 1
        assertTrue(MathUtilities.nextPermutation(list));
        assertEquals(List.of(2, 3, 1), list);

        // 4) 2 3 1  -> 3 1 2
        assertTrue(MathUtilities.nextPermutation(list));
        assertEquals(List.of(3, 1, 2), list);

        // 5) 3 1 2  -> 3 2 1 (last permutation)
        assertTrue(MathUtilities.nextPermutation(list));
        assertEquals(List.of(3, 2, 1), list);

        // ---- Termination condition ---------------------------------------------
        // The list is now in descending order, i.e., the highest permutation.
        // nextPermutation should return false and leave the list unchanged.
        List<Integer> before = new ArrayList<>(list);
        assertFalse("No further permutation should be available", MathUtilities.nextPermutation(list));
        assertEquals("List must remain unchanged after false return", before, list);

        // ---- Generic type handling (String) ------------------------------------
        List<String> strList = new ArrayList<>(List.of("a", "b", "c"));
        assertTrue(MathUtilities.nextPermutation(strList));
        assertEquals(List.of("a", "c", "b"), strList);
    }
}
