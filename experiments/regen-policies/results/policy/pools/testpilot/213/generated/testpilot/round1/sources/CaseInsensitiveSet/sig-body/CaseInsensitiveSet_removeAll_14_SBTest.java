package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class CaseInsensitiveSet_removeAll_14_SBTest {

    @Test
    public void testRemoveAll() {
        // Arrange: create a case‑insensitive set with three distinct elements
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        set.add("Banana");
        set.add("Cherry");

        // Act 1: remove a collection that contains one matching element (different case) and one non‑matching element
        List<String> toRemove = Arrays.asList("banana", "Durian");
        boolean changed = set.removeAll(toRemove);

        // Assert 1: the method reports a modification
        assertTrue("removeAll should return true when at least one element is removed", changed);
        // The matching element ("Banana") must be gone, case‑insensitively
        assertFalse("Set should no longer contain 'Banana' (case‑insensitive)", set.contains("Banana"));
        // The other elements must remain
        assertTrue(set.contains("Apple"));
        assertTrue(set.contains("Cherry"));
        // Size must be reduced by one
        assertEquals(2, set.size());

        // Act 2: attempt to remove a collection that does not match any remaining elements
        boolean unchanged = set.removeAll(Collections.singleton("fig"));

        // Assert 2: the method reports no modification and the set stays the same
        assertFalse("removeAll should return false when no elements are removed", unchanged);
        assertEquals(2, set.size());
        assertTrue(set.contains("Apple"));
        assertTrue(set.contains("Cherry"));
    }
}
