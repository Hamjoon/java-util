package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactSet_contains_4_SBTest {

    @Test
    public void testContains() {
        // Create an empty CompactSet
        CompactSet<String> set = new CompactSet<>();

        // Empty set should not contain any element
        assertFalse("Empty set should not contain \"a\"", set.contains("a"));
        assertFalse("Empty set should not contain null", set.contains(null));

        // Add a non‑null element and verify containment
        set.add("a");
        assertTrue("Set should contain \"a\" after adding it", set.contains("a"));
        assertFalse("Set should not contain \"b\" (never added)", set.contains("b"));

        // Add another element and verify both are present
        set.add("b");
        assertTrue("Set should contain \"a\" after adding \"b\"", set.contains("a"));
        assertTrue("Set should contain \"b\" after adding it", set.contains("b"));

        // Add null and verify containment of null
        set.add(null);
        assertTrue("Set should contain null after adding it", set.contains(null));

        // Remove null and verify it is no longer contained
        set.remove(null);
        assertFalse("Set should not contain null after removal", set.contains(null));

        // Remove an existing element and verify it is no longer contained
        set.remove("a");
        assertFalse("Set should not contain \"a\" after removal", set.contains("a"));
        assertTrue("Set should still contain \"b\" after removing \"a\"", set.contains("b"));
    }
}
