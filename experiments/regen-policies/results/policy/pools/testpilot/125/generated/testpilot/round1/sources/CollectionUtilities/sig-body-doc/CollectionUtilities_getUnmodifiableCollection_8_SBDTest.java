package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class CollectionUtilities_getUnmodifiableCollection_8_SBDTest {

    @Test
    public void testGetUnmodifiableCollection() {
        // ----- NavigableSet -----
        NavigableSet<Integer> navSet = new TreeSet<>(Arrays.asList(1, 2, 3));
        Collection<Integer> unmodNav = CollectionUtilities.getUnmodifiableCollection(navSet);
        assertThat(unmodNav, instanceOf(NavigableSet.class));
        assertEquals(3, unmodNav.size());
        try {
            ((NavigableSet<Integer>) unmodNav).add(4);
            fail("Expected UnsupportedOperationException for NavigableSet");
        } catch (UnsupportedOperationException ignored) { }

        // ----- SortedSet (but not NavigableSet) -----
        SortedSet<String> sortedSet = Collections.unmodifiableSortedSet(
                new TreeSet<>(Arrays.asList("a", "b", "c")));
        Collection<String> unmodSorted = CollectionUtilities.getUnmodifiableCollection(sortedSet);
        assertThat(unmodSorted, instanceOf(SortedSet.class));
        assertThat(unmodSorted, not(instanceOf(NavigableSet.class)));
        assertEquals(3, unmodSorted.size());
        try {
            ((SortedSet<String>) unmodSorted).add("d");
            fail("Expected UnsupportedOperationException for SortedSet");
        } catch (UnsupportedOperationException ignored) { }

        // ----- Set -----
        Set<Double> hashSet = new HashSet<>(Arrays.asList(1.1, 2.2));
        Collection<Double> unmodSet = CollectionUtilities.getUnmodifiableCollection(hashSet);
        assertThat(unmodSet, instanceOf(Set.class));
        assertThat(unmodSet, not(instanceOf(SortedSet.class)));
        assertEquals(2, unmodSet.size());
        try {
            ((Set<Double>) unmodSet).add(3.3);
            fail("Expected UnsupportedOperationException for Set");
        } catch (UnsupportedOperationException ignored) { }

        // ----- List -----
        List<String> arrayList = new ArrayList<>(Arrays.asList("x", "y"));
        Collection<String> unmodList = CollectionUtilities.getUnmodifiableCollection(arrayList);
        assertThat(unmodList, instanceOf(List.class));
        assertThat(unmodList, not(instanceOf(Set.class)));
        assertEquals(2, unmodList.size());
        try {
            ((List<String>) unmodList).add("z");
            fail("Expected UnsupportedOperationException for List");
        } catch (UnsupportedOperationException ignored) { }

        // ----- Generic Collection (neither Set nor List) -----
        Collection<Integer> deque = new ArrayDeque<>(Arrays.asList(5, 6, 7));
        Collection<Integer> unmodDeque = CollectionUtilities.getUnmodifiableCollection(deque);
        assertThat(unmodDeque, instanceOf(Collection.class));
        assertThat(unmodDeque, not(anyOf(instanceOf(Set.class), instanceOf(List.class), instanceOf(SortedSet.class), instanceOf(NavigableSet.class))));
        assertEquals(3, unmodDeque.size());
        try {
            unmodDeque.add(8);
            fail("Expected UnsupportedOperationException for generic Collection");
        } catch (UnsupportedOperationException ignored) { }

        // ----- Null handling -----
        try {
            CollectionUtilities.getUnmodifiableCollection(null);
            fail("Expected NullPointerException for null argument");
        } catch (NullPointerException e) {
            assertEquals("Collection must not be null", e.getMessage());
        }
    }
}
