package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactSet_isEmpty_2_SBUTest {

    @Test
    public void testIsEmpty() {
        // Create an empty CompactSet
        CompactSet<String> set = new CompactSet<>();

        // Initially the set should be empty
        assertTrue("Newly created set must be empty", set.isEmpty());

        // Add an element and verify it is no longer empty
        set.add("first");
        assertFalse("Set should not be empty after adding an element", set.isEmpty());

        // Remove the element and verify the set becomes empty again
        set.remove("first");
        assertTrue("Set should be empty after removing the only element", set.isEmpty());

        // Add multiple elements, clear the set and verify emptiness
        set.add("a");
        set.add("b");
        set.add("c");
        assertFalse("Set should not be empty after adding multiple elements", set.isEmpty());

        set.clear();
        assertTrue("Set should be empty after clear()", set.isEmpty());
    }
}
