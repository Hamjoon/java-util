package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactSet_isEmpty_2_SUTest {

    @Test
    public void testIsEmpty() {
        // Create an empty CompactSet
        CompactSet<Integer> set = new CompactSet<>();

        // Initially the set should be empty
        assertTrue("Newly created set must be empty", set.isEmpty());

        // Add a single element and verify it is no longer empty
        set.add(42);
        assertFalse("Set should not be empty after adding an element", set.isEmpty());

        // Remove the element and verify the set becomes empty again
        set.remove(42);
        assertTrue("Set should be empty after removing the only element", set.isEmpty());

        // Add multiple elements
        set.add(1);
        set.add(2);
        set.add(3);
        assertFalse("Set should not be empty after adding multiple elements", set.isEmpty());

        // Clear the set and verify it is empty
        set.clear();
        assertTrue("Set should be empty after clear()", set.isEmpty());
    }
}
