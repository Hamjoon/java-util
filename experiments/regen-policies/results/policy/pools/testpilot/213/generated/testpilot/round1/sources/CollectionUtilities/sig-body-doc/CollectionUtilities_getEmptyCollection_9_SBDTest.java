package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collection;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.NavigableSet;
import java.util.Set;
import java.util.SortedSet;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.TreeSet;

public class CollectionUtilities_getEmptyCollection_9_SBDTest {

    @Test
    public void testGetEmptyCollection() {
        // 1. NavigableSet -> emptyNavigableSet
        NavigableSet<Integer> navSet = new TreeSet<>();
        Collection<Integer> emptyNav = CollectionUtilities.getEmptyCollection(navSet);
        assertSame("Should return Collections.emptyNavigableSet()", Collections.emptyNavigableSet(), emptyNav);
        assertTrue(emptyNav.isEmpty());
        try {
            emptyNav.add(1);
            fail("emptyNavigableSet should be immutable");
        } catch (UnsupportedOperationException ignored) { }

        // 2. SortedSet (non‑Navigable) -> emptySortedSet
        SortedSet<String> sortedSet = Collections.unmodifiableSortedSet(new TreeSet<>());
        Collection<String> emptySorted = CollectionUtilities.getEmptyCollection(sortedSet);
        assertSame("Should return Collections.emptySortedSet()", Collections.emptySortedSet(), emptySorted);
        assertTrue(emptySorted.isEmpty());
        try {
            emptySorted.add("a");
            fail("emptySortedSet should be immutable");
        } catch (UnsupportedOperationException ignored) { }

        // 3. Set -> emptySet
        Set<Double> hashSet = new HashSet<>();
        Collection<Double> emptySet = CollectionUtilities.getEmptyCollection(hashSet);
        assertSame("Should return Collections.emptySet()", Collections.emptySet(), emptySet);
        assertTrue(emptySet.isEmpty());
        try {
            emptySet.add(3.14);
            fail("emptySet should be immutable");
        } catch (UnsupportedOperationException ignored) { }

        // 4. List -> emptyList
        List<String> arrayList = new ArrayList<>();
        Collection<String> emptyList = CollectionUtilities.getEmptyCollection(arrayList);
        assertSame("Should return Collections.emptyList()", Collections.emptyList(), emptyList);
        assertTrue(emptyList.isEmpty());
        try {
            emptyList.add("test");
            fail("emptyList should be immutable");
        } catch (UnsupportedOperationException ignored) { }

        // 5. Other Collection type (Deque) -> default emptyList
        Deque<Integer> deque = new ArrayDeque<>();
        Collection<Integer> emptyDefault = CollectionUtilities.getEmptyCollection(deque);
        assertSame("Default case should return Collections.emptyList()", Collections.emptyList(), emptyDefault);
        assertTrue(emptyDefault.isEmpty());
        try {
            emptyDefault.add(42);
            fail("Default empty collection should be immutable");
        } catch (UnsupportedOperationException ignored) { }

        // 6. Null handling -> NullPointerException
        try {
            CollectionUtilities.getEmptyCollection(null);
            fail("NullPointerException expected for null argument");
        } catch (NullPointerException ignored) { }
    }
}
