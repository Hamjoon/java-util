package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.*;

public class CollectionUtilities_getEmptyCollection_9_STest {

    @Test
    public void testGetEmptyCollection() {
        // null input should throw NullPointerException (as per current implementation)
        try {
            CollectionUtilities.getEmptyCollection(null);
            fail("Expected NullPointerException for null input");
        } catch (NullPointerException ignored) {
            // expected
        }

        // List – should return an immutable empty List
        List<Integer> list = new ArrayList<>(Arrays.asList(1, 2, 3));
        Collection<Integer> emptyList = CollectionUtilities.getEmptyCollection(list);
        assertNotNull(emptyList);
        assertTrue(emptyList.isEmpty());
        assertThat(emptyList, Matchers.instanceOf(List.class));
        try {
            emptyList.add(4);
            fail("Expected UnsupportedOperationException for List");
        } catch (UnsupportedOperationException ignored) { }

        // Set – should return an immutable empty Set
        Set<String> set = new HashSet<>(Arrays.asList("a", "b"));
        Collection<String> emptySet = CollectionUtilities.getEmptyCollection(set);
        assertNotNull(emptySet);
        assertTrue(emptySet.isEmpty());
        assertThat(emptySet, Matchers.instanceOf(Set.class));
        try {
            emptySet.add("c");
            fail("Expected UnsupportedOperationException for Set");
        } catch (UnsupportedOperationException ignored) { }

        // SortedSet – should return an immutable empty SortedSet
        SortedSet<Integer> sortedSet = new TreeSet<>(Arrays.asList(5, 6));
        Collection<Integer> emptySortedSet = CollectionUtilities.getEmptyCollection(sortedSet);
        assertNotNull(emptySortedSet);
        assertTrue(emptySortedSet.isEmpty());
        assertThat(emptySortedSet, Matchers.instanceOf(SortedSet.class));
        try {
            emptySortedSet.add(7);
            fail("Expected UnsupportedOperationException for SortedSet");
        } catch (UnsupportedOperationException ignored) { }

        // Queue – should return an immutable empty Queue
        Queue<Double> queue = new ArrayDeque<>(Arrays.asList(1.1, 2.2));
        Collection<Double> emptyQueue = CollectionUtilities.getEmptyCollection(queue);
        assertNotNull(emptyQueue);
        assertTrue(emptyQueue.isEmpty());
        assertThat(emptyQueue, Matchers.instanceOf(Queue.class));
        try {
            emptyQueue.add(3.3);
            fail("Expected UnsupportedOperationException for Queue");
        } catch (UnsupportedOperationException ignored) { }

        // A generic Collection that is not List/Set/SortedSet/Queue
        Collection<Integer> generic = new AbstractCollection<Integer>() {
            @Override public Iterator<Integer> iterator() { return Collections.emptyIterator(); }
            @Override public int size() { return 0; }
        };
        Collection<Integer> emptyGeneric = CollectionUtilities.getEmptyCollection(generic);
        assertNotNull(emptyGeneric);
        assertTrue(emptyGeneric.isEmpty());
        try {
            emptyGeneric.add(1);
            fail("Expected UnsupportedOperationException for generic Collection");
        } catch (UnsupportedOperationException ignored) { }
    }
}
