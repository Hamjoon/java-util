package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactSet_clear_6_SBUTest {

    @Test
    public void testClear() {
        // Create a new CompactSet and verify it starts empty
        CompactSet<String> set = new CompactSet<>();
        assertTrue("Set should be empty initially", set.isEmpty());
        assertEquals("Initial size should be 0", 0, set.size());

        // Add a couple of elements
        set.add("alpha");
        set.add("beta");
        assertEquals("Size after adding two elements", 2, set.size());
        assertTrue("Set should contain 'alpha'", set.contains("alpha"));
        assertTrue("Set should contain 'beta'", set.contains("beta"));
        assertFalse("Set should not contain 'gamma'", set.contains("gamma"));

        // Clear the set
        set.clear();

        // Verify that the set is empty again
        assertTrue("Set should be empty after clear()", set.isEmpty());
        assertEquals("Size should be 0 after clear()", 0, set.size());
        assertFalse("Set should not contain 'alpha' after clear()", set.contains("alpha"));
        assertFalse("Set should not contain 'beta' after clear()", set.contains("beta"));

        // Ensure the set can be reused after clear
        set.add("gamma");
        assertEquals("Size should be 1 after adding post‑clear", 1, set.size());
        assertTrue("Set should contain 'gamma' after re‑adding", set.contains("gamma"));
    }
}
