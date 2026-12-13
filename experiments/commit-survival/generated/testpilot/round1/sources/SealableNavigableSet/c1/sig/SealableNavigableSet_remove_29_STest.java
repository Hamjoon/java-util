package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.TreeSet;

public class SealableNavigableSet_remove_29_STest {

    @Test
    public void testRemove() {
        // create a mutable SealableNavigableSet with some elements
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(new TreeSet<>());
        set.add(1);
        set.add(2);
        set.add(3);

        // remove an existing element
        assertTrue("Existing element should be removed", set.remove(2));
        assertFalse("Removed element should no longer be present", set.contains(2));
        assertEquals("Size should reflect removal", 2, set.size());

        // attempt to remove a non‑existing element
        assertFalse("Removing a non‑existing element should return false", set.remove(99));

        // seal the set and verify that further removals are prohibited
        set.seal();
        try {
            set.remove(1);
            fail("Expected IllegalStateException when removing from a sealed set");
        } catch (IllegalStateException expected) {
            // expected exception
        }

        // ensure the set remains unchanged after the failed removal attempt
        assertTrue("Element 1 should still be present after failed removal", set.contains(1));
        assertEquals("Size should remain unchanged after failed removal", 2, set.size());
    }
}
