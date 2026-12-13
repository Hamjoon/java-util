package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentSet_clear_16_SBTest {

    @Test
    public void testClear() {
        // Create a new ConcurrentSet and verify it starts empty
        ConcurrentSet<String> set = new ConcurrentSet<>();
        assertTrue("Set should be empty initially", set.isEmpty());
        assertEquals("Initial size should be 0", 0, set.size());

        // Populate the set with a few distinct elements
        set.add("alpha");
        set.add("beta");
        set.add("gamma");

        // Verify the elements were added correctly
        assertEquals("Size after adds should be 3", 3, set.size());
        assertTrue("Set should contain 'alpha'", set.contains("alpha"));
        assertTrue("Set should contain 'beta'", set.contains("beta"));
        assertTrue("Set should contain 'gamma'", set.contains("gamma"));
        assertFalse("Set should not contain 'delta' yet", set.contains("delta"));

        // Clear the set
        set.clear();

        // After clear, the set must be empty and contain no elements
        assertTrue("Set should be empty after clear", set.isEmpty());
        assertEquals("Size after clear should be 0", 0, set.size());
        assertFalse("Set should not contain 'alpha' after clear", set.contains("alpha"));
        assertFalse("Set should not contain 'beta' after clear", set.contains("beta"));
        assertFalse("Set should not contain 'gamma' after clear", set.contains("gamma"));

        // Verify that the set can be reused after clearing
        set.add("delta");
        assertEquals("Size after re‑adding should be 1", 1, set.size());
        assertTrue("Set should contain 'delta' after re‑adding", set.contains("delta"));
    }
}
