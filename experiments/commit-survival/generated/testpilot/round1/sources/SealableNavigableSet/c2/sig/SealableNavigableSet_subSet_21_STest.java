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
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(new TreeSet<>());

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
        sub1.add(4);                 // add 4 to the inclusive‑lower, exclusive‑upper view
        assertTrue("Original set should now contain 4", set.contains(4));
        assertTrue("sub1 should now contain 4 because it is inclusive on lower bound", sub1.contains(4));
        assertEquals("sub1 size should now be 3", 3, sub1.size());

        // 5) IllegalArgumentException when fromElement > toElement
        try {
            set.subSet(4, true, 2, true);
            fail("Expected IllegalArgumentException when fromElement > toElement");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
