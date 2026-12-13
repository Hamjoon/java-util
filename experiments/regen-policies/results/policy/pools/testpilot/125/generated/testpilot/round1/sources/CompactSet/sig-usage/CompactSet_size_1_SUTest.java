package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactSet_size_1_SUTest {

    @Test
    public void testSize() {
        // Create an empty CompactSet and verify its size is 0
        CompactSet<Integer> set = new CompactSet<>();
        assertEquals("Empty set should have size 0", 0, set.size());

        // Add a single element and verify size increments
        set.add(1);
        assertEquals("Set should have size 1 after adding one element", 1, set.size());

        // Add multiple distinct elements
        set.add(2);
        set.add(3);
        assertEquals("Set should have size 3 after adding three distinct elements", 3, set.size());

        // Adding a duplicate element must not change the size
        set.add(2);
        assertEquals("Adding a duplicate should not change size", 3, set.size());

        // Remove an element and verify size decrements
        set.remove(1);
        assertEquals("Set should have size 2 after removing one element", 2, set.size());

        // Clear the set and verify size returns to 0
        set.clear();
        assertEquals("Set should be empty after clear()", 0, set.size());
    }
}
