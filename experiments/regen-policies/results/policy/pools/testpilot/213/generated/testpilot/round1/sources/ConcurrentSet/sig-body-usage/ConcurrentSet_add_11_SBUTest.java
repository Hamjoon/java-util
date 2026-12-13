package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentSet_add_11_SBUTest {

    @Test
    public void testAdd() {
        // Create a fresh ConcurrentSet
        ConcurrentSet<String> set = new ConcurrentSet<>();

        // Adding a new element should return true
        assertTrue("First insertion of \"first\" should succeed", set.add("first"));
        // Adding the same element again should return false (no change)
        assertFalse("Second insertion of duplicate \"first\" should fail", set.add("first"));

        // Adding null for the first time should succeed
        assertTrue("First insertion of null should succeed", set.add(null));
        // Adding null again should return false
        assertFalse("Second insertion of duplicate null should fail", set.add(null));

        // Verify that the set contains the expected elements
        assertTrue("Set should contain \"first\"", set.contains("first"));
        assertTrue("Set should contain null", set.contains(null));

        // Verify the size reflects only the unique elements added
        assertEquals("Set should contain exactly two unique elements", 2, set.size());
    }
}
