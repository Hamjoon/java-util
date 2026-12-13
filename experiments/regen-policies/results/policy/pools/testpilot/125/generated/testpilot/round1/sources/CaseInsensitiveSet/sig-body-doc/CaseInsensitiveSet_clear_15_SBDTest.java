package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_clear_15_SBDTest {

    @Test
    public void testClear() {
        // Arrange: create a set and populate it with a few values
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Hello");
        set.add("World");
        set.add("HELLO"); // duplicate in different case, should not increase size

        // Pre‑condition checks
        assertEquals("Set should contain two distinct elements", 2, set.size());
        assertTrue("Set should contain 'hello' (case‑insensitive)", set.contains("hello"));
        assertTrue("Set should contain 'world' (case‑insensitive)", set.contains("WORLD"));

        // Act: clear the set
        set.clear();

        // Assert: the set is empty and behaves as a fresh instance
        assertEquals("Set should be empty after clear()", 0, set.size());
        assertFalse("Set should not contain any element after clear()", set.contains("hello"));
        assertFalse("Set should not contain any element after clear()", set.contains("world"));

        // Additional verification: adding after clear works normally
        set.add("NewElement");
        assertEquals("Set should contain one element after adding post‑clear", 1, set.size());
        assertTrue("Set should contain the newly added element (case‑insensitive)", set.contains("newelement"));
    }
}
