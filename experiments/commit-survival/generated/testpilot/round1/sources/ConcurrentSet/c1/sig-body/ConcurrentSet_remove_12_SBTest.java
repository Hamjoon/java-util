package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentSet_remove_12_SBTest {

    @Test
    public void testRemove() {
        // Create an empty ConcurrentSet
        ConcurrentSet<String> set = new ConcurrentSet<>();

        // Removing from an empty set should return false
        assertFalse(set.remove("foo"));

        // Add a couple of elements
        assertTrue(set.add("foo"));
        assertTrue(set.add("bar"));

        // Removing an existing element should return true
        assertTrue(set.remove("foo"));
        // The element should no longer be present
        assertFalse(set.contains("foo"));

        // Removing the same element again should return false
        assertFalse(set.remove("foo"));

        // Remove the second element
        assertTrue(set.remove("bar"));
        // The set should now be empty
        assertTrue(set.isEmpty());

        // Verify that null values are handled correctly
        assertTrue(set.add(null));
        assertTrue(set.contains(null));
        assertTrue(set.remove(null));
        assertFalse(set.contains(null));
    }
}
