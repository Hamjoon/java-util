package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_clear_15_SDUTest {

    @Test
    public void testClear() {
        // Arrange: create a case‑insensitive set and populate it
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        assertTrue(set.isEmpty());

        // Add elements with varying case to verify case‑insensitive handling
        set.add("Hello");
        set.add("world");
        set.add("HELLO"); // duplicate of "Hello" in different case

        // Verify that the set contains only two distinct elements
        assertEquals(2, set.size());
        assertTrue(set.contains("hello"));
        assertTrue(set.contains("WORLD"));
        assertFalse(set.contains("foo"));

        // Act: clear the set
        set.clear();

        // Assert: the set should be empty and contain no elements
        assertEquals(0, set.size());
        assertTrue(set.isEmpty());
        assertFalse(set.contains("hello"));
        assertFalse(set.contains("world"));
    }
}
