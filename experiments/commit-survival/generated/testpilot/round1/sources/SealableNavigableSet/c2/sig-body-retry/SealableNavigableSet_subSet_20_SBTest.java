package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.SortedSet;
import java.util.TreeSet;

public class SealableNavigableSet_subSet_20_SBTest {

    @Test
    public void testSubSet() {
        // Create a SealableNavigableSet backed by a TreeSet and populate it
        SealableNavigableSet<Integer> set = new SealableNavigableSet<Integer>(new TreeSet<Integer>());
        set.add(1);
        set.add(2);
        set.add(3);
        set.add(4);
        set.add(5);

        // Obtain a subset view from 2 (inclusive) to 4 (exclusive)
        SortedSet<Integer> sub = set.subSet(2, 4);

        // Verify the subset contains the expected elements
        assertEquals("Subset should contain exactly two elements", 2, sub.size());
        assertTrue("Subset should contain 2", sub.contains(2));
        assertTrue("Subset should contain 3", sub.contains(3));
        assertFalse("Subset should not contain 4 (exclusive upper bound)", sub.contains(4));

        // Changes in the subset should be reflected in the original set
        sub.remove(2);
        assertFalse("Original set should no longer contain 2 after removal from subset", set.contains(2));
        assertEquals("Subset size should decrease after removal", 1, sub.size());

        // Adding an element within the subset range should affect both collections
        sub.add(2);
        assertTrue("Original set should contain 2 after adding through subset", set.contains(2));
        assertEquals("Subset size should be restored after re‑adding 2", 2, sub.size());

        // Verify that an illegal range throws IllegalArgumentException
        try {
            set.subSet(5, 3);
            fail("subSet with fromElement > toElement should throw IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
