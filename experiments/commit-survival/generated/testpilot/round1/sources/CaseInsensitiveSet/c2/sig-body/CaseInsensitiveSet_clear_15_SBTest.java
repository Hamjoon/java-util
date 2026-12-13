package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_clear_15_SBTest {

    @Test
    public void testClear() {
        // Create a case‑insensitive set and populate it
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Hello");
        set.add("World");
        set.add("HELLO"); // duplicate in different case, should not increase size

        // Verify initial state
        assertEquals("Set should contain 2 distinct elements", 2, set.size());
        assertTrue("Set should contain 'hello' (case‑insensitive)", set.contains("hello"));
        assertTrue("Set should contain 'WORLD' (case‑insensitive)", set.contains("WORLD"));

        // Clear the set
        set.clear();

        // Verify that the set is empty after clear()
        assertEquals("Set should be empty after clear()", 0, set.size());
        assertFalse("Set should not contain any element after clear()", set.contains("hello"));
        assertFalse("Set should not contain any element after clear()", set.contains("world"));

        // Ensure the set can be reused after clear()
        set.add("NewItem");
        assertEquals("Set should contain 1 element after adding post‑clear", 1, set.size());
        assertTrue("Set should contain the newly added element", set.contains("newitem"));
    }
}
