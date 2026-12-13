package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;

public class MathUtilities_nextPermutation_10_SBTest {

    @Test
    public void testNextPermutation() {
        // Start with the lowest lexicographic permutation of three elements
        List<Integer> list = new ArrayList<>(Arrays.asList(1, 2, 3));

        // 1) 1 2 3 -> 1 3 2
        assertTrue(MathUtilities.nextPermutation(list));
        assertEquals(Arrays.asList(1, 3, 2), list);

        // 2) 1 3 2 -> 2 1 3
        assertTrue(MathUtilities.nextPermutation(list));
        assertEquals(Arrays.asList(2, 1, 3), list);

        // 3) 2 1 3 -> 2 3 1
        assertTrue(MathUtilities.nextPermutation(list));
        assertEquals(Arrays.asList(2, 3, 1), list);

        // 4) 2 3 1 -> 3 1 2
        assertTrue(MathUtilities.nextPermutation(list));
        assertEquals(Arrays.asList(3, 1, 2), list);

        // 5) 3 1 2 -> 3 2 1 (last permutation)
        assertTrue(MathUtilities.nextPermutation(list));
        assertEquals(Arrays.asList(3, 2, 1), list);

        // 6) No further permutation – should return false and leave list unchanged
        assertFalse(MathUtilities.nextPermutation(list));
        assertEquals(Arrays.asList(3, 2, 1), list);
    }
}
