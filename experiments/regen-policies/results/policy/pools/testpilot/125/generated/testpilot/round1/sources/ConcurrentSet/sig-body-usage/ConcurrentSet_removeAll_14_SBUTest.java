package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class ConcurrentSet_removeAll_14_SBUTest {

    @Test
    public void testRemoveAll() {
        // Setup a set with three elements
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.addAll(Arrays.asList("one", "two", "three"));
        assertEquals(3, set.size());

        // Remove a subset of elements
        List<String> toRemove = Arrays.asList("one", "three");
        boolean changed = set.removeAll(toRemove);
        assertTrue("removeAll should report modification", changed);
        assertEquals(1, set.size());
        assertTrue(set.contains("two"));
        assertFalse(set.contains("one"));
        assertFalse(set.contains("three"));

        // Attempt to remove a mix of present and absent elements
        List<String> mixed = Arrays.asList("two", "four");
        changed = set.removeAll(mixed);
        assertTrue("removeAll should report modification when at least one element is removed", changed);
        assertTrue(set.isEmpty());

        // Removing from an empty set should return false
        changed = set.removeAll(Collections.emptyList());
        assertFalse("removeAll on empty collection should report no modification", changed);
        assertTrue(set.isEmpty());

        // Removing a collection that contains only absent elements should return false
        set.addAll(Arrays.asList("alpha", "beta"));
        changed = set.removeAll(Collections.singleton("gamma"));
        assertFalse("removeAll should report no modification when nothing matches", changed);
        assertEquals(2, set.size());
        assertTrue(set.containsAll(Arrays.asList("alpha", "beta")));
    }
}
