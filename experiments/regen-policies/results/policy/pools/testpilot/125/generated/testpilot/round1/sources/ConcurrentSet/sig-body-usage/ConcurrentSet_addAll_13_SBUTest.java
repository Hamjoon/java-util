package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collections;

public class ConcurrentSet_addAll_13_SBUTest {

    @Test
    public void testAddAll() {
        // Prepare a set with a single element
        ConcurrentSet<String> set = new ConcurrentSet<>();
        assertTrue(set.add("one"));
        assertEquals(1, set.size());

        // Add a collection that contains an existing element and two new ones
        boolean changed = set.addAll(Arrays.asList("one", "two", "three"));
        // The method should report that the set was modified
        assertTrue("addAll should return true when new elements are added", changed);
        // The set must now contain all three distinct elements
        assertEquals("Set should contain three distinct elements", 3, set.size());
        assertTrue(set.containsAll(Arrays.asList("one", "two", "three")));

        // Adding an empty collection must not modify the set and must return false
        boolean unchanged = set.addAll(Collections.emptyList());
        assertFalse("addAll should return false when the collection is empty", unchanged);
        assertEquals("Set size must remain unchanged after adding empty collection", 3, set.size());

        // Adding a collection that only contains elements already present must return false
        boolean noNewElements = set.addAll(Arrays.asList("one", "two"));
        assertFalse("addAll should return false when no new elements are added", noNewElements);
        assertEquals("Set size must remain unchanged when only existing elements are added", 3, set.size());
    }
}
