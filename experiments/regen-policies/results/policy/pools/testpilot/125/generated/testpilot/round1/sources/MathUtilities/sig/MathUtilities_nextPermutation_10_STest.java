package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Tests for {@link MathUtilities#nextPermutation(List)}.
 * The test walks through the full permutation cycle of a three‑element list,
 * verifying the return value and the in‑place modification of the list.
 */
public class MathUtilities_nextPermutation_10_STest {

    @Test
    public void testNextPermutation() {
        // start with the lowest lexicographic permutation
        List<Integer> list = new ArrayList<>(Arrays.asList(1, 2, 3));

        // 1 → 2 → 3  =>  1 3 2
        assertTrue(MathUtilities.nextPermutation(list));
        assertEquals(Arrays.asList(1, 3, 2), list);

        // 1 3 2  =>  2 1 3
        assertTrue(MathUtilities.nextPermutation(list));
        assertEquals(Arrays.asList(2, 1, 3), list);

        // 2 1 3  =>  2 3 1
        assertTrue(MathUtilities.nextPermutation(list));
        assertEquals(Arrays.asList(2, 3, 1), list);

        // 2 3 1  =>  3 1 2
        assertTrue(MathUtilities.nextPermutation(list));
        assertEquals(Arrays.asList(3, 1, 2), list);

        // 3 1 2  =>  3 2 1
        assertTrue(MathUtilities.nextPermutation(list));
        assertEquals(Arrays.asList(3, 2, 1), list);

        // 3 2 1 is the highest permutation → returns false and resets to lowest
        assertFalse(MathUtilities.nextPermutation(list));
        assertEquals(Arrays.asList(1, 2, 3), list);
    }
}
