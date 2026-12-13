package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactSet_size_2_SUTest {

    @Test
    public void testSize() {
        // Create an empty CompactSet and verify its initial size
        CompactSet<String> set = new CompactSet<>();
        assertEquals("Initial size should be 0", 0, set.size());

        // Add a single element and verify size increments
        set.add("a");
        assertEquals("Size should be 1 after adding one element", 1, set.size());

        // Add more elements
        set.add("b");
        set.add("c");
        assertEquals("Size should be 3 after adding three distinct elements", 3, set.size());

        // Adding a duplicate element must not change the size
        set.add("a");
        assertEquals("Size should remain 3 when adding a duplicate element", 3, set.size());

        // Remove an element and verify size decrements
        set.remove("b");
        assertEquals("Size should be 2 after removing one element", 2, set.size());

        // Clear the set and verify size returns to 0
        set.clear();
        assertEquals("Size should be 0 after clearing the set", 0, set.size());
    }
}
