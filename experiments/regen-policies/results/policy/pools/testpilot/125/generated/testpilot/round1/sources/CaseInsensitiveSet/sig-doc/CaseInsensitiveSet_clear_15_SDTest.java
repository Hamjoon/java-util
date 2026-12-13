package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_clear_15_SDTest {

    @Test
    public void testClear() {
        // Arrange: create a set with a few elements (case‑insensitive strings)
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Hello");
        set.add("World");
        set.add("HELLO"); // duplicate in different case, should not increase size

        // Pre‑condition checks
        assertEquals("Set should contain 2 unique elements", 2, set.size());
        assertTrue("Set should contain 'hello' (case‑insensitive)", set.contains("hello"));
        assertTrue("Set should contain 'WORLD' (case‑insensitive)", set.contains("WORLD"));
        assertFalse("Set should not be empty before clear()", set.isEmpty());

        // Act: clear the set
        set.clear();

        // Post‑condition checks after clear
        assertEquals("Set should be empty after clear()", 0, set.size());
        assertTrue("Set should report empty after clear()", set.isEmpty());
        assertFalse("Set should not contain any element after clear()", set.contains("hello"));
        assertFalse("Set should not contain any element after clear()", set.contains("world"));

        // Verify that the set can be reused after clear
        set.add("Test");
        assertEquals("Set should contain 1 element after adding post‑clear", 1, set.size());
        assertTrue("Set should contain 'test' (case‑insensitive) after re‑adding", set.contains("TEST"));
        assertFalse("Set should not contain unrelated element", set.contains("Hello"));
    }
}
