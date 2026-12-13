package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CollectionUtilities_getEmptyCollection_9_SBTest {

    @Test
    public void testGetEmptyCollection() {
        // NavigableSet branch
        Collection<Integer> navSet = new TreeSet<>();
        Collection<Integer> emptyNav = CollectionUtilities.getEmptyCollection(navSet);
        assertSame(Collections.emptyNavigableSet(), emptyNav);
        assertTrue(emptyNav.isEmpty());

        // SortedSet (non‑NavigableSet) branch
        SortedSet<Integer> sortedSet = Collections.unmodifiableSortedSet(new TreeSet<>());
        Collection<Integer> emptySorted = CollectionUtilities.getEmptyCollection(sortedSet);
        assertSame(Collections.emptySortedSet(), emptySorted);
        assertTrue(emptySorted.isEmpty());

        // Set branch
        Collection<String> hashSet = new HashSet<>();
        Collection<String> emptySet = CollectionUtilities.getEmptyCollection(hashSet);
        assertSame(Collections.emptySet(), emptySet);
        assertTrue(emptySet.isEmpty());

        // List branch
        Collection<String> arrayList = new ArrayList<>();
        Collection<String> emptyList = CollectionUtilities.getEmptyCollection(arrayList);
        assertSame(Collections.emptyList(), emptyList);
        assertTrue(emptyList.isEmpty());

        // Default branch (Collection that is not Set/List/NavigableSet/SortedSet)
        Collection<Integer> deque = new ArrayDeque<>();
        Collection<Integer> emptyDefault = CollectionUtilities.getEmptyCollection(deque);
        assertSame(Collections.emptyList(), emptyDefault);
        assertTrue(emptyDefault.isEmpty());

        // Null argument should throw NPE
        try {
            CollectionUtilities.getEmptyCollection(null);
            fail("Expected NullPointerException for null argument");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
