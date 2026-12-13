package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableSet;
import java.util.TreeSet;

public class SealableNavigableSet_subSet_21_STest {

    @Test
    public void testSubSet() {
        // Create a SealableNavigableSet with a natural ordering (TreeSet backing)
        SealableNavigableSet<Integer> set = new SealableNavigableSet<Integer>(new TreeSet<Integer>());

        // Populate the set
        for (int i = 1; i <= 5; i++) {
            set.add(i);               // set = [1,2,3,4,5]
        }

        // 1) Inclusive lower, exclusive upper: [2,4) => {2,3}
        NavigableSet<Integer> sub1 = set.subSet(2, true, 4, false);
        assertEquals("Size of sub1 should be 2", 2, sub1.size());
        assertTrue("sub1 should contain 2", sub1.contains(2));
        assertTrue("sub1 should contain 3", sub1.contains(3));
        assertFalse("sub1 should not contain 4", sub1.contains(4));

        // 2) Exclusive lower, exclusive upper: (2,4) => {3}
        NavigableSet<Integer> sub2 = set.subSet(2, false, 4, false);
        assertEquals("Size of sub2 should be 1", 1, sub2.size());
        assertTrue("sub2 should contain 3", sub2.contains(3));
        assertFalse("sub2 should not contain 2", sub2.contains(2));
        assertFalse("sub2 should not contain 4", sub2.contains(4));

        // 3) Exclusive lower, inclusive upper: (2,4] => {3,4}
        NavigableSet<Integer> sub3 = set.subSet(2, false, 4, true);
        assertEquals("Size of sub3 should be 2", 2, sub3.size());
        assertTrue("sub3 should contain 3", sub3.contains(3));
        assertTrue("sub3 should contain 4", sub3.contains(4));
        assertFalse("sub3 should not contain 2", sub3.contains(2));

        // 4) Verify that the subset view is live – modifications affect the original set
        // Remove an element via the subset view and ensure the original set reflects the change
        assertTrue("sub1 should initially contain 2", sub1.contains(2));
        sub1.remove(2);
        assertFalse("Original set should no longer contain 2 after removal via sub1", set.contains(2));
        assertFalse("sub1 should no longer contain 2 after removal", sub1.contains(2));
        assertEquals("sub1 size should now be 1 after removal", 1, sub1.size());

        // 5) IllegalArgumentException when fromElement > toElement
        try {
            set.subSet(4, true, 2, true);
            fail("Expected IllegalArgumentException when fromElement > toElement");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
