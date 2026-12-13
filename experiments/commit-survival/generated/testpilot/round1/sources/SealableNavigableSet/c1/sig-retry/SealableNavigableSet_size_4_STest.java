package com.cedarsoftware.util;

import org.junit.Test;

import java.util.TreeSet;

import static org.junit.Assert.*;

public class SealableNavigableSet_size_4_STest {

    @Test
    public void testSize() {
        // Create an empty SealableNavigableSet backed by a TreeSet and verify its initial size
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(new TreeSet<>());
        assertEquals("Empty set should have size 0", 0, set.size());

        // Add a few elements and verify the size updates correctly
        set.add(10);
        set.add(20);
        set.add(30);
        assertEquals("Set should contain three elements", 3, set.size());

        // Adding a duplicate element should not change the size
        set.add(20);
        assertEquals("Adding a duplicate should not increase size", 3, set.size());

        // Seal the set (makes it immutable) and verify size remains unchanged
        set.seal();
        assertEquals("Sealed set should retain its size", 3, set.size());

        // Ensure that size is still correct after attempting a prohibited modification
        try {
            set.add(40);
            fail("Expected UnsupportedOperationException when adding to a sealed set");
        } catch (UnsupportedOperationException ignored) {
            // Expected exception
        }
        assertEquals("Size should remain unchanged after failed add on sealed set", 3, set.size());
    }
}
