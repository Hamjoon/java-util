package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentSet_size_4_SBUTest {

    @Test
    public void testSize() {
        // Create an empty ConcurrentSet and verify initial size
        ConcurrentSet<String> set = new ConcurrentSet<>();
        assertEquals("Initial size should be 0", 0, set.size());

        // Add two distinct elements and verify size increments correctly
        set.add("alpha");
        set.add("beta");
        assertEquals("Size after adding two distinct elements", 2, set.size());

        // Adding a duplicate element must not change the size
        set.add("alpha");
        assertEquals("Size should remain unchanged after adding duplicate", 2, set.size());

        // Remove an element and verify size decrements
        set.remove("alpha");
        assertEquals("Size after removing one element", 1, set.size());

        // Clear the set and verify size returns to zero
        set.clear();
        assertEquals("Size after clear should be 0", 0, set.size());
    }
}
