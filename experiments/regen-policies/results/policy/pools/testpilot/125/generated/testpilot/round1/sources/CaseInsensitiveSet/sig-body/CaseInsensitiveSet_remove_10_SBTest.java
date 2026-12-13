package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_remove_10_SBTest {

    @Test
    public void testRemove() {
        // Create a case‑insensitive set and populate it
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        assertTrue("first add should succeed", set.add("Hello"));
        assertTrue("second add should succeed", set.add("World"));
        // Adding the same word with different case must be ignored
        assertFalse("duplicate (different case) add should be ignored", set.add("hello"));
        assertEquals("set size should be 2 after adds", 2, set.size());

        // Remove an existing element using a different case
        boolean removed = set.remove("HELLO");
        assertTrue("remove should return true for an existing element", removed);
        assertFalse("set should no longer contain the removed element (any case)", set.contains("hello"));
        assertEquals("set size should decrement after successful removal", 1, set.size());

        // Attempt to remove a non‑existent element
        boolean notRemoved = set.remove("nonexistent");
        assertFalse("remove should return false when element is not present", notRemoved);
        assertEquals("set size should remain unchanged after failed removal", 1, set.size());
        assertTrue("remaining element should still be present", set.contains("World"));
    }
}
