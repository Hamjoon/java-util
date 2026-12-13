package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.SortedSet;
import java.util.TreeSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#subSet(Object, Object)}.
 */
public class ConcurrentNavigableSetNullSafe_subSet_14_STest {

    @Test
    public void testSubSet() {
        // Arrange – create a backing NavigableSet with known ordering
        TreeSet<String> backing = new TreeSet<>();
        backing.add("a");
        backing.add("b");
        backing.add("c");
        backing.add("d");

        // Wrap it with the null‑safe concurrent navigable set
        ConcurrentNavigableSetNullSafe<String> safeSet = new ConcurrentNavigableSetNullSafe<>(backing);

        // Act – obtain a subset view from "b" (inclusive) to "d" (exclusive)
        SortedSet<String> sub = safeSet.subSet("b", "d");

        // Assert – the subset contains exactly the expected elements in order
        assertThat(sub, Matchers.contains("b", "c"));

        // The subset should be a live view: removing an element via the main set
        // must affect the subset view as well.
        assertTrue(safeSet.remove("b"));
        assertFalse(backing.contains("b"));
        assertFalse(sub.contains("b"));

        // Adding an element that belongs to the range should be reflected in both sets.
        safeSet.add("b");
        assertTrue(sub.contains("b"));
        assertTrue(backing.contains("b"));

        // Adding an element outside the range should not appear in the subset.
        safeSet.add("e");
        assertFalse(sub.contains("e"));
        assertTrue(backing.contains("e"));
    }
}
