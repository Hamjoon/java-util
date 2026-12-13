package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collections;

public class ConcurrentSet_removeAll_14_SUTest {

    @Test
    public void testRemoveAll() {
        // Setup initial set
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.addAll(Arrays.asList("one", "two", "three"));

        // Remove a mix of present and absent elements
        boolean changed = set.removeAll(Arrays.asList("one", "four"));
        assertTrue("removeAll should report a change when at least one element is removed", changed);
        assertEquals("Set should contain two elements after removal", 2, set.size());
        assertFalse("Element 'one' should have been removed", set.contains("one"));
        assertTrue("Element 'two' should still be present", set.contains("two"));
        assertTrue("Element 'three' should still be present", set.contains("three"));

        // Attempt to remove elements that are not present
        changed = set.removeAll(Arrays.asList("five", "six"));
        assertFalse("removeAll should report no change when nothing is removed", changed);
        assertEquals("Set size should remain unchanged", 2, set.size());

        // Remove all remaining elements
        changed = set.removeAll(Arrays.asList("two", "three"));
        assertTrue("removeAll should report a change when elements are removed", changed);
        assertTrue("Set should be empty after removing all elements", set.isEmpty());

        // removeAll with an empty collection should not change the set
        set.addAll(Arrays.asList("a"));
        changed = set.removeAll(Collections.emptyList());
        assertFalse("removeAll should report no change when given an empty collection", changed);
        assertEquals("Set should still contain the original element", 1, set.size());

        // removeAll with null should throw NullPointerException
        try {
            set.removeAll(null);
            fail("Expected NullPointerException when passing null to removeAll");
        } catch (NullPointerException expected) {
            // Expected exception
        }
    }
}
