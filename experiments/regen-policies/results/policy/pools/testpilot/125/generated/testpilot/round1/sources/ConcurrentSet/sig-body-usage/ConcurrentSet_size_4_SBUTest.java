package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentSet_size_4_SBUTest {

    @Test
    public void testSize() {
        // Create an empty ConcurrentSet and verify its size is 0
        ConcurrentSet<String> set = new ConcurrentSet<>();
        assertEquals("Empty set should have size 0", 0, set.size());

        // Add a single element and verify size increments
        set.add("first");
        assertEquals("Set should have size 1 after adding one element", 1, set.size());

        // Add a second distinct element
        set.add("second");
        assertEquals("Set should have size 2 after adding a second distinct element", 2, set.size());

        // Adding a duplicate element must not change the size
        set.add("first");
        assertEquals("Adding a duplicate should not change size", 2, set.size());

        // Remove an existing element and verify size decrements
        set.remove("first");
        assertEquals("Set should have size 1 after removing one element", 1, set.size());

        // Clear the set and verify size returns to 0
        set.clear();
        assertEquals("Cleared set should have size 0", 0, set.size());
    }
}
