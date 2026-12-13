package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentSet_isEmpty_5_SBUTest {

    @Test
    public void testIsEmpty() {
        // Create an empty ConcurrentSet
        ConcurrentSet<String> set = new ConcurrentSet<>();

        // Initially it should be empty
        assertTrue("Newly created set should be empty", set.isEmpty());

        // Add an element and verify it is no longer empty
        set.add("first");
        assertFalse("Set should not be empty after adding an element", set.isEmpty());

        // Remove the element and verify it becomes empty again
        set.remove("first");
        assertTrue("Set should be empty after removing the only element", set.isEmpty());

        // Add multiple elements and verify non‑empty state
        set.addAll(java.util.Arrays.asList("a", "b", "c"));
        assertFalse("Set should not be empty after adding multiple elements", set.isEmpty());

        // Clear the set and verify emptiness
        set.clear();
        assertTrue("Set should be empty after clear()", set.isEmpty());
    }
}
