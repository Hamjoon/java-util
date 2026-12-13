package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_remove_10_SUTest {

    @Test
    public void testRemove() {
        // Create a new case‑insensitive set and populate it
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        assertTrue(set.add("Hello"));
        assertTrue(set.add("World"));
        assertEquals(2, set.size());

        // Removing with different case should succeed and return true
        assertTrue("remove should succeed for case‑insensitive match", set.remove("hello"));
        assertEquals(1, set.size());
        assertFalse("set should no longer contain the removed element", set.contains("Hello"));

        // Removing the same element again should return false
        assertFalse("remove should return false when element is absent", set.remove("HELLO"));
        assertEquals(1, set.size());

        // Removing an element that was never added should return false
        assertFalse("remove should return false for non‑existent element", set.remove("nonexistent"));
        assertEquals(1, set.size());

        // Removing with a different type (e.g., Integer) should return false and not affect the set
        assertFalse("remove should return false for wrong type", set.remove(123));
        assertEquals(1, set.size());

        // Removing null should safely return false (no NPE)
        assertFalse("remove should return false for null", set.remove(null));
        assertEquals(1, set.size());

        // Finally, remove the remaining element and verify the set is empty
        assertTrue("remove should succeed for the remaining element", set.remove("WORLD"));
        assertTrue("set should be empty after removing all elements", set.isEmpty());
    }
}
