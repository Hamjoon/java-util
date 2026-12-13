package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.Collections;

/**
 * Tests for {@link CompactSet#removeAll(java.util.Collection)}.
 */
public class CompactSet_removeAll_10_SUTest {

    @Test
    public void testRemoveAll() {
        // Setup a set with three distinct elements
        CompactSet<String> set = new CompactSet<>();
        set.addAll(Arrays.asList("one", "two", "three"));
        assertEquals(3, set.size());

        // Remove two existing elements – should return true and leave only "two"
        boolean changed = set.removeAll(Arrays.asList("one", "three"));
        assertTrue("removeAll should report a change when elements are removed", changed);
        assertEquals("Set should contain only one element after removal", 1, set.size());
        assertTrue("Remaining element should be \"two\"", set.contains("two"));

        // Attempt to remove an element that is not present – should return false and not modify the set
        boolean unchanged = set.removeAll(Collections.singleton("four"));
        assertFalse("removeAll should report no change when nothing is removed", unchanged);
        assertEquals("Set size must remain unchanged after a no‑op removal", 1, set.size());
        assertTrue("Set should still contain \"two\"", set.contains("two"));

        // Removing an empty collection – also reports no change
        boolean emptyRemoval = set.removeAll(Collections.emptyList());
        assertFalse("removeAll should report no change when given an empty collection", emptyRemoval);
        assertEquals("Set size must stay the same after removing an empty collection", 1, set.size());

        // Passing null should throw NullPointerException (as per Collection contract)
        try {
            set.removeAll(null);
            fail("Expected NullPointerException when passing null to removeAll");
        } catch (NullPointerException expected) {
            // Expected exception
        }
    }
}
