package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactSet_remove_6_STest {

    @Test
    public void testRemove() {
        // Create a CompactSet and populate it with distinct values
        CompactSet<String> set = new CompactSet<>();
        assertTrue(set.add("alpha"));
        assertTrue(set.add("beta"));
        assertTrue(set.add("gamma"));
        assertTrue(set.add(null)); // CompactSet supports null entries

        // Verify initial size
        assertEquals(4, set.size());

        // Remove an element that exists – should return true and actually remove it
        assertTrue("Removing existing element should return true", set.remove("beta"));
        assertFalse("Set should no longer contain the removed element", set.contains("beta"));
        assertEquals(3, set.size());

        // Attempt to remove the same element again – should return false
        assertFalse("Removing a non‑present element should return false", set.remove("beta"));
        assertEquals(3, set.size());

        // Remove null – should succeed and shrink the set
        assertTrue("Removing null (present) should return true", set.remove(null));
        assertFalse("Set should no longer contain null", set.contains(null));
        assertEquals(2, set.size());

        // Remove the remaining elements
        assertTrue(set.remove("alpha"));
        assertTrue(set.remove("gamma"));
        assertEquals(0, set.size());

        // Removing from an empty set should return false
        assertFalse("Removing from an empty set should return false", set.remove("delta"));
    }
}
