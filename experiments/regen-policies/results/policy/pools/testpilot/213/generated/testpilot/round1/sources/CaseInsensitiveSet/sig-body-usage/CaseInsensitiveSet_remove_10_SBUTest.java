package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_remove_10_SBUTest {

    @Test
    public void testRemove() {
        // Create a case‑insensitive set and add an element
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        assertTrue("Element should be added", set.add("Hello"));

        // Verify that the element is present regardless of case
        assertTrue("Set should contain 'hello' (case‑insensitive)", set.contains("hello"));
        assertTrue("Set should contain 'HELLO' (case‑insensitive)", set.contains("HELLO"));

        // Remove using a different case – should succeed and return true
        boolean removed = set.remove("hElLo");
        assertTrue("remove should return true for an existing element (case‑insensitive)", removed);
        assertFalse("Set should no longer contain the element after removal", set.contains("hello"));

        // Attempt to remove a non‑existent element – should return false
        assertFalse("remove should return false when element is not present", set.remove("world"));

        // Removing the same element again should also return false
        assertFalse("remove should return false when element has already been removed", set.remove("HELLO"));
    }
}
