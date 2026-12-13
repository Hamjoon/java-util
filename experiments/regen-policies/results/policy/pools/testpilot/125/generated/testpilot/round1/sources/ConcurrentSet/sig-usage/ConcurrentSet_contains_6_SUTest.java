package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentSet_contains_6_SUTest {

    @Test
    public void testContains() {
        // Create an empty ConcurrentSet
        ConcurrentSet<String> set = new ConcurrentSet<>();

        // Empty set should not contain anything
        assertFalse("Empty set should not contain \"first\"", set.contains("first"));
        assertFalse("Empty set should not contain null", set.contains(null));

        // Add elements, including null
        assertTrue("Add should succeed for \"first\"", set.add("first"));
        assertTrue("Add should succeed for null", set.add(null));
        assertTrue("Add should succeed for \"second\"", set.add("second"));

        // Verify that the added elements are reported as contained
        assertTrue("Set should contain null", set.contains(null));
        assertTrue("Set should contain \"first\"", set.contains("first"));
        assertTrue("Set should contain \"second\"", set.contains("second"));

        // Verify that a non‑added element is not reported as contained
        assertFalse("Set should not contain \"third\"", set.contains("third"));
        assertFalse("Set should not contain an Integer", set.contains(42));

        // Remove an element and verify it is no longer contained
        assertTrue("Remove should succeed for \"first\"", set.remove("first"));
        assertFalse("Set should no longer contain \"first\" after removal", set.contains("first"));

        // Remove null and verify it is no longer contained
        assertTrue("Remove should succeed for null", set.remove(null));
        assertFalse("Set should no longer contain null after removal", set.contains(null));

        // After removals, only \"second\" should remain
        assertTrue("Set should still contain \"second\"", set.contains("second"));
        assertEquals("Set size should be 1 after removals", 1, set.size());
    }
}
