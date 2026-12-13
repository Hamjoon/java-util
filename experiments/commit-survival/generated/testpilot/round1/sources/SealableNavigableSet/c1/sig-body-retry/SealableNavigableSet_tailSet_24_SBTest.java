package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;

import java.util.SortedSet;
import java.util.TreeSet;

import static org.junit.Assert.*;

public class SealableNavigableSet_tailSet_24_SBTest {

    @Test
    public void testTailSet() {
        // Create a SealableNavigableSet backed by a TreeSet and populate it
        SealableNavigableSet<Integer> set = new SealableNavigableSet<Integer>(new TreeSet<Integer>());
        set.add(1);
        set.add(2);
        set.add(3);
        set.add(4);
        set.add(5);

        // Obtain a tailSet view starting at element 3
        SortedSet<Integer> tail = set.tailSet(3);

        // According to the implementation, tailSet(E) delegates to tailSet(E, false)
        // i.e., the returned view is *exclusive* of the fromElement.
        // Therefore the view should contain only 4 and 5.
        assertEquals("Tail set should contain exactly two elements", 2, tail.size());
        assertTrue("Tail set should contain 4", tail.contains(4));
        assertTrue("Tail set should contain 5", tail.contains(5));
        assertFalse("Tail set should NOT contain the fromElement 3", tail.contains(3));

        // Adding an element through the tail view must affect the original set
        tail.add(6);
        assertTrue("Original set should now contain 6", set.contains(6));
        assertTrue("Tail set should now contain 6", tail.contains(6));
        assertEquals("Original set size should be 6 after addition", 6, set.size());

        // Seal the original set – after sealing, any mutating operation must fail
        set.seal();

        // Mutating the tail view after sealing should throw UnsupportedOperationException
        try {
            tail.add(7);
            fail("Expected UnsupportedOperationException when adding to a sealed tailSet");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }

        // The original set must remain unchanged after the failed mutation attempt
        assertFalse("Sealed set must not contain 7", set.contains(7));
        assertEquals("Sealed set size must remain unchanged", 6, set.size());
    }
}
