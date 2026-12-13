package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentSet_size_4_STest {

    @Test
    public void testSize() {
        // Create an empty ConcurrentSet
        ConcurrentSet<String> set = new ConcurrentSet<>();

        // Initially the size should be 0
        assertEquals("Empty set should have size 0", 0, set.size());

        // Add a single element and verify size increments
        set.add("alpha");
        assertEquals("Set should have size 1 after adding one element", 1, set.size());

        // Adding the same element again must not change the size
        set.add("alpha");
        assertEquals("Adding duplicate should not change size", 1, set.size());

        // Add a second distinct element
        set.add("beta");
        assertEquals("Set should have size 2 after adding a second distinct element", 2, set.size());

        // Remove one element and verify size decrements
        set.remove("alpha");
        assertEquals("Set should have size 1 after removing one element", 1, set.size());

        // Clear the set and verify size returns to 0
        set.clear();
        assertEquals("Set should have size 0 after clear()", 0, set.size());
    }
}
