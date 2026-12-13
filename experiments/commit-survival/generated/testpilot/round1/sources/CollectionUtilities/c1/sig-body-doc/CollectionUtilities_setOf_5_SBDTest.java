package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Set;
import java.util.Iterator;

public class CollectionUtilities_setOf_5_SBDTest {

    @Test
    public void testSetOf() {
        // 1. Empty var‑args should yield an empty, unmodifiable set
        Set<String> empty = CollectionUtilities.setOf();
        assertNotNull(empty);
        assertTrue(empty.isEmpty());
        try {
            empty.add("x");
            fail("Expected UnsupportedOperationException when adding to empty set");
        } catch (UnsupportedOperationException ignored) {
        }

        // 2. Null array should behave the same as empty input
        Set<Integer> nullSet = CollectionUtilities.setOf((Integer[]) null);
        assertNotNull(nullSet);
        assertTrue(nullSet.isEmpty());
        try {
            nullSet.add(1);
            fail("Expected UnsupportedOperationException when adding to null‑input set");
        } catch (UnsupportedOperationException ignored) {
        }

        // 3. Normal items with duplicates – duplicates are removed, order is preserved
        Set<String> set = CollectionUtilities.setOf("first", "second", "first", "third");
        assertEquals(3, set.size());
        assertTrue(set.contains("first"));
        assertTrue(set.contains("second"));
        assertTrue(set.contains("third"));

        Iterator<String> it = set.iterator();
        assertEquals("first", it.next());
        assertEquals("second", it.next());
        assertEquals("third", it.next());
        assertFalse(it.hasNext());

        // 4. The returned set must be unmodifiable
        try {
            set.add("fourth");
            fail("Expected UnsupportedOperationException when adding to immutable set");
        } catch (UnsupportedOperationException ignored) {
        }
    }
}
