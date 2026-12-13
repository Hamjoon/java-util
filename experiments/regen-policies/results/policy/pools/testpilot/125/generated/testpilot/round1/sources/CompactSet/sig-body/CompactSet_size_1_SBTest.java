package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactSet_size_1_SBTest {

    @Test
    public void testSize() {
        // Create an empty CompactSet and verify its initial size
        CompactSet<Integer> set = new CompactSet<>();
        assertEquals("Initial size should be 0", 0, set.size());

        // Add three distinct elements and verify the size increments correctly
        set.add(1);
        set.add(2);
        set.add(3);
        assertEquals("Size after adding three distinct elements should be 3", 3, set.size());

        // Adding a duplicate element must not change the size
        set.add(2);
        assertEquals("Size should remain 3 after adding a duplicate element", 3, set.size());

        // Remove an element and verify the size decrements
        set.remove(1);
        assertEquals("Size should be 2 after removing one element", 2, set.size());

        // Clear the set and verify the size returns to 0
        set.clear();
        assertEquals("Size should be 0 after clearing the set", 0, set.size());
    }
}
