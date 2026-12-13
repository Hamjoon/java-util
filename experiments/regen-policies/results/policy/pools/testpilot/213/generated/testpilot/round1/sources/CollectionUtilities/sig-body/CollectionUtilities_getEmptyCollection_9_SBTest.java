package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.*;

public class CollectionUtilities_getEmptyCollection_9_SBTest {

    @Test
    public void testGetEmptyCollection() {
        // 1. NavigableSet → should return an empty NavigableSet
        NavigableSet<String> navSet = new TreeSet<>();
        Collection<String> emptyNav = CollectionUtilities.getEmptyCollection(navSet);
        assertTrue("NavigableSet should be empty", emptyNav.isEmpty());
        assertTrue("Result should be a NavigableSet", emptyNav instanceof NavigableSet);
        try {
            emptyNav.add("x");
            fail("Empty NavigableSet must be immutable");
        } catch (UnsupportedOperationException ignored) { }

        // 2. SortedSet (but not NavigableSet) → should return an empty SortedSet
        SortedSet<Integer> sortedSet = new TreeSet<>();
        Collection<Integer> emptySorted = CollectionUtilities.getEmptyCollection(sortedSet);
        assertTrue("SortedSet should be empty", emptySorted.isEmpty());
        assertTrue("Result should be a SortedSet", emptySorted instanceof SortedSet);
        try {
            emptySorted.add(1);
            fail("Empty SortedSet must be immutable");
        } catch (UnsupportedOperationException ignored) { }

        // 3. Set (non‑sorted) → should return an empty Set
        Set<Double> hashSet = new HashSet<>();
        Collection<Double> emptySet = CollectionUtilities.getEmptyCollection(hashSet);
        assertTrue("Set should be empty", emptySet.isEmpty());
        assertTrue("Result should be a Set", emptySet instanceof Set);
        try {
            emptySet.add(3.14);
            fail("Empty Set must be immutable");
        } catch (UnsupportedOperationException ignored) { }

        // 4. List → should return an empty List
        List<String> arrayList = new ArrayList<>();
        Collection<String> emptyList = CollectionUtilities.getEmptyCollection(arrayList);
        assertTrue("List should be empty", emptyList.isEmpty());
        assertTrue("Result should be a List", emptyList instanceof List);
        try {
            emptyList.add("y");
            fail("Empty List must be immutable");
        } catch (UnsupportedOperationException ignored) { }

        // 5. Other Collection type (e.g., Queue) → defaults to empty List per implementation
        Queue<Integer> queue = new LinkedList<>();
        Collection<Integer> emptyOther = CollectionUtilities.getEmptyCollection(queue);
        assertTrue("Other collection should be empty", emptyOther.isEmpty());
        assertTrue("Result should be a List (default)", emptyOther instanceof List);
        try {
            emptyOther.add(42);
            fail("Default empty collection must be immutable");
        } catch (UnsupportedOperationException ignored) { }

        // 6. Null argument → should throw NullPointerException
        try {
            CollectionUtilities.getEmptyCollection(null);
            fail("Null argument must cause NullPointerException");
        } catch (NullPointerException expected) {
            // expected
        }
    }
}
