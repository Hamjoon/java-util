package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_remove_10_SDTest {

    @Test
    public void testRemove() {
        // Arrange: create a CaseInsensitiveSet and populate it with mixed‑case strings
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Hello");
        set.add("World");
        set.add("TeSt");

        // Pre‑condition checks
        assertEquals(3, set.size());
        assertTrue(set.contains("hello")); // case‑insensitive contains
        assertTrue(set.contains("WORLD"));
        assertTrue(set.contains("test"));

        // Act: remove using a different case
        boolean removedHello = set.remove("hELLo");
        boolean removedWorld = set.remove("world");
        boolean removedNonExisting = set.remove("nonexistent");

        // Assert: removal should be case‑insensitive and report correct boolean values
        assertTrue("Removing an existing element (different case) should return true", removedHello);
        assertTrue("Removing another existing element (different case) should return true", removedWorld);
        assertFalse("Removing a non‑existing element should return false", removedNonExisting);

        // The set should now contain only the element that was not removed
        assertEquals(1, set.size());
        assertFalse(set.contains("hello"));
        assertFalse(set.contains("world"));
        assertTrue(set.contains("test")); // still present, case‑insensitive
        assertTrue(set.contains("TeSt")); // original case still works
    }
}
