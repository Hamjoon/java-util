package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.Assert.*;

public class CompactSet_removeAll_10_SBUTest {

    @Test
    public void testRemoveAll() {
        // Setup a CompactSet with three distinct elements
        CompactSet<String> set = new CompactSet<>();
        set.addAll(Arrays.asList("one", "two", "three"));

        // Remove a mix of present and absent elements
        boolean changed = set.removeAll(Arrays.asList("one", "three", "four"));
        assertTrue("removeAll should return true when at least one element is removed", changed);
        assertEquals("Set should contain only the element that was not removed", 1, set.size());
        assertTrue("Remaining element should be 'two'", set.contains("two"));
        assertFalse("Element 'one' should have been removed", set.contains("one"));
        assertFalse("Element 'three' should have been removed", set.contains("three"));

        // Attempt to remove elements that are not present
        boolean unchanged = set.removeAll(Arrays.asList("five", "six"));
        assertFalse("removeAll should return false when no elements are removed", unchanged);
        assertEquals("Set size should remain unchanged", 1, set.size());
        assertTrue("Set should still contain 'two'", set.contains("two"));

        // Removing with an empty collection must not change the set
        boolean emptyRemoval = set.removeAll(Collections.emptyList());
        assertFalse("removeAll should return false when given an empty collection", emptyRemoval);
        assertEquals("Set size should still be unchanged", 1, set.size());

        // Passing null should result in a NullPointerException (delegated to the underlying map)
        try {
            set.removeAll(null);
            fail("Expected NullPointerException when passing null to removeAll");
        } catch (NullPointerException expected) {
            // Expected exception
        }
    }
}
