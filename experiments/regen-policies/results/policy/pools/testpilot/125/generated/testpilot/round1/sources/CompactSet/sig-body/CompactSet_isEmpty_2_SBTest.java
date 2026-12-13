package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactSet_isEmpty_2_SBTest {

    @Test
    public void testIsEmpty() {
        // Create an empty CompactSet
        CompactSet<Integer> set = new CompactSet<>();

        // Initially the set should be empty
        assertTrue("Newly created set must be empty", set.isEmpty());

        // Add an element and verify the set is no longer empty
        set.add(42);
        assertFalse("Set should not be empty after adding an element", set.isEmpty());

        // Remove the element (clear the set) and verify it is empty again
        set.clear();
        assertTrue("Set should be empty after clear()", set.isEmpty());
    }
}
