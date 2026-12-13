package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableSet;
import com.cedarsoftware.util.Sealable;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableSet_remove_11_STest {

    @Test
    public void testRemove() {
        // Create a SealableSet and populate it
        SealableSet set = new SealableSet();
        assertTrue(set.add(1));
        assertTrue(set.add(2));
        assertTrue(set.add(3));
        assertEquals(3, set.size());

        // Remove an existing element – should return true and shrink the set
        boolean removed = set.remove(2);
        assertTrue("Existing element should be removed", removed);
        assertEquals(2, set.size());
        assertFalse("Removed element should no longer be present", set.contains(2));

        // Attempt to remove a non‑existing element – should return false and leave size unchanged
        boolean notRemoved = set.remove(99);
        assertFalse("Non‑existing element removal should return false", notRemoved);
        assertEquals(2, set.size());

        // Seal the set – further modifications must be prohibited
        ((Sealable) set).seal();

        // Removing after sealing must throw IllegalStateException
        try {
            set.remove(1);
            fail("Expected IllegalStateException when removing from a sealed set");
        } catch (IllegalStateException expected) {
            // expected exception
        }

        // Verify the set remains unchanged after the failed removal attempt
        assertEquals(2, set.size());
        assertTrue(set.contains(1));
        assertTrue(set.contains(3));
    }
}
