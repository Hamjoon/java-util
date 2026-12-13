package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.SortedSet;
import java.util.TreeSet;

public class SealableNavigableSet_subSet_20_STest {

    @Test
    public void testSubSet() {
        // Create a SealableNavigableSet backed by a TreeSet and populate it.
        SealableNavigableSet<Integer> set = new SealableNavigableSet<Integer>(new TreeSet<Integer>());
        for (int i = 1; i <= 5; i++) {
            set.add(i);               // set = [1,2,3,4,5]
        }

        // Obtain a subset view from 2 (inclusive) to 4 (exclusive).
        SortedSet<Integer> sub = set.subSet(2, 4); // expected = [2,3]

        // Verify the contents of the subset.
        assertEquals("Subset size should be 2", 2, sub.size());
        assertTrue("Subset should contain 2", sub.contains(2));
        assertTrue("Subset should contain 3", sub.contains(3));
        assertFalse("Subset should not contain 4", sub.contains(4));

        // Verify that the subset view reflects changes in the original set.
        assertTrue("Removing 2 via subset should succeed", sub.remove(2));
        assertFalse("Original set should no longer contain 2", set.contains(2));
        assertEquals("Subset size should now be 1", 1, sub.size());

        // Adding an element within the range should affect both collections.
        assertTrue("Adding 2 back via subset should succeed", sub.add(2));
        assertTrue("Original set should contain 2 again", set.contains(2));
        assertEquals("Subset size should be back to 2", 2, sub.size());

        // Adding an element outside the range must throw IllegalArgumentException.
        try {
            sub.add(4); // 4 is the exclusive upper bound
            fail("Adding an element outside the subset range should throw IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            // expected path
        }

        // Verify that an illegal range (from > to) throws IllegalArgumentException.
        try {
            set.subSet(4, 2);
            fail("Creating a subset with fromElement > toElement should throw IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            // expected path
        }

        // Finally, ensure the original set still contains all expected elements.
        assertTrue("Original set should contain 1", set.contains(1));
        assertTrue("Original set should contain 5", set.contains(5));
        assertEquals("Original set size should be 5", 5, set.size());
    }
}
