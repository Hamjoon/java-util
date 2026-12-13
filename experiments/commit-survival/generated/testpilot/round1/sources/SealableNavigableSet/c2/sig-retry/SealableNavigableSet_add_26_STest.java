package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.TreeSet;
import java.util.NavigableSet;

/**
 * Tests for {@link SealableNavigableSet#add(Object)}.
 */
public class SealableNavigableSet_add_26_STest {

    @Test
    public void testAdd() {
        // Create a mutable SealableNavigableSet backed by a TreeSet
        NavigableSet<Integer> backing = new TreeSet<>();
        SealableNavigableSet<Integer> set = new SealableNavigableSet<Integer>(backing);

        // Adding a new element should succeed and increase the size
        assertTrue("First add should return true", set.add(42));
        assertTrue("Set should contain the added element", set.contains(42));
        assertEquals("Size should be 1 after first add", 1, set.size());

        // Adding the same element again should return false and not change the size
        assertFalse("Adding duplicate should return false", set.add(42));
        assertEquals("Size should remain 1 after duplicate add", 1, set.size());

        // Seal the set – further modifications must be prohibited
        // The sealing operation is provided via the static helper method.
        SealableNavigableSet.seal(set);

        // After sealing, any attempt to add must throw IllegalStateException
        try {
            set.add(99);
            fail("Expected IllegalStateException when adding to a sealed set");
        } catch (IllegalStateException expected) {
            // expected path
        }

        // Verify that the set content is unchanged after the failed add
        assertTrue("Set should still contain the original element", set.contains(42));
        assertFalse("Set should not contain the element that was attempted to be added after sealing", set.contains(99));
        assertEquals("Size should still be 1 after attempted add on sealed set", 1, set.size());
    }
}
