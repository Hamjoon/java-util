package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;

/**
 * Tests for {@link ConcurrentSet#addAll(Collection)}.
 */
public class ConcurrentSet_addAll_13_STest {

    @Test
    public void testAddAll() {
        // Scenario 1: adding a mix of new and existing elements
        ConcurrentSet<Integer> set = new ConcurrentSet<>();
        set.add(1);
        set.add(2);

        List<Integer> toAdd = Arrays.asList(2, 3, 4); // 2 is duplicate, 3 & 4 are new
        boolean changed = set.addAll(toAdd);

        // The set should report that it changed and contain all four distinct elements
        assertTrue("addAll should return true when new elements are added", changed);
        assertEquals("Set should contain four distinct elements after addAll", 4, set.size());
        assertTrue("Set should contain element 1", set.contains(1));
        assertTrue("Set should contain element 2", set.contains(2));
        assertTrue("Set should contain element 3", set.contains(3));
        assertTrue("Set should contain element 4", set.contains(4));

        // Scenario 2: adding a collection that contains only elements already present
        ConcurrentSet<Integer> set2 = new ConcurrentSet<>(Arrays.asList(5, 6));
        Collection<Integer> duplicateOnly = Arrays.asList(5, 6, 5);
        boolean changed2 = set2.addAll(duplicateOnly);

        // No new elements were added, so addAll must return false and the set size stays the same
        assertFalse("addAll should return false when no new elements are added", changed2);
        assertEquals("Set size should remain unchanged when only duplicates are added", 2, set2.size());
        assertTrue("Set should still contain element 5", set2.contains(5));
        assertTrue("Set should still contain element 6", set2.contains(6));
    }
}
