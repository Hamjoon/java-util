package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactSet_clear_7_SBTest {

    @Test
    public void testClear() {
        // Create a CompactSet and populate it
        CompactSet<String> set = new CompactSet<>();
        assertTrue(set.isEmpty());

        set.add("alpha");
        set.add("beta");
        set.add("gamma");

        // Verify that elements were added
        assertEquals(3, set.size());
        assertTrue(set.contains("alpha"));
        assertTrue(set.contains("beta"));
        assertTrue(set.contains("gamma"));

        // Clear the set
        set.clear();

        // After clear the set should be empty
        assertEquals(0, set.size());
        assertTrue(set.isEmpty());
        assertFalse(set.contains("alpha"));
        assertFalse(set.contains("beta"));
        assertFalse(set.contains("gamma"));

        // The iterator should have no elements
        assertFalse(set.iterator().hasNext());

        // Adding new elements after clear should work normally
        set.add("delta");
        assertEquals(1, set.size());
        assertTrue(set.contains("delta"));
        assertFalse(set.contains("alpha")); // still not present

        // Clearing an already empty set should remain empty and not throw
        set.clear();
        set.clear(); // second clear on empty set
        assertEquals(0, set.size());
        assertTrue(set.isEmpty());
    }
}
