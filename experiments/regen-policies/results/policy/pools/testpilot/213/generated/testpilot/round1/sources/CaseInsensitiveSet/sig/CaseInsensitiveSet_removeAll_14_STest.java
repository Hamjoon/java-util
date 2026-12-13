package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link CaseInsensitiveSet#removeAll(java.util.Collection)}.
 */
public class CaseInsensitiveSet_removeAll_14_STest {

    @Test
    public void testRemoveAll() {
        // Arrange: create a case‑insensitive set with three distinct values
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        set.add("Banana");
        set.add("Cherry");

        // Act: attempt to remove a collection that contains case‑variant matches
        List<String> toRemove = Arrays.asList("apple", "BANANA", "Durian");
        boolean changed = set.removeAll(toRemove);

        // Assert: the method reports a change and only the unmatched element remains
        assertTrue("removeAll should return true when elements are removed", changed);
        assertEquals("Set should contain exactly one element after removal", 1, set.size());
        assertTrue("Remaining element should be 'Cherry'", set.contains("Cherry"));
        assertFalse("Set should no longer contain 'Apple' (case‑insensitive)", set.contains("Apple"));
        assertFalse("Set should no longer contain 'Banana' (case‑insensitive)", set.contains("Banana"));

        // Act again: try to remove a collection that matches nothing
        boolean unchanged = set.removeAll(Collections.singleton("Durian"));

        // Assert: no change reported and set content stays the same
        assertFalse("removeAll should return false when no elements are removed", unchanged);
        assertEquals("Set size should remain unchanged", 1, set.size());
        assertTrue("Set should still contain 'Cherry'", set.contains("Cherry"));
    }
}
