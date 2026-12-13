package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentSet_isEmpty_5_SUTest {

    @Test
    public void testIsEmpty() {
        // A newly created ConcurrentSet should be empty
        ConcurrentSet<String> set = new ConcurrentSet<>();
        assertTrue("New set must be empty", set.isEmpty());

        // After adding an element, it should no longer be empty
        set.add("first");
        assertFalse("Set with one element must not be empty", set.isEmpty());

        // Removing the element should make it empty again
        set.remove("first");
        assertTrue("Set should be empty after removing the only element", set.isEmpty());

        // Add multiple elements and verify non‑empty state
        set.add("a");
        set.add("b");
        set.add("c");
        assertFalse("Set with multiple elements must not be empty", set.isEmpty());

        // Clear the set and verify it becomes empty
        set.clear();
        assertTrue("Set must be empty after clear()", set.isEmpty());
    }
}
