package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_remove_10_SBTest {

    @Test
    public void testRemove() {
        // Create a case‑insensitive set and populate it
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        set.add("Banana");
        set.add("Cherry");
        assertEquals("Initial size should be 3", 3, set.size());

        // Remove an element using the exact case – should succeed
        boolean removed = set.remove("Banana");
        assertTrue("Removing existing element with exact case must return true", removed);
        assertEquals("Size must decrease after successful removal", 2, set.size());
        assertFalse("Set must no longer contain the removed element", set.contains("Banana"));

        // Remove an element using a different case – should also succeed
        removed = set.remove("apple");
        assertTrue("Removing existing element with different case must return true", removed);
        assertEquals("Size must decrease after case‑insensitive removal", 1, set.size());
        assertFalse("Set must no longer contain the removed element (case‑insensitive)", set.contains("Apple"));

        // Attempt to remove a non‑existent element – should return false and not change size
        removed = set.remove("Durian");
        assertFalse("Removing a non‑existent element must return false", removed);
        assertEquals("Size must remain unchanged after failed removal", 1, set.size());

        // Attempt to remove null – should return false and not change size
        removed = set.remove(null);
        assertFalse("Removing null must return false", removed);
        assertEquals("Size must remain unchanged after null removal attempt", 1, set.size());
    }
}
