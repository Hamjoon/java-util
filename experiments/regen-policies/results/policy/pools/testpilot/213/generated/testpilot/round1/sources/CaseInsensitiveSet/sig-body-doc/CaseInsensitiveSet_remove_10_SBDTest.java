package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_remove_10_SBDTest {

    @Test
    public void testRemove() {
        // Create a new CaseInsensitiveSet and populate it with mixed types
        CaseInsensitiveSet set = new CaseInsensitiveSet();
        assertTrue(set.add("Hello"));
        assertTrue(set.add("World"));
        assertTrue(set.add(42)); // non‑String element

        // Verify initial size
        assertEquals(3, set.size());

        // Remove using a different case – should succeed and be case‑insensitive
        assertTrue(set.remove("hello"));
        // After removal, size should decrease
        assertEquals(2, set.size());
        // The original "Hello" entry must no longer be present
        assertFalse(set.contains("Hello"));
        // Removing the same element again should return false
        assertFalse(set.remove("HELLO"));

        // Removing a non‑String element works like a normal Set
        assertTrue(set.remove(42));
        assertEquals(1, set.size());
        assertFalse(set.contains(42));

        // Attempt to remove a String that was never added – should return false
        assertFalse(set.remove("nonexistent"));
        // The remaining element ("World") should still be present
        assertTrue(set.contains("World"));
    }
}
