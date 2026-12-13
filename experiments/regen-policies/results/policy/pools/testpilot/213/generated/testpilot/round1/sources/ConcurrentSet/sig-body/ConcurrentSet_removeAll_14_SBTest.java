package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class ConcurrentSet_removeAll_14_SBTest {

    @Test
    public void testRemoveAll() {
        // Prepare a set with some elements
        ConcurrentSet<Integer> set = new ConcurrentSet<>();
        set.add(1);
        set.add(2);
        set.add(3);

        // Collection that contains one existing element (2) and one non‑existing element (4)
        List<Integer> toRemove = Arrays.asList(2, 4);

        // removeAll should return true because at least one element was removed
        boolean changed = set.removeAll(toRemove);
        assertTrue("removeAll should report modification when an element is removed", changed);
        // Verify that the existing element was removed and others remain
        assertFalse("Element 2 should have been removed", set.contains(2));
        assertTrue("Element 1 should still be present", set.contains(1));
        assertTrue("Element 3 should still be present", set.contains(3));

        // Now try to remove a collection that has no matching elements
        List<Integer> noMatch = Arrays.asList(5, 6);
        boolean unchanged = set.removeAll(noMatch);
        assertFalse("removeAll should report no modification when nothing is removed", unchanged);
        // The set should remain unchanged
        assertEquals("Set size should remain the same after no‑op removal", 2, set.size());
        assertTrue(set.contains(1));
        assertTrue(set.contains(3));

        // Edge case: removing with an empty collection should return false and not modify the set
        boolean emptyRemoval = set.removeAll(Collections.emptyList());
        assertFalse("removeAll on an empty collection should return false", emptyRemoval);
        assertEquals("Set size should stay unchanged after empty removal", 2, set.size());
    }
}
