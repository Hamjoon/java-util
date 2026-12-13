package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactSet_remove_6_SBUTest {

    @Test
    public void testRemove() {
        // Create a new CompactSet and populate it
        CompactSet<String> set = new CompactSet<>();
        assertTrue(set.add("alpha"));
        assertTrue(set.add("beta"));
        assertTrue(set.add("gamma"));

        // Verify initial size
        assertEquals(3, set.size());

        // Remove an existing element – should return true
        assertTrue("Removing an existing element must return true", set.remove("beta"));
        // Element must no longer be present
        assertFalse(set.contains("beta"));
        // Size must be decremented
        assertEquals(2, set.size());

        // Attempt to remove a non‑existent element – should return false
        assertFalse("Removing a non‑existent element must return false", set.remove("delta"));
        // Size must remain unchanged
        assertEquals(2, set.size());

        // Remove another existing element
        assertTrue(set.remove("alpha"));
        assertFalse(set.contains("alpha"));
        assertEquals(1, set.size());

        // Removing the last element
        assertTrue(set.remove("gamma"));
        assertFalse(set.contains("gamma"));
        assertEquals(0, set.size());

        // Removing from an empty set must return false
        assertFalse(set.remove("any"));

        // Verify that adding the same element twice does not create duplicates
        assertTrue(set.add("zeta"));
        assertFalse(set.add("zeta")); // second add returns false because it's already present
        assertEquals(1, set.size());

        // Remove the duplicated element – first call returns true, second returns false
        assertTrue(set.remove("zeta"));
        assertFalse(set.remove("zeta"));
        assertEquals(0, set.size());
    }
}
