package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentSet_isEmpty_5_SUTest {

    @Test
    public void testIsEmpty() {
        // Create a fresh ConcurrentSet – it should report empty.
        ConcurrentSet<String> set = new ConcurrentSet<>();
        assertTrue("A newly created set must be empty", set.isEmpty());

        // Add an element and verify that the set is no longer empty.
        set.add("first");
        assertFalse("Set should not be empty after adding an element", set.isEmpty());

        // Remove the element and confirm the set is empty again.
        set.remove("first");
        assertTrue("Set should be empty after removing its only element", set.isEmpty());
    }
}
