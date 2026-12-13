package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentSet_remove_12_SBUTest {

    @Test
    public void testRemove() {
        // Create an empty set and verify that removing a non‑existent element returns false
        ConcurrentSet<String> set = new ConcurrentSet<>();
        assertFalse("Removing from an empty set should return false", set.remove("missing"));

        // Add an element and verify that remove returns true and the element is no longer present
        set.add("element");
        assertTrue("Removing an existing element should return true", set.remove("element"));
        assertFalse("Set should no longer contain the removed element", set.contains("element"));

        // Removing the same element again should return false
        assertFalse("Removing an already removed element should return false", set.remove("element"));

        // Add multiple elements, remove one, and ensure the others remain untouched
        set.add("first");
        set.add("second");
        set.add("third");
        assertTrue("Removing 'second' should succeed", set.remove("second"));
        assertFalse("Set should not contain 'second' after removal", set.contains("second"));
        assertTrue("Set should still contain 'first'", set.contains("first"));
        assertTrue("Set should still contain 'third'", set.contains("third"));
        assertEquals("Set size should be 2 after one removal", 2, set.size());
    }
}
