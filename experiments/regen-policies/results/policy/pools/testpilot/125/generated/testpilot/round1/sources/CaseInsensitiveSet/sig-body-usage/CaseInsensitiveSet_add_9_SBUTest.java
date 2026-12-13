package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_add_9_SBUTest {

    @Test
    public void testAdd() {
        // ----- String specific, case‑insensitive behavior -----
        CaseInsensitiveSet<String> stringSet = new CaseInsensitiveSet<>();

        // first insertion should succeed and return true
        assertTrue("Adding a new element must return true", stringSet.add("Hello"));
        // duplicate with different case must be ignored and return false
        assertFalse("Adding a case‑insensitive duplicate must return false", stringSet.add("HELLO"));
        // size must be 1 and the original element must be retained
        assertEquals("Set should contain exactly one element", 1, stringSet.size());
        assertTrue("Set should still contain the original element", stringSet.contains("Hello"));
        // contains should be case‑insensitive as well
        assertTrue("Contains should be case‑insensitive", stringSet.contains("hello"));

        // ----- Null handling -----
        assertTrue("Adding null for the first time must return true", stringSet.add(null));
        assertFalse("Adding null a second time must return false", stringSet.add(null));
        assertEquals("Set size should now be 2 (\"Hello\" and null)", 2, stringSet.size());
        assertTrue("Set must contain null", stringSet.contains(null));

        // ----- Mixed‑type usage -----
        CaseInsensitiveSet<Object> mixedSet = new CaseInsensitiveSet<>();

        assertTrue("Adding a new String element must return true", mixedSet.add("Apple"));
        assertTrue("Adding a non‑String element must return true", mixedSet.add(123));
        // case‑insensitive duplicate of the String element must be ignored
        assertFalse("Adding a case‑insensitive duplicate String must return false", mixedSet.add("apple"));
        // duplicate of the non‑String element (same instance) must be ignored
        assertFalse("Adding the same Integer again must return false", mixedSet.add(123));

        assertEquals("Mixed set should contain exactly two distinct elements", 2, mixedSet.size());
        assertTrue("Mixed set must contain the original String element", mixedSet.contains("Apple"));
        assertTrue("Mixed set must contain the Integer element", mixedSet.contains(123));
    }
}
