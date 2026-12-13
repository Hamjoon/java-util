package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.*;

public class CollectionUtilities_getUnmodifiableCollection_8_SBDTest {

    @Test
    public void testGetUnmodifiableCollection() {
        // ----- List -----
        List<String> mutableList = new ArrayList<>(Arrays.asList("a", "b"));
        Collection<String> unmodList = CollectionUtilities.getUnmodifiableCollection(mutableList);
        assertTrue(unmodList instanceof List);
        assertThat(unmodList, Matchers.instanceOf(List.class));
        assertEquals(mutableList, unmodList);
        try {
            ((List<String>) unmodList).add("c");
            fail("Expected UnsupportedOperationException when adding to unmodifiable List");
        } catch (UnsupportedOperationException ignored) {}

        // ----- Set -----
        Set<Integer> mutableSet = new HashSet<>(Arrays.asList(1, 2, 3));
        Collection<Integer> unmodSet = CollectionUtilities.getUnmodifiableCollection(mutableSet);
        assertTrue(unmodSet instanceof Set);
        try {
            ((Set<Integer>) unmodSet).remove(1);
            fail("Expected UnsupportedOperationException when removing from unmodifiable Set");
        } catch (UnsupportedOperationException ignored) {}

        // ----- SortedSet -----
        SortedSet<String> mutableSorted = new TreeSet<>(Arrays.asList("x", "y"));
        Collection<String> unmodSorted = CollectionUtilities.getUnmodifiableCollection(mutableSorted);
        assertTrue(unmodSorted instanceof SortedSet);
        assertTrue(unmodSorted instanceof Set);
        try {
            ((SortedSet<String>) unmodSorted).add("z");
            fail("Expected UnsupportedOperationException when adding to unmodifiable SortedSet");
        } catch (UnsupportedOperationException ignored) {}

        // ----- NavigableSet -----
        NavigableSet<Integer> mutableNav = new TreeSet<>(Arrays.asList(5, 6));
        Collection<Integer> unmodNav = CollectionUtilities.getUnmodifiableCollection(mutableNav);
        assertTrue(unmodNav instanceof NavigableSet);
        try {
            ((NavigableSet<Integer>) unmodNav).pollFirst();
            fail("Expected UnsupportedOperationException when polling from unmodifiable NavigableSet");
        } catch (UnsupportedOperationException ignored) {}

        // ----- Generic Collection (ArrayDeque) -----
        Collection<String> mutableColl = new ArrayDeque<>(Arrays.asList("p", "q"));
        Collection<String> unmodColl = CollectionUtilities.getUnmodifiableCollection(mutableColl);
        assertFalse(unmodColl instanceof List);
        assertFalse(unmodColl instanceof Set);
        try {
            unmodColl.add("r");
            fail("Expected UnsupportedOperationException when adding to unmodifiable generic Collection");
        } catch (UnsupportedOperationException ignored) {}

        // ----- Null handling -----
        try {
            CollectionUtilities.getUnmodifiableCollection(null);
            fail("Expected NullPointerException when passing null");
        } catch (NullPointerException npe) {
            assertThat(npe.getMessage(), Matchers.containsString("Collection must not be null"));
        }
    }
}
