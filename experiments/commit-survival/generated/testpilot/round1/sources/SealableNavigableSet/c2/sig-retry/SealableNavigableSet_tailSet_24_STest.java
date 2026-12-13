package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import com.cedarsoftware.util.Sealable;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.SortedSet;
import java.util.TreeSet;

public class SealableNavigableSet_tailSet_24_STest {

    @Test
    public void testTailSet() {
        // Create a backing TreeSet with known ordering
        TreeSet<Integer> backing = new TreeSet<>();
        backing.add(1);
        backing.add(2);
        backing.add(3);
        backing.add(4);
        backing.add(5);

        // Wrap it with SealableNavigableSet (explicit generic constructor for Java 6 compatibility)
        SealableNavigableSet<Integer> set = new SealableNavigableSet<Integer>(backing);

        // Obtain a tailSet view starting at element 3 (inclusive)
        SortedSet<Integer> tail = set.tailSet(3);

        // Verify that the view contains the expected elements
        assertEquals("Tail set should contain three elements", 3, tail.size());
        assertTrue("Tail set should contain 3", tail.contains(3));
        assertTrue("Tail set should contain 4", tail.contains(4));
        assertTrue("Tail set should contain 5", tail.contains(5));

        // Modifying the tail view should affect the original set
        tail.add(6);
        assertTrue("Original set should contain element added via tail view", set.contains(6));
        assertTrue("Tail view should now contain the newly added element", tail.contains(6));
        assertEquals("Original set size should reflect addition", 6, set.size());

        // Removing an element via the tail view should also affect the original set
        tail.remove(4);
        assertFalse("Original set should no longer contain element removed via tail view", set.contains(4));
        assertFalse("Tail view should no longer contain the removed element", tail.contains(4));
        assertEquals("Original set size should reflect removal", 5, set.size());

        // Seal the original set – all derived views should become immutable
        ((Sealable) set).seal();

        // Any attempt to modify the tail view after sealing must throw UnsupportedOperationException
        try {
            tail.add(7);
            fail("Expected UnsupportedOperationException when adding to a sealed tail view");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }

        try {
            tail.remove(3);
            fail("Expected UnsupportedOperationException when removing from a sealed tail view");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }

        // Verify that the sealed set still reports the correct contents
        assertTrue("Sealed set should still contain 3", set.contains(3));
        assertTrue("Sealed set should still contain 5", set.contains(5));
        assertTrue("Sealed set should still contain 6", set.contains(6));
        assertFalse("Sealed set should not contain 7 (addition was blocked)", set.contains(7));
    }
}
