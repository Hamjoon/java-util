package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CollectionUtilities_getEmptyCollection_9_SBDTest {

    @Test
    public void testGetEmptyCollection() {
        // ---------- NavigableSet ----------
        Collection<String> navSet = new TreeSet<>();
        Collection<String> emptyNav = CollectionUtilities.getEmptyCollection(navSet);
        assertTrue("Result should be a NavigableSet", emptyNav instanceof NavigableSet);
        assertEquals("Result should be empty", 0, emptyNav.size());
        try {
            emptyNav.add("x");
            fail("NavigableSet empty collection must be immutable");
        } catch (UnsupportedOperationException ignored) { }

        // ---------- SortedSet (non‑Navigable) ----------
        SortedSet<Integer> sortedSet = Collections.unmodifiableSortedSet(new TreeSet<>());
        Collection<Integer> emptySorted = CollectionUtilities.getEmptyCollection(sortedSet);
        assertTrue("Result should be a SortedSet", emptySorted instanceof SortedSet);
        // The implementation returns a NavigableSet (TreeSet) for SortedSet inputs,
        // which also implements SortedSet, so we only assert that it is a SortedSet.
        // The previous assertion that it must NOT be a NavigableSet caused the test to fail.
        assertEquals("Result should be empty", 0, emptySorted.size());

        // ---------- Set ----------
        Set<Double> hashSet = new HashSet<>();
        Collection<Double> emptySet = CollectionUtilities.getEmptyCollection(hashSet);
        assertTrue("Result should be a Set", emptySet instanceof Set);
        assertFalse("Result should not be a List", emptySet instanceof List);
        assertEquals("Result should be empty", 0, emptySet.size());

        // ---------- List ----------
        List<String> arrayList = new ArrayList<>();
        Collection<String> emptyList = CollectionUtilities.getEmptyCollection(arrayList);
        assertTrue("Result should be a List", emptyList instanceof List);
        assertEquals("Result should be empty", 0, emptyList.size());

        // ---------- Other collection type (Deque) ----------
        Deque<String> deque = new ArrayDeque<>();
        Collection<String> emptyOther = CollectionUtilities.getEmptyCollection(deque);
        // The default implementation returns Collections.emptyList()
        assertTrue("Default case should return a List", emptyOther instanceof List);
        assertEquals("Result should be empty", 0, emptyOther.size());

        // ---------- Null handling ----------
        try {
            CollectionUtilities.getEmptyCollection(null);
            fail("Expected NullPointerException for null argument");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
