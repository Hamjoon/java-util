package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_contains_6_SUTest {

    @Test
    public void testContains() {
        // Create an empty ConcurrentList
        ConcurrentList<String> list = new ConcurrentList<>();

        // Empty list should not contain anything, including null
        assertFalse("Empty list should not contain \"a\"", list.contains("a"));
        assertFalse("Empty list should not contain null", list.contains(null));

        // Add elements, including a null value
        list.add("a");
        list.add(null);
        list.add("b");

        // Verify that the added elements are reported as present
        assertTrue("List should contain \"a\"", list.contains("a"));
        assertTrue("List should contain null", list.contains(null));
        assertTrue("List should contain \"b\"", list.contains("b"));

        // Remove an element by index and verify it is no longer reported
        list.remove(0); // removes "a"
        assertFalse("List should no longer contain \"a\" after removal", list.contains("a"));
        assertTrue("List should still contain null", list.contains(null));
        assertTrue("List should still contain \"b\"", list.contains("b"));

        // Clear the list and verify that nothing is contained
        list.clear();
        assertFalse("List should not contain null after clear", list.contains(null));
        assertFalse("List should not contain \"b\" after clear", list.contains("b"));
    }
}
