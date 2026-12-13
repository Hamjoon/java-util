package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_add_9_SUTest {

    @Test
    public void testAdd() {
        // ----- Simple String case‑insensitivity -----
        CaseInsensitiveSet<String> stringSet = new CaseInsensitiveSet<>();

        // first insertion should succeed
        assertTrue("Adding a new element must return true", stringSet.add("Hello"));
        // duplicate with different case must be ignored
        assertFalse("Adding a case‑insensitive duplicate must return false", stringSet.add("HELLO"));
        // size must remain 1
        assertEquals("Set size should be 1 after duplicate add", 1, stringSet.size());
        // original element's case is preserved
        assertTrue("Set should contain the original case version", stringSet.contains("Hello"));
        // contains must be case‑insensitive as well
        assertTrue("Set should contain a case‑insensitive match", stringSet.contains("hello"));
        assertTrue("Set should contain a case‑insensitive match", stringSet.contains("HeLLo"));

        // ----- Null handling -----
        assertTrue("Adding null the first time must return true", stringSet.add(null));
        assertFalse("Adding null a second time must return false", stringSet.add(null));
        assertEquals("Set size should be 2 after adding null", 2, stringSet.size());
        assertTrue("Set must report containing null", stringSet.contains(null));

        // ----- Mixed‑type usage -----
        CaseInsensitiveSet<Object> mixedSet = new CaseInsensitiveSet<>();

        assertTrue("Adding a new String element must return true", mixedSet.add("Apple"));
        assertTrue("Adding a non‑String element must return true", mixedSet.add(123));
        // case‑insensitive duplicate of the String element must be ignored
        assertFalse("Adding a case‑insensitive duplicate String must return false", mixedSet.add("apple"));
        // duplicate of the non‑String element (exact match) must be ignored
        assertFalse("Adding an exact duplicate non‑String must return false", mixedSet.add(123));

        assertEquals("Mixed set should contain exactly two distinct elements", 2, mixedSet.size());
        // Verify that the original case of the String element is retained
        assertTrue("Mixed set must contain the original case version of the String", mixedSet.contains("Apple"));
        // Verify case‑insensitive lookup works for the String element
        assertTrue("Mixed set must contain a case‑insensitive match for the String", mixedSet.contains("APPLE"));
        // Verify the numeric element is present
        assertTrue("Mixed set must contain the numeric element", mixedSet.contains(123));
    }
}
