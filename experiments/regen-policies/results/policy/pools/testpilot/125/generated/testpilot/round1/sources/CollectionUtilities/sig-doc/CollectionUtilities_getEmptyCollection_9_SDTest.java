package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import com.cedarsoftware.util.convert.CollectionsWrappers;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CollectionUtilities_getEmptyCollection_9_SDTest {

    @Test
    public void testGetEmptyCollection() {
        // ----- List -----
        List<Integer> list = new ArrayList<>();
        Collection<Integer> emptyList = CollectionUtilities.getEmptyCollection(list);
        assertSame("Should return Collections.emptyList() for List", Collections.emptyList(), emptyList);
        assertTrue("Returned list must be empty", emptyList.isEmpty());
        try {
            emptyList.add(1);
            fail("Expected UnsupportedOperationException when adding to empty list");
        } catch (UnsupportedOperationException ignored) {}

        // ----- Set -----
        Set<String> set = new HashSet<>();
        Collection<String> emptySet = CollectionUtilities.getEmptyCollection(set);
        assertSame("Should return Collections.emptySet() for Set", Collections.emptySet(), emptySet);
        assertTrue("Returned set must be empty", emptySet.isEmpty());
        try {
            emptySet.add("test");
            fail("Expected UnsupportedOperationException when adding to empty set");
        } catch (UnsupportedOperationException ignored) {}

        // ----- SortedSet -----
        SortedSet<Double> sortedSet = new TreeSet<>();
        Collection<Double> emptySortedSet = CollectionUtilities.getEmptyCollection(sortedSet);
        assertSame("Should return Collections.emptySortedSet() for SortedSet", Collections.emptySortedSet(), emptySortedSet);
        assertTrue("Returned sorted set must be empty", emptySortedSet.isEmpty());

        // ----- NavigableSet -----
        NavigableSet<Long> navigableSet = new TreeSet<>();
        Collection<Long> emptyNavigableSet = CollectionUtilities.getEmptyCollection(navigableSet);
        assertSame("Should return Collections.emptyNavigableSet() for NavigableSet", Collections.emptyNavigableSet(), emptyNavigableSet);
        assertTrue("Returned navigable set must be empty", emptyNavigableSet.isEmpty());

        // ----- Other collection type (ArrayDeque) -----
        Collection<Character> deque = new ArrayDeque<>();
        Collection<Character> emptyOther = CollectionUtilities.getEmptyCollection(deque);
        assertSame("Other collection types should default to Collections.emptyList()", Collections.emptyList(), emptyOther);
        assertTrue("Returned collection must be empty", emptyOther.isEmpty());

        // ----- Null handling -----
        try {
            CollectionUtilities.getEmptyCollection(null);
            fail("Expected NullPointerException when collection argument is null");
        } catch (NullPointerException ignored) {}
    }
}
