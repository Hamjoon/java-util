package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;

import java.util.SortedSet;
import java.util.Arrays;

import static org.junit.Assert.*;

public class ConcurrentNavigableSetNullSafe_subSet_14_SBUTest {

    @Test
    public void testSubSet() {
        // Create a null‑safe concurrent navigable set and populate it
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(Arrays.asList(1, 3, 5, 7, null));

        // Obtain a subset with inclusive lower bound (2) and exclusive upper bound (6)
        SortedSet<Integer> sub = set.subSet(2, 6);

        // The subset should contain exactly the elements 3 and 5
        assertEquals("Subset size should be 2", 2, sub.size());
        assertTrue("Subset should contain 3", sub.contains(3));
        assertTrue("Subset should contain 5", sub.contains(5));
        assertFalse("Subset should not contain 1", sub.contains(1));
        assertFalse("Subset should not contain 7", sub.contains(7));
        assertFalse("Subset should not contain null", sub.contains(null));

        // The subset is a live view: removing an element from the subset removes it from the original set
        assertTrue("Original set should contain 3 before removal", set.contains(3));
        sub.remove(3);
        assertFalse("Original set should no longer contain 3 after removal from subset", set.contains(3));
        assertFalse("Subset should no longer contain 3 after removal", sub.contains(3));

        // Adding an element through the subset adds it to the original set and is visible in the subset
        sub.add(4);
        assertTrue("Original set should contain 4 after addition via subset", set.contains(4));
        assertTrue("Subset should contain 4 after addition", sub.contains(4));

        // Verify that the subset respects the exclusive upper bound: adding 6 should not be allowed
        try {
            sub.add(6);
            fail("Adding an element equal to the exclusive upper bound should throw IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            // expected behaviour
        }

        // Verify that an illegal range (from > to) throws IllegalArgumentException
        try {
            set.subSet(8, 5);
            fail("Creating a subset with fromElement > toElement should throw IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            // expected behaviour
        }
    }
}
