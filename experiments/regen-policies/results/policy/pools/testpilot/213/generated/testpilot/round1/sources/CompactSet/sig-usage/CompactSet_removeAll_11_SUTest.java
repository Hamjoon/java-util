package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class CompactSet_removeAll_11_SUTest {

    @Test
    public void testRemoveAll() {
        // Arrange: create a CompactSet with three distinct elements
        CompactSet<String> set = new CompactSet<>();
        set.addAll(Arrays.asList("one", "two", "three"));
        assertEquals("Pre‑condition failed: set should contain 3 elements", 3, set.size());

        // Act 1: remove a subset that is present in the set
        List<String> toRemove = Arrays.asList("one", "three");
        boolean changed = set.removeAll(toRemove);

        // Assert 1: method should report a change and the set should now contain only "two"
        assertTrue("removeAll should return true when elements are removed", changed);
        assertEquals("Set should now contain exactly one element", 1, set.size());
        assertTrue("Set should still contain 'two'", set.contains("two"));
        assertFalse("Set should no longer contain 'one'", set.contains("one"));
        assertFalse("Set should no longer contain 'three'", set.contains("three"));

        // Act 2: attempt to remove elements that are not present (including an element already removed)
        List<String> nonExisting = Arrays.asList("four", "one");
        boolean changedSecond = set.removeAll(nonExisting);

        // Assert 2: method should report no change and the set should remain unchanged
        assertFalse("removeAll should return false when no elements are removed", changedSecond);
        assertEquals("Set size should remain unchanged", 1, set.size());
        assertTrue("Set should still contain 'two' after no‑op removal", set.contains("two"));

        // Act 3: remove with an empty collection
        boolean changedEmpty = set.removeAll(Collections.emptyList());

        // Assert 3: removing an empty collection must not modify the set
        assertFalse("removeAll should return false when given an empty collection", changedEmpty);
        assertEquals("Set size should stay the same after empty removal", 1, set.size());
        assertTrue("Set should still contain 'two' after empty removal", set.contains("two"));
    }
}
