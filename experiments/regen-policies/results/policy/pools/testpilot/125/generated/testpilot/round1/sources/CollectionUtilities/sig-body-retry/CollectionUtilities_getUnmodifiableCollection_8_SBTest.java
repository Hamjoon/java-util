package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CollectionUtilities_getUnmodifiableCollection_8_SBTest {

    @Test
    public void testGetUnmodifiableCollection() {
        // null argument must throw NPE
        try {
            CollectionUtilities.getUnmodifiableCollection(null);
            fail("Expected NullPointerException for null collection");
        } catch (NullPointerException ignored) {
        }

        // List → unmodifiable List
        List<Integer> list = new ArrayList<>(Arrays.asList(1, 2, 3));
        Collection<Integer> unmodList = CollectionUtilities.getUnmodifiableCollection(list);
        assertNotSame("Should return a different wrapper instance", list, unmodList);
        assertEquals(list, unmodList);
        try {
            unmodList.add(4);
            fail("Expected UnsupportedOperationException when adding to unmodifiable List");
        } catch (UnsupportedOperationException ignored) {
        }

        // Set → unmodifiable Set
        Set<String> set = new HashSet<>(Arrays.asList("a", "b"));
        Collection<String> unmodSet = CollectionUtilities.getUnmodifiableCollection(set);
        assertNotSame(set, unmodSet);
        assertEquals(set, unmodSet);
        try {
            unmodSet.remove("a");
            fail("Expected UnsupportedOperationException when removing from unmodifiable Set");
        } catch (UnsupportedOperationException ignored) {
        }

        // NavigableSet → unmodifiable NavigableSet
        NavigableSet<Integer> navSet = new TreeSet<>(Arrays.asList(5, 1, 3));
        Collection<Integer> unmodNav = CollectionUtilities.getUnmodifiableCollection(navSet);
        assertNotSame(navSet, unmodNav);
        // The concrete class is package‑private, so we verify via its name and behavior
        assertTrue("Should be a NavigableSet", unmodNav instanceof NavigableSet);
        assertTrue("Wrapper class name should indicate unmodifiable NavigableSet",
                unmodNav.getClass().getName().contains("UnmodifiableNavigableSet"));
        try {
            ((NavigableSet<Integer>) unmodNav).pollFirst();
            fail("Expected UnsupportedOperationException when mutating unmodifiable NavigableSet");
        } catch (UnsupportedOperationException ignored) {
        }

        // SortedSet (but not NavigableSet) → unmodifiable SortedSet
        // Use a SortedSet that does not implement NavigableSet.
        SortedSet<Integer> sortedSet = new TreeSet<>(Arrays.asList(2, 4));
        Collection<Integer> unmodSorted = CollectionUtilities.getUnmodifiableCollection(sortedSet);
        assertNotSame(sortedSet, unmodSorted);
        assertTrue("Should be a SortedSet", unmodSorted instanceof SortedSet);
        assertTrue("Wrapper class name should indicate unmodifiable SortedSet",
                unmodSorted.getClass().getName().contains("UnmodifiableSortedSet"));
        try {
            ((SortedSet<Integer>) unmodSorted).remove(2);
            fail("Expected UnsupportedOperationException when mutating unmodifiable SortedSet");
        } catch (UnsupportedOperationException ignored) {
        }

        // Generic Collection (ArrayDeque) → unmodifiable Collection
        Collection<Integer> deque = new ArrayDeque<>(Arrays.asList(7, 8));
        Collection<Integer> unmodDeque = CollectionUtilities.getUnmodifiableCollection(deque);
        assertNotSame(deque, unmodDeque);
        assertEquals(deque, unmodDeque);
        try {
            unmodDeque.add(9);
            fail("Expected UnsupportedOperationException when adding to unmodifiable Collection");
        } catch (UnsupportedOperationException ignored) {
        }
    }
}
