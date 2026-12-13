package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentSet_add_11_STest {

    @Test
    public void testAdd() {
        // Create an empty ConcurrentSet
        ConcurrentSet<String> set = new ConcurrentSet<>();

        // Adding a new element should return true and the element must be present
        assertTrue("First add should succeed", set.add("first"));
        assertTrue("Set should contain the added element", set.contains("first"));
        assertEquals("Size should be 1 after first add", 1, set.size());

        // Adding a different element should also succeed
        assertTrue("Second distinct add should succeed", set.add("second"));
        assertTrue("Set should contain the second element", set.contains("second"));
        assertEquals("Size should be 2 after adding two distinct elements", 2, set.size());

        // Adding an element that already exists must return false and not change the size
        assertFalse("Adding a duplicate element should return false", set.add("first"));
        assertEquals("Size should remain 2 after duplicate add", 2, set.size());

        // Verify that the set still contains both original elements
        assertTrue("Set should still contain the first element", set.contains("first"));
        assertTrue("Set should still contain the second element", set.contains("second"));
    }
}
