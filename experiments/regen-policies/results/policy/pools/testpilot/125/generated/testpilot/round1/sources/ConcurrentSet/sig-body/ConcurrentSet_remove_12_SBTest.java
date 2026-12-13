package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentSet_remove_12_SBTest {

    @Test
    public void testRemove() {
        // Create a ConcurrentSet and populate it with distinct elements
        ConcurrentSet<String> set = new ConcurrentSet<>();
        assertTrue(set.add("alpha"));
        assertTrue(set.add("beta"));
        assertTrue(set.add("gamma"));

        // Verify initial size
        assertEquals(3, set.size());

        // Remove an element that is present – should return true
        assertTrue("Removing an existing element must return true", set.remove("beta"));
        // The element must no longer be contained in the set
        assertFalse("Removed element must no longer be present", set.contains("beta"));
        // Size must have decreased by one
        assertEquals(2, set.size());

        // Attempt to remove the same element again – should return false
        assertFalse("Removing a non‑existent element must return false", set.remove("beta"));

        // Remove another existing element
        assertTrue(set.remove("alpha"));
        assertFalse(set.contains("alpha"));
        assertEquals(1, set.size());

        // Removing an element that was never added must also return false
        assertFalse(set.remove("delta"));

        // Finally, remove the last remaining element and verify the set is empty
        assertTrue(set.remove("gamma"));
        assertTrue(set.isEmpty());
    }
}
