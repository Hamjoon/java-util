package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentSet_contains_6_STest {

    @Test
    public void testContains() {
        // Create an empty ConcurrentSet
        ConcurrentSet<String> set = new ConcurrentSet<>();

        // Initially the set should not contain any element
        assertFalse("Empty set should not contain \"a\"", set.contains("a"));
        assertFalse("Empty set should not contain null", set.contains(null));

        // Add an element and verify containment
        set.add("a");
        assertTrue("Set should contain \"a\" after addition", set.contains("a"));
        assertFalse("Set should not contain \"b\" (never added)", set.contains("b"));

        // Add another element and verify both are present
        set.add("b");
        assertTrue("Set should contain \"b\" after addition", set.contains("b"));
        assertTrue("Set should still contain \"a\"", set.contains("a"));

        // Remove an element and verify it is no longer present
        set.remove("a");
        assertFalse("Set should not contain \"a\" after removal", set.contains("a"));
        assertTrue("Set should still contain \"b\" after removing \"a\"", set.contains("b"));
    }
}
