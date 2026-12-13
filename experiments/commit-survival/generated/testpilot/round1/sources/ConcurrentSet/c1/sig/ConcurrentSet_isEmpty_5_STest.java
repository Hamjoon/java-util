package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentSet_isEmpty_5_STest {

    @Test
    public void testIsEmpty() {
        // Create an empty ConcurrentSet
        ConcurrentSet<String> set = new ConcurrentSet<>();

        // Initially the set should be empty
        assertTrue("Newly created set must be empty", set.isEmpty());

        // Add an element and verify the set is no longer empty
        set.add("element");
        assertFalse("Set should not be empty after adding an element", set.isEmpty());

        // Remove the element and verify the set becomes empty again
        set.remove("element");
        assertTrue("Set should be empty after removing the only element", set.isEmpty());

        // Add multiple elements and ensure isEmpty reflects the state correctly
        set.add("first");
        set.add("second");
        assertFalse("Set should not be empty after adding multiple elements", set.isEmpty());

        // Clear the set and verify emptiness
        set.clear();
        assertTrue("Set should be empty after clear()", set.isEmpty());
    }
}
