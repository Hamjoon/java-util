package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.*;

public class CollectionUtilities_getSynchronizedCollection_11_SDTest {

    @Test
    public void testGetSynchronizedCollection() {
        // ----- List -----
        List<Integer> list = new ArrayList<>(Arrays.asList(1, 2, 3));
        Collection<Integer> syncList = CollectionUtilities.getSynchronizedCollection(list);
        assertNotSame("Wrapper should be a different instance", list, syncList);
        assertEquals("Wrapper should contain same elements", list, syncList);
        // The JDK returns a SynchronizedRandomAccessList for ArrayList, which still contains "Synchronized"
        assertThat("Wrapper class should be a synchronized List",
                syncList.getClass().getName(), Matchers.containsString("Synchronized"));
        syncList.add(4);
        assertTrue("Underlying list should reflect added element", list.contains(4));

        // ----- Set -----
        Set<String> set = new HashSet<>(Set.of("a", "b"));
        Collection<String> syncSet = CollectionUtilities.getSynchronizedCollection(set);
        assertNotSame(set, syncSet);
        assertEquals(set, syncSet);
        assertThat(syncSet.getClass().getName(), Matchers.containsString("SynchronizedSet"));
        syncSet.remove("a");
        assertFalse("Underlying set should reflect removal", set.contains("a"));

        // ----- SortedSet -----
        SortedSet<Integer> sorted = new TreeSet<>(Arrays.asList(5, 6));
        Collection<Integer> syncSorted = CollectionUtilities.getSynchronizedCollection(sorted);
        assertNotSame(sorted, syncSorted);
        assertEquals(sorted, syncSorted);
        assertThat(syncSorted.getClass().getName(), Matchers.containsString("SynchronizedSortedSet"));
        syncSorted.add(7);
        assertTrue("Underlying sorted set should reflect added element", sorted.contains(7));

        // ----- NavigableSet (most specific) -----
        NavigableSet<Integer> navigable = new TreeSet<>(Arrays.asList(8, 9));
        Collection<Integer> syncNav = CollectionUtilities.getSynchronizedCollection(navigable);
        assertNotSame(navigable, syncNav);
        assertEquals(navigable, syncNav);
        assertThat(syncNav.getClass().getName(), Matchers.containsString("SynchronizedNavigableSet"));
        syncNav.remove(8);
        assertFalse("Underlying navigable set should reflect removal", navigable.contains(8));

        // ----- Null handling -----
        try {
            CollectionUtilities.getSynchronizedCollection(null);
            fail("Expected NullPointerException for null argument");
        } catch (NullPointerException e) {
            assertThat(e.getMessage(), Matchers.containsString("null"));
        }
    }
}
