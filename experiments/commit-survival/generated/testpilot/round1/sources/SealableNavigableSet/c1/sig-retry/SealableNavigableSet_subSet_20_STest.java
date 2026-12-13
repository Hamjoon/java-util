package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.SortedSet;
import java.util.TreeSet;

public class SealableNavigableSet_subSet_20_STest {

    @Test
    public void testSubSet() {
        // Create a SealableNavigableSet backed by a TreeSet and populate it.
        SealableNavigableSet<Integer> set = new SealableNavigableSet<Integer>(new TreeSet<Integer>());
        set.addAll(Arrays.asList(1, 2, 3, 4, 5));

        // Obtain a subset view from 2 (inclusive) to 4 (exclusive).
        SortedSet<Integer> sub = set.subSet(2, 4);

        // Verify the subset contains exactly the expected elements.
        assertEquals("Subset should contain exactly two elements", 2, sub.size());
        assertTrue("Subset should contain 2", sub.contains(2));
        assertTrue("Subset should contain 3", sub.contains(3));
        assertFalse("Subset should not contain 4 (exclusive upper bound)", sub.contains(4));

        // Adding an element that is within the range should succeed (duplicate is ignored).
        sub.add(2);
        assertTrue("Subset should still contain 2 after re‑adding", sub.contains(2));

        // Adding an element outside the defined range must throw IllegalArgumentException.
        try {
            sub.add(4);
            fail("Adding element equal to the exclusive upper bound should throw IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            // Expected exception.
        }

        // Removing an element from the subset must be reflected in the original set.
        assertTrue("Original set should contain 2 before removal", set.contains(2));
        sub.remove(2);
        assertFalse("Original set should no longer contain 2 after removal from subset", set.contains(2));

        // Verify the rest of the original set remains unchanged.
        assertTrue("Original set should still contain 1", set.contains(1));
        assertTrue("Original set should still contain 3", set.contains(3));
        assertTrue("Original set should still contain 4", set.contains(4));
        assertTrue("Original set should still contain 5", set.contains(5));
    }
}
