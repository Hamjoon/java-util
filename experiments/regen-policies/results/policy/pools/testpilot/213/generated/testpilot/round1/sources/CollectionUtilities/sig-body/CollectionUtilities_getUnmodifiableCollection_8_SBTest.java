package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import com.cedarsoftware.util.convert.CollectionsWrappers;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.*;

public class CollectionUtilities_getUnmodifiableCollection_8_SBTest {

    @Test
    public void testGetUnmodifiableCollection() {
        // ----- null argument -------------------------------------------------
        try {
            CollectionUtilities.getUnmodifiableCollection(null);
            fail("Expected NullPointerException for null argument");
        } catch (NullPointerException ignored) {
        }

        // ----- NavigableSet --------------------------------------------------
        NavigableSet<Integer> navSet = new TreeSet<>();
        navSet.add(1);
        Collection<Integer> unmodNav = CollectionUtilities.getUnmodifiableCollection(navSet);
        assertThat(unmodNav, Matchers.instanceOf(NavigableSet.class));
        // view reflects changes in the original
        navSet.add(2);
        assertTrue(unmodNav.contains(2));
        // modification through the view is prohibited
        try {
            unmodNav.add(3);
            fail("Expected UnsupportedOperationException for NavigableSet view");
        } catch (UnsupportedOperationException ignored) {
        }

        // ----- SortedSet (non‑Navigable) ------------------------------------
        SortedSet<String> sortedSet = Collections.unmodifiableSortedSet(new TreeSet<>(Arrays.asList("a", "b")));
        Collection<String> unmodSorted = CollectionUtilities.getUnmodifiableCollection(sortedSet);
        assertThat(unmodSorted, Matchers.instanceOf(SortedSet.class));
        // still unmodifiable
        try {
            unmodSorted.add("c");
            fail("Expected UnsupportedOperationException for SortedSet view");
        } catch (UnsupportedOperationException ignored) {
        }

        // ----- Set -----------------------------------------------------------
        Set<Double> hashSet = new HashSet<>(Arrays.asList(1.1, 2.2));
        Collection<Double> unmodSet = CollectionUtilities.getUnmodifiableCollection(hashSet);
        assertThat(unmodSet, Matchers.instanceOf(Set.class));
        try {
            unmodSet.remove(1.1);
            fail("Expected UnsupportedOperationException for Set view");
        } catch (UnsupportedOperationException ignored) {
        }

        // ----- List ----------------------------------------------------------
        List<String> arrayList = new ArrayList<>(Arrays.asList("x", "y"));
        Collection<String> unmodList = CollectionUtilities.getUnmodifiableCollection(arrayList);
        assertThat(unmodList, Matchers.instanceOf(List.class));
        try {
            unmodList.add("z");
            fail("Expected UnsupportedOperationException for List view");
        } catch (UnsupportedOperationException ignored) {
        }

        // ----- Generic Collection (neither Set nor List nor SortedSet) ------
        Collection<Integer> deque = new ArrayDeque<>(Arrays.asList(5, 6, 7));
        Collection<Integer> unmodColl = CollectionUtilities.getUnmodifiableCollection(deque);
        // It should be a plain unmodifiable Collection, not any of the more specific types
        assertFalse(unmodColl instanceof List);
        assertFalse(unmodColl instanceof Set);
        assertFalse(unmodColl instanceof SortedSet);
        assertFalse(unmodColl instanceof NavigableSet);
        try {
            unmodColl.clear();
            fail("Expected UnsupportedOperationException for generic Collection view");
        } catch (UnsupportedOperationException ignored) {
        }
    }
}
