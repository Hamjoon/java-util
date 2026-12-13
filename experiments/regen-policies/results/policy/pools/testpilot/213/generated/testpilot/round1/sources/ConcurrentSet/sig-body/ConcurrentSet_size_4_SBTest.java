package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentSet_size_4_SBTest {

    @Test
    public void testSize() {
        // Create an empty ConcurrentSet and verify its size is zero
        ConcurrentSet<String> set = new ConcurrentSet<>();
        assertEquals("Empty set should have size 0", 0, set.size());

        // Add three distinct elements and verify the size updates correctly
        set.add("alpha");
        set.add("beta");
        set.add("gamma");
        assertEquals("Set should contain 3 distinct elements", 3, set.size());

        // Adding a duplicate element must not change the size
        set.add("alpha");
        assertEquals("Adding a duplicate should not increase size", 3, set.size());

        // Remove one element and verify the size decreases
        set.remove("beta");
        assertEquals("After removal, size should be 2", 2, set.size());

        // Clear the set and ensure the size returns to zero
        set.clear();
        assertEquals("After clear, size should be 0", 0, set.size());
    }
}
