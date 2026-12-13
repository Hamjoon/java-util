package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactSet_isEmpty_3_SBTest {

    @Test
    public void testIsEmpty() {
        // Create an empty CompactSet
        CompactSet<String> set = new CompactSet<>();

        // Initially the set should be empty
        assertTrue("Newly created set must be empty", set.isEmpty());

        // Add an element and verify the set is no longer empty
        set.add("element");
        assertFalse("Set should not be empty after adding an element", set.isEmpty());

        // Remove the element and verify the set becomes empty again
        set.remove("element");
        assertTrue("Set should be empty after removing the only element", set.isEmpty());
    }
}
