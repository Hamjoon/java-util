package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_clear_15_SBDTest {

    @Test
    public void testClear() {
        // Arrange: create a case‑insensitive set and populate it with several values
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        set.add("banana");
        set.add("Cherry");
        set.add("apple");   // duplicate in different case – should not increase size

        // Pre‑condition checks
        assertEquals("Set should contain 3 unique elements before clear", 3, set.size());
        assertTrue("Set should contain 'Apple' (any case)", set.contains("APPLE"));
        assertTrue("Set should contain 'banana'", set.contains("BANANA"));
        assertTrue("Set should contain 'Cherry'", set.contains("cherry"));
        assertFalse("Set should not contain an unrelated element", set.contains("Durian"));

        // Act: clear the set
        set.clear();

        // Assert: the set is empty and behaves as a fresh instance
        assertEquals("Set size should be 0 after clear", 0, set.size());
        assertTrue("Set should report being empty after clear", set.isEmpty());
        assertFalse("Set should not contain any previous element after clear", set.contains("Apple"));
        assertFalse("Set should not contain any previous element after clear", set.contains("banana"));
        assertFalse("Set should not contain any previous element after clear", set.contains("CHERRY"));

        // Additional check: after clearing, the set should accept new elements normally
        set.add("Durian");
        assertEquals("Set size should be 1 after adding a new element post‑clear", 1, set.size());
        assertTrue("Set should contain the newly added element", set.contains("DURIAN"));
    }
}
