package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_contains_5_SBDUTest {

    @Test
    public void testContains() {
        // Create a set that can hold any type of object
        CaseInsensitiveSet<Object> set = new CaseInsensitiveSet<>();

        // Populate the set with a mixed collection of elements
        set.add("Hello");   // String – will be checked case‑insensitively
        set.add(null);      // Null – special handling
        set.add(42);        // Non‑String – normal equals semantics

        // ---- String case‑insensitive checks ----
        assertTrue("Set should contain 'hello' (case‑insensitive)", set.contains("hello"));
        assertTrue("Set should contain 'HELLO' (case‑insensitive)", set.contains("HELLO"));
        assertTrue("Set should contain 'HeLLo' (case‑insensitive)", set.contains("HeLLo"));
        assertTrue("Set should contain the exact string added", set.contains("Hello"));

        // A different string that was not added must not be reported as present
        assertFalse("Set should not contain 'world'", set.contains("world"));

        // ---- Null handling ----
        assertTrue("Set should report containing null after it was added", set.contains(null));

        // ---- Non‑String element handling ----
        assertTrue("Set should contain the integer 42 that was added", set.contains(42));
        assertFalse("Set should not contain an integer that was not added", set.contains(43));
    }
}
