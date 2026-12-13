package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_contains_6_SUTest {

    @Test
    public void testContains() {
        // Empty list – should contain nothing
        ConcurrentList<String> list = new ConcurrentList<>();
        assertFalse("Empty list must not contain any element", list.contains("any"));
        assertFalse("Empty list must not contain null", list.contains(null));

        // Add a mix of non‑null and null elements
        list.add("first");
        list.add(null);
        list.add("second");

        // Positive matches
        assertTrue("List should contain 'first'", list.contains("first"));
        assertTrue("List should contain null", list.contains(null));
        assertTrue("List should contain 'second'", list.contains("second"));

        // Negative match
        assertFalse("List should not contain 'missing'", list.contains("missing"));

        // Remove a non‑null element and verify it is no longer reported
        list.remove("first");
        assertFalse("After removal, list must not contain 'first'", list.contains("first"));
        // Null should still be present
        assertTrue("Null should still be present after removing other element", list.contains(null));

        // Remove null and verify
        list.remove(null);
        assertFalse("After removal, list must not contain null", list.contains(null));

        // Ensure remaining element is still reported correctly
        assertTrue("Remaining element 'second' must still be present", list.contains("second"));
    }
}
