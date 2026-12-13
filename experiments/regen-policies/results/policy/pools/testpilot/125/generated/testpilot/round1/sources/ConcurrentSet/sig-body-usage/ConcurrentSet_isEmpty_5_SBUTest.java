package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;

import static org.junit.Assert.*;

public class ConcurrentSet_isEmpty_5_SBUTest {

    @Test
    public void testIsEmpty() {
        // A newly created ConcurrentSet must be empty
        ConcurrentSet<String> set = new ConcurrentSet<>();
        assertTrue("New set should be empty", set.isEmpty());

        // After adding an element it must no longer be empty
        set.add("element");
        assertFalse("Set with one element should not be empty", set.isEmpty());

        // Removing the element should make it empty again
        set.remove("element");
        assertTrue("Set should be empty after removing the only element", set.isEmpty());

        // Adding multiple elements and then clearing should result in an empty set
        set.addAll(java.util.Arrays.asList("a", "b", "c"));
        assertFalse("Set with multiple elements should not be empty", set.isEmpty());

        set.clear();
        assertTrue("Set should be empty after clear()", set.isEmpty());
    }
}
