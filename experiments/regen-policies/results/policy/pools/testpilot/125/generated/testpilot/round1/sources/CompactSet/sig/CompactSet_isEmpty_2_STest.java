package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactSet_isEmpty_2_STest {

    @Test
    public void testIsEmpty() {
        // Create an empty CompactSet and verify isEmpty() returns true
        CompactSet<String> set = new CompactSet<>();
        assertTrue("Newly created CompactSet should be empty", set.isEmpty());

        // Add an element and verify isEmpty() returns false
        set.add("first");
        assertFalse("CompactSet with one element should not be empty", set.isEmpty());

        // Remove the element and verify it becomes empty again
        set.remove("first");
        assertTrue("CompactSet should be empty after removing its only element", set.isEmpty());

        // Add multiple elements, clear the set and verify emptiness
        set.add("a");
        set.add("b");
        set.add("c");
        assertFalse("CompactSet with multiple elements should not be empty", set.isEmpty());

        set.clear();
        assertTrue("CompactSet should be empty after clear()", set.isEmpty());
    }
}
