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
        assertEquals(3, set.size());
        assertTrue(set.containsAll(Arrays.asList("one", "two", "three")));

        // Remove a mix of present and absent elements
        boolean changed = set.removeAll(Arrays.asList("one", "three", "four"));
        assertTrue("removeAll should report a change when elements are removed", changed);
        assertEquals("Set should contain only the element that was not removed", 1, set.size());
        assertTrue(set.contains("two"));
        assertFalse(set.contains("one"));
        assertFalse(set.contains("three"));
        assertFalse(set.contains("four"));

        // Attempt to remove elements that are not present
        boolean notChanged = set.removeAll(Arrays.asList("five", "six"));
        assertFalse("removeAll should report no change when nothing is removed", notChanged);
        assertEquals("Set size should remain unchanged after a no‑op removeAll", 1, set.size());
        assertTrue(set.contains("two"));

        // Remove with an empty collection
        boolean emptyChange = set.removeAll(Collections.emptyList());
        assertFalse("removeAll should report no change when given an empty collection", emptyChange);
        assertEquals("Set size should remain unchanged after removing an empty collection", 1, set.size());
        assertTrue(set.contains("two"));
    }
}
