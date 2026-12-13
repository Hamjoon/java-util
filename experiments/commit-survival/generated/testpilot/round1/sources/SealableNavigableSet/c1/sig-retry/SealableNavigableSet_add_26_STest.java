package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import com.cedarsoftware.util.Sealable;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.TreeSet;

public class SealableNavigableSet_add_26_STest {

    @Test
    public void testAdd() {
        // Create a SealableNavigableSet backed by a TreeSet
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(new TreeSet<Integer>());

        // Adding a new element should succeed and return true
        boolean addedFirst = set.add(42);
        assertTrue("First add should return true", addedFirst);
        assertTrue("Set should contain the added element", set.contains(42));

        // Adding the same element again should return false (no change)
        boolean addedDuplicate = set.add(42);
        assertFalse("Adding a duplicate should return false", addedDuplicate);
        assertEquals("Set size should remain 1 after duplicate add", 1, set.size());

        // Seal the set to make it immutable
        ((Sealable) set).seal();

        // After sealing, any attempt to add should throw IllegalStateException
        try {
            set.add(99);
            fail("Adding to a sealed set should throw IllegalStateException");
        } catch (IllegalStateException expected) {
            // expected exception
        }

        // Verify that the set still only contains the original element
        assertTrue("Sealed set should still contain the original element", set.contains(42));
        assertEquals("Sealed set size should remain unchanged", 1, set.size());
    }
}
