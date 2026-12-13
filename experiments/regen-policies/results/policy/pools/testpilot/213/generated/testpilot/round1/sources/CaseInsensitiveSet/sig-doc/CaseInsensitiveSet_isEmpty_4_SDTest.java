package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_isEmpty_4_SDTest {

    @Test
    public void testIsEmpty() {
        // A newly created set must be empty
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        assertTrue("A new set should be empty", set.isEmpty());

        // Adding an element makes it non‑empty
        set.add("Hello");
        assertFalse("Set with an element should not be empty", set.isEmpty());

        // Clearing the set returns it to the empty state
        set.clear();
        assertTrue("Set after clear() should be empty", set.isEmpty());

        // Adding case‑insensitive duplicates still leaves the set non‑empty
        set.add("World");
        set.add("world"); // duplicate, different case
        assertFalse("Set with case‑insensitive duplicate should not be empty", set.isEmpty());
        assertEquals("Duplicate (case‑insensitive) should not increase size", 1, set.size());
    }
}
