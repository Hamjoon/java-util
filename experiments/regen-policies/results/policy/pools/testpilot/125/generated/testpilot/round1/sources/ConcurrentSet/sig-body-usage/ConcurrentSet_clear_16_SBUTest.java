package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentSet_clear_16_SBUTest {

    @Test
    public void testClear() {
        // Create a ConcurrentSet and populate it
        ConcurrentSet<Integer> set = new ConcurrentSet<>();
        assertTrue("Set should start empty", set.isEmpty());

        // Add several elements
        set.add(10);
        set.add(20);
        set.add(30);
        assertEquals("Set should contain 3 elements after adds", 3, set.size());
        assertTrue(set.contains(10));
        assertTrue(set.contains(20));
        assertTrue(set.contains(30));

        // Clear the set
        set.clear();

        // Verify that the set is now empty
        assertTrue("Set should be empty after clear()", set.isEmpty());
        assertEquals("Size should be 0 after clear()", 0, set.size());
        assertFalse("Set should not contain any previous element after clear()", set.contains(10));
        assertFalse(set.contains(20));
        assertFalse(set.contains(30));

        // Clear an already empty set – should remain empty and not throw
        set.clear();
        assertTrue("Set should remain empty after second clear()", set.isEmpty());
        assertEquals(0, set.size());

        // Verify that the set can be reused after clear
        set.add(40);
        assertEquals("Set should contain 1 element after adding post‑clear", 1, set.size());
        assertTrue(set.contains(40));
        assertFalse(set.contains(10));
    }
}
