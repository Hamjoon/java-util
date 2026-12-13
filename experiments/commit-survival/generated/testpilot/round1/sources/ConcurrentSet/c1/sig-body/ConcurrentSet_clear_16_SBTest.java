package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentSet_clear_16_SBTest {

    @Test
    public void testClear() {
        // Create a ConcurrentSet and populate it with several elements
        ConcurrentSet<String> set = new ConcurrentSet<>();
        assertTrue("Set should start empty", set.isEmpty());

        set.add("alpha");
        set.add("beta");
        set.add("gamma");

        // Verify that the elements were added
        assertEquals("Set should contain 3 elements", 3, set.size());
        assertTrue("Set should contain 'alpha'", set.contains("alpha"));
        assertTrue("Set should contain 'beta'", set.contains("beta"));
        assertTrue("Set should contain 'gamma'", set.contains("gamma"));

        // Clear the set
        set.clear();

        // After clear, the set must be empty and size must be zero
        assertTrue("Set should be empty after clear", set.isEmpty());
        assertEquals("Size should be 0 after clear", 0, set.size());

        // The previously added elements must no longer be present
        assertFalse("Set should not contain 'alpha' after clear", set.contains("alpha"));
        assertFalse("Set should not contain 'beta' after clear", set.contains("beta"));
        assertFalse("Set should not contain 'gamma' after clear", set.contains("gamma"));

        // Adding new elements after clear should work normally
        set.add("delta");
        assertEquals("Set should contain 1 element after adding post‑clear", 1, set.size());
        assertTrue("Set should contain 'delta' after adding post‑clear", set.contains("delta"));
    }
}
