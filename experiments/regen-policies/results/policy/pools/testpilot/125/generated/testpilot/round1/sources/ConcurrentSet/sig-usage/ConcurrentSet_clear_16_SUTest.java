package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentSet_clear_16_SUTest {

    @Test
    public void testClear() {
        // Create a new ConcurrentSet and populate it
        ConcurrentSet<Integer> set = new ConcurrentSet<>();
        assertTrue("Set should start empty", set.isEmpty());
        assertEquals("Initial size should be 0", 0, set.size());

        // Add several elements
        set.add(1);
        set.add(2);
        set.add(3);
        assertEquals("Size after adds should be 3", 3, set.size());
        assertTrue("Set should contain 1", set.contains(1));
        assertTrue("Set should contain 2", set.contains(2));
        assertTrue("Set should contain 3", set.contains(3));

        // Clear the set
        set.clear();

        // Verify that the set is now empty
        assertTrue("Set should be empty after clear", set.isEmpty());
        assertEquals("Size after clear should be 0", 0, set.size());
        assertFalse("Set should not contain 1 after clear", set.contains(1));
        assertFalse("Set should not contain 2 after clear", set.contains(2));
        assertFalse("Set should not contain 3 after clear", set.contains(3));

        // Calling clear on an already empty set should remain a no‑op and not throw
        set.clear();
        assertTrue("Set should still be empty after second clear", set.isEmpty());
        assertEquals("Size should still be 0 after second clear", 0, set.size());
    }
}
