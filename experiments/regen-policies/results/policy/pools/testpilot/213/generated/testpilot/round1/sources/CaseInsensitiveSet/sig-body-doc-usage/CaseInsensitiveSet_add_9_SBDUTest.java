package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_add_9_SBDUTest {

    @Test
    public void testAdd() {
        // ----- String specific, case‑insensitive behavior -----
        CaseInsensitiveSet<String> stringSet = new CaseInsensitiveSet<>();
        // first addition should succeed
        assertTrue("Adding a new string should return true", stringSet.add("Hello"));
        // adding same value with different case must be ignored
        assertFalse("Adding a duplicate string with different case should return false", stringSet.add("HELLO"));
        // size must be 1 and the original value retained
        assertEquals("Set should contain only one element", 1, stringSet.size());
        assertTrue("Set should contain the original value irrespective of case", stringSet.contains("hello"));
        assertTrue("Set should contain the original value with original case", stringSet.contains("Hello"));

        // ----- Null handling (if supported) -----
        // The implementation uses a map, which permits null keys in ConcurrentHashMap only from Java 8 onward.
        // We verify the contract: first null addition returns true, second returns false.
        assertTrue("Adding null the first time should return true", stringSet.add(null));
        assertFalse("Adding null a second time should return false", stringSet.add(null));
        assertEquals("Set size should now be 2 (Hello + null)", 2, stringSet.size());
        assertTrue("Set should contain null", stringSet.contains(null));

        // ----- Mixed‑type usage (non‑String elements) -----
        CaseInsensitiveSet<Object> mixedSet = new CaseInsensitiveSet<>();
        assertTrue("Adding a new non‑String element should return true", mixedSet.add(123));
        assertTrue("Adding a new String element should return true", mixedSet.add("Apple"));
        // duplicate string with different case must be ignored
        assertFalse("Adding duplicate string with different case should return false", mixedSet.add("apple"));
        // duplicate non‑String element
        assertFalse("Adding duplicate non‑String element should return false", mixedSet.add(123));
        // final size should be 2 (123 and Apple)
        assertEquals("Mixed set should contain exactly two distinct elements", 2, mixedSet.size());
        assertTrue("Mixed set should contain the integer 123", mixedSet.contains(123));
        assertTrue("Mixed set should contain the string Apple irrespective of case", mixedSet.contains("APPLE"));
    }
}
