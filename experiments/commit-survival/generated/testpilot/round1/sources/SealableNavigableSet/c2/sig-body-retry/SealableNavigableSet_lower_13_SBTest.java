package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.Assert.*;

public class SealableNavigableSet_lower_13_SBTest {

    @Test
    public void testLower() {
        // Create a SealableNavigableSet with a natural ordering of integers
        SealableNavigableSet<Integer> set = new SealableNavigableSet<Integer>();
        set.addAll(Arrays.asList(1, 3, 5, 7));

        // lower(e) should return the greatest element strictly less than e
        assertEquals(Integer.valueOf(5), set.lower(6));   // 5 < 6 < 7
        assertEquals(Integer.valueOf(3), set.lower(5));   // element equal to 5 returns 3
        assertEquals(Integer.valueOf(1), set.lower(2));   // 1 < 2 < 3
        assertNull(set.lower(1));                         // no element less than the smallest
        assertNull(set.lower(Integer.MIN_VALUE));         // far below the smallest

        // Verify that lower works correctly when the set contains duplicate values
        // (the set should ignore duplicates, but we add them to ensure no side‑effects)
        set.addAll(Collections.singletonList(5)); // duplicate, no effect
        assertEquals(Integer.valueOf(5), set.lower(6)); // still 5

        // Edge case: lower on a null argument should throw NullPointerException
        try {
            set.lower(null);
            fail("Expected NullPointerException when calling lower(null)");
        } catch (NullPointerException expected) {
            // expected behaviour
        }
    }
}
