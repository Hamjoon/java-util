package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CollectionUtilities_getUnmodifiableCollection_8_SDTest {

    @Test
    public void testGetUnmodifiableCollection() {
        // ----- List -----
        List<String> list = new ArrayList<>(Arrays.asList("a", "b"));
        Collection<String> unmodList = CollectionUtilities.getUnmodifiableCollection(list);
        assertTrue("Result should be a List", unmodList instanceof List);
        try {
            ((List<String>) unmodList).add("c");
            fail("Expected UnsupportedOperationException when adding to unmodifiable List");
        } catch (UnsupportedOperationException ignored) {
        }

        // ----- Set -----
        Set<Integer> set = new HashSet<>(Arrays.asList(1, 2));
        Collection<Integer> unmodSet = CollectionUtilities.getUnmodifiableCollection(set);
        assertTrue("Result should be a Set", unmodSet instanceof Set);
        try {
            ((Set<Integer>) unmodSet).add(3);
            fail("Expected UnsupportedOperationException when adding to unmodifiable Set");
        } catch (UnsupportedOperationException ignored) {
        }

        // ----- NavigableSet (also a SortedSet) -----
        NavigableSet<String> navSet = new TreeSet<>(Arrays.asList("x", "y"));
        Collection<String> unmodNav = CollectionUtilities.getUnmodifiableCollection(navSet);
        assertTrue("Result should be a NavigableSet", unmodNav instanceof NavigableSet);
        try {
            ((NavigableSet<String>) unmodNav).add("z");
            fail("Expected UnsupportedOperationException when adding to unmodifiable NavigableSet");
        } catch (UnsupportedOperationException ignored) {
        }

        // ----- Generic Collection (Queue) -----
        // Use a Queue implementation that does NOT also implement List (e.g., ArrayDeque)
        Queue<Double> queue = new ArrayDeque<>(Arrays.asList(1.0, 2.0));
        Collection<Double> unmodQueue = CollectionUtilities.getUnmodifiableCollection(queue);
        // It should not be a List, Set, or NavigableSet – just a generic Collection wrapper
        assertFalse("Result should not be a List", unmodQueue instanceof List);
        assertFalse("Result should not be a Set", unmodQueue instanceof Set);
        try {
            unmodQueue.add(3.0);
            fail("Expected UnsupportedOperationException when adding to unmodifiable Collection");
        } catch (UnsupportedOperationException ignored) {
        }

        // ----- Null handling -----
        try {
            CollectionUtilities.getUnmodifiableCollection(null);
            fail("Expected NullPointerException when passing null");
        } catch (NullPointerException ignored) {
        }
    }
}
