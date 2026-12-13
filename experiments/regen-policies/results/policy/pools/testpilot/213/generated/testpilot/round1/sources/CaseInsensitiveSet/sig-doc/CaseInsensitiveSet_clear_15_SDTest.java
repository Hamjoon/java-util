package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_clear_15_SDTest {

    @Test
    public void testClear() {
        // Arrange: create a case‑insensitive set and populate it
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Hello");
        set.add("World");

        // Pre‑condition checks
        assertEquals("Set should contain 2 elements before clear", 2, set.size());
        assertTrue("Set should contain 'hello' (case‑insensitive) before clear", set.contains("hello"));
        assertTrue("Set should contain 'WORLD' (case‑insensitive) before clear", set.contains("WORLD"));
        assertFalse("Set should not be empty before clear", set.isEmpty());

        // Act: clear the set
        set.clear();

        // Assert: set is empty and behaves correctly after clear
        assertEquals("Set should contain 0 elements after clear", 0, set.size());
        assertTrue("Set should be empty after clear", set.isEmpty());
        assertFalse("Set should not contain 'hello' after clear", set.contains("hello"));
        assertFalse("Set should not contain 'world' after clear", set.contains("world"));

        // Verify that the set can be reused after clear
        set.add("Test");
        assertEquals("Set should contain 1 element after adding post‑clear", 1, set.size());
        assertTrue("Set should contain 'test' (case‑insensitive) after adding post‑clear", set.contains("TEST"));
    }
}
