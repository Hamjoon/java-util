package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_clear_15_STest {

    @Test
    public void testClear() {
        // Create a case‑insensitive set and populate it with a few values
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Hello");
        set.add("World");
        set.add("TeSt");

        // Verify the set contains the added elements (case‑insensitively)
        assertTrue(set.contains("hello"));
        assertTrue(set.contains("WORLD"));
        assertTrue(set.contains("test"));
        assertEquals(3, set.size());

        // Clear the set
        set.clear();

        // After clear the set should be empty
        assertEquals(0, set.size());
        assertFalse(set.contains("hello"));
        assertFalse(set.contains("world"));
        assertFalse(set.contains("test"));

        // Adding new elements after clear should work normally
        set.add("NewItem");
        assertEquals(1, set.size());
        assertTrue(set.contains("newitem"));
    }
}
