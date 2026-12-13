package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.TreeSet;
import java.util.NavigableSet;

/**
 * Tests for {@link SealableNavigableSet#size()}.
 */
public class SealableNavigableSet_size_4_STest {

    @Test
    public void testSize() {
        // Create a backing NavigableSet and wrap it with SealableNavigableSet
        NavigableSet<Integer> backing = new TreeSet<>();
        // SealableNavigableSet in this library is a raw type (no generic parameters)
        SealableNavigableSet set = new SealableNavigableSet(backing);

        // Initially empty
        assertEquals("Size of newly created set should be 0", 0, set.size());

        // Add three elements
        assertTrue(set.add(1));
        assertTrue(set.add(2));
        assertTrue(set.add(3));
        assertEquals("Size after adding three distinct elements", 3, set.size());

        // Remove one element
        assertTrue(set.remove(2));
        assertEquals("Size after removing one element", 2, set.size());

        // Seal the set – further modifications should be prohibited
        // The seal operation is defined in the Sealable interface; cast to that interface to invoke it
        ((Sealable) set).seal();

        // Size must stay the same after sealing
        assertEquals("Size after sealing should remain unchanged", 2, set.size());

        // Attempt to add after sealing should throw UnsupportedOperationException
        try {
            set.add(4);
            fail("Expected UnsupportedOperationException when adding to a sealed set");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Size must still be unchanged
        assertEquals("Size after failed add on sealed set", 2, set.size());
    }
}
