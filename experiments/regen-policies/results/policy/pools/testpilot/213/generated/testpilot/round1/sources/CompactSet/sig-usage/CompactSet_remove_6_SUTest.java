package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactSet_remove_6_SUTest {

    @Test
    public void testRemove() {
        // Create a CompactSet and populate it
        CompactSet<String> set = new CompactSet<>();
        assertTrue(set.isEmpty());

        // Add several elements, including a null
        assertTrue(set.add("alpha"));
        assertTrue(set.add("beta"));
        assertTrue(set.add("gamma"));
        assertTrue(set.add(null));

        // Verify size and contents
        assertEquals(4, set.size());
        assertTrue(set.contains("alpha"));
        assertTrue(set.contains("beta"));
        assertTrue(set.contains("gamma"));
        assertTrue(set.contains(null));

        // Remove an existing non‑null element
        assertTrue("remove should return true for existing element", set.remove("beta"));
        assertEquals(3, set.size());
        assertFalse(set.contains("beta"));

        // Attempt to remove a non‑existent element
        assertFalse("remove should return false when element is absent", set.remove("delta"));
        assertEquals(3, set.size());

        // Remove the null element
        assertTrue("remove should handle null correctly", set.remove(null));
        assertEquals(2, set.size());
        assertFalse(set.contains(null));

        // Remove remaining elements to empty the set
        assertTrue(set.remove("alpha"));
        assertTrue(set.remove("gamma"));
        assertTrue(set.isEmpty());

        // Removing from an empty set should return false
        assertFalse(set.remove("alpha"));
    }
}
