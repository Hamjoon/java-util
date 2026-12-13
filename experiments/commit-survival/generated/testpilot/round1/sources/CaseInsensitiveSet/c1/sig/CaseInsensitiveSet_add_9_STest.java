package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;

import static org.junit.Assert.*;

public class CaseInsensitiveSet_add_9_STest {

    @Test
    public void testAdd() {
        // Create a fresh case‑insensitive set for Strings
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();

        // Adding a new element should succeed and return true
        assertTrue("First insertion of \"Hello\" must return true", set.add("Hello"));
        assertEquals("Set size must be 1 after first insertion", 1, set.size());

        // Adding the same element with different case must be considered a duplicate
        assertFalse("Insertion of \"hello\" (different case) must return false", set.add("hello"));
        assertEquals("Set size must remain 1 after duplicate insertion", 1, set.size());

        // The set should report containment regardless of case
        assertTrue("Set should contain \"HELLO\" (case‑insensitive)", set.contains("HELLO"));

        // Adding a distinct element should succeed
        assertTrue("Insertion of a new element \"World\" must return true", set.add("World"));
        assertEquals("Set size must be 2 after adding a distinct element", 2, set.size());

        // Null handling: first null insertion should succeed, second should be a duplicate
        assertTrue("First insertion of null must return true", set.add(null));
        assertEquals("Set size must be 3 after adding null", 3, set.size());

        assertFalse("Second insertion of null must return false", set.add(null));
        assertEquals("Set size must remain 3 after duplicate null insertion", 3, set.size());

        // Verify that the set still contains the previously added elements
        assertTrue(set.contains("hello"));
        assertTrue(set.contains("world"));
        assertTrue(set.contains(null));
    }
}
