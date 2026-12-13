package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentSet_clear_16_STest {

    @Test
    public void testClear() {
        // Create a new ConcurrentSet and verify it starts empty
        ConcurrentSet<String> set = new ConcurrentSet<>();
        assertTrue("Set should be empty initially", set.isEmpty());
        assertEquals("Initial size should be 0", 0, set.size());

        // Populate the set with a few elements
        set.add("alpha");
        set.add("beta");
        set.add("gamma");
        assertEquals("Size after adds should be 3", 3, set.size());
        assertTrue("Set should contain 'alpha'", set.contains("alpha"));
        assertTrue("Set should contain 'beta'", set.contains("beta"));
        assertTrue("Set should contain 'gamma'", set.contains("gamma"));

        // Clear the set
        set.clear();

        // After clear the set must be empty and size zero
        assertTrue("Set should be empty after clear", set.isEmpty());
        assertEquals("Size should be 0 after clear", 0, set.size());
        assertFalse("Iterator should have no elements after clear", set.iterator().hasNext());

        // Verify that the set can be reused after clear
        set.add("delta");
        assertEquals("Size should be 1 after adding post‑clear", 1, set.size());
        assertTrue("Set should contain 'delta' after re‑add", set.contains("delta"));
    }
}
