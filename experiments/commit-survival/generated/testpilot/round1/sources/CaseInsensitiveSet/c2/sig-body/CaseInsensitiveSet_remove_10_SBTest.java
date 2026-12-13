package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_remove_10_SBTest {

    @Test
    public void testRemove() {
        // Create an empty case‑insensitive set
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        assertTrue("Set should start empty", set.isEmpty());

        // Add two distinct values (different cases are treated as the same key)
        assertTrue(set.add("Apple"));
        assertTrue(set.add("Banana"));
        assertEquals("Set should contain two elements", 2, set.size());

        // Remove an element using a different case – should succeed and shrink the set
        boolean firstRemoval = set.remove("apple");
        assertTrue("Removing existing element with different case must return true", firstRemoval);
        assertEquals("Set size should decrease after successful removal", 1, set.size());
        assertFalse("Removed element must no longer be present", set.contains("Apple"));

        // Attempt to remove the same logical element again – must return false and leave size unchanged
        boolean secondRemoval = set.remove("APPLE");
        assertFalse("Removing a non‑existent element must return false", secondRemoval);
        assertEquals("Set size must remain unchanged after failed removal", 1, set.size());

        // Remove the remaining element with exact case – should succeed and empty the set
        assertTrue("Removing the last element must return true", set.remove("Banana"));
        assertTrue("Set should be empty after removing all elements", set.isEmpty());

        // Removing from an empty set must return false
        assertFalse("Removing from an empty set must return false", set.remove("Banana"));
    }
}
