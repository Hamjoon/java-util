package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentSet_add_11_SBTest {

    @Test
    public void testAdd() {
        // Create a new ConcurrentSet instance
        ConcurrentSet<String> set = new ConcurrentSet<>();

        // Adding a new element should return true
        assertTrue("First addition of element should return true", set.add("element"));

        // Adding the same element again should return false (no duplicate)
        assertFalse("Second addition of the same element should return false", set.add("element"));

        // Adding a different element should again return true
        assertTrue("Adding a different element should return true", set.add("another"));

        // Verify that the set now contains both elements
        assertTrue("Set should contain the first element", set.contains("element"));
        assertTrue("Set should contain the second element", set.contains("another"));
    }
}
