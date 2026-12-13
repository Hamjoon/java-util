package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_remove_10_SBDTest {

    @Test
    public void testRemove() {
        // Create a case‑insensitive set and populate it with mixed‑case strings
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        assertTrue(set.add("Hello"));
        assertTrue(set.add("World"));
        assertEquals(2, set.size());

        // Removing using a different case should succeed and affect the original entry
        boolean removedHello = set.remove("hello"); // lower‑case version
        assertTrue("Removing 'hello' should return true", removedHello);
        assertEquals("Set size should decrease to 1 after removing 'hello'", 1, set.size());
        assertFalse("Set should no longer contain 'Hello' (any case)", set.contains("Hello"));
        assertFalse("Set should no longer contain 'hello' (any case)", set.contains("hello"));

        // Removing the remaining element with a different case
        boolean removedWorld = set.remove("WORLD"); // upper‑case version
        assertTrue("Removing 'WORLD' should return true", removedWorld);
        assertEquals("Set should be empty after removing 'WORLD'", 0, set.size());

        // Attempt to remove an element that is not present
        boolean removedAbsent = set.remove("nonexistent");
        assertFalse("Removing a non‑existent element should return false", removedAbsent);
        assertEquals("Set size should remain unchanged after failed removal", 0, set.size());

        // Removing null should safely return false (no NPE)
        boolean removedNull = set.remove(null);
        assertFalse("Removing null should return false", removedNull);
    }
}
