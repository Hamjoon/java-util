package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CollectionUtilities_getSynchronizedCollection_11_SBDTest {

    @Test
    public void testGetSynchronizedCollection() {
        // 1. List → should be wrapped as a synchronized List implementation
        List<Integer> list = new ArrayList<>(Arrays.asList(1, 2));
        Collection<Integer> syncList = CollectionUtilities.getSynchronizedCollection(list);
        assertNotNull(syncList);
        // The concrete class is a private inner class of java.util.Collections.
        // It may be SynchronizedList or SynchronizedRandomAccessList, so we only
        // assert that the name contains the expected keywords.
        String syncListClassName = syncList.getClass().getName();
        assertTrue("Expected a synchronized List wrapper, got: " + syncListClassName,
                syncListClassName.contains("Synchronized") && syncListClassName.contains("List"));
        syncList.add(3);
        assertEquals(Arrays.asList(1, 2, 3), list);

        // 2. Set → should be wrapped as a synchronized Set implementation
        Set<String> set = new HashSet<>(Arrays.asList("a", "b"));
        Collection<String> syncSet = CollectionUtilities.getSynchronizedCollection(set);
        assertNotNull(syncSet);
        assertTrue("Expected a synchronized Set wrapper, got: " + syncSet.getClass().getName(),
                syncSet.getClass().getName().contains("SynchronizedSet"));
        syncSet.add("c");
        assertTrue(set.containsAll(Arrays.asList("a", "b", "c")));

        // 3. SortedSet (but not NavigableSet) → should be wrapped as SynchronizedSortedSet
        SortedSet<Integer> sortedSet = new TreeSet<>(Arrays.asList(5, 1, 3));
        Collection<Integer> syncSortedSet = CollectionUtilities.getSynchronizedCollection(sortedSet);
        assertNotNull(syncSortedSet);
        assertTrue("Expected a synchronized SortedSet wrapper, got: " + syncSortedSet.getClass().getName(),
                syncSortedSet.getClass().getName().contains("SynchronizedSortedSet"));
        syncSortedSet.add(2);
        assertTrue(sortedSet.containsAll(Arrays.asList(1, 2, 3, 5)));

        // 4. NavigableSet → should be wrapped as SynchronizedNavigableSet
        NavigableSet<Integer> navigableSet = new TreeSet<>(Arrays.asList(10, 20));
        Collection<Integer> syncNavigableSet = CollectionUtilities.getSynchronizedCollection(navigableSet);
        assertNotNull(syncNavigableSet);
        assertTrue("Expected a synchronized NavigableSet wrapper, got: " + syncNavigableSet.getClass().getName(),
                syncNavigableSet.getClass().getName().contains("SynchronizedNavigableSet"));
        syncNavigableSet.add(30);
        assertTrue(navigableSet.containsAll(Arrays.asList(10, 20, 30)));

        // 5. Generic Collection (neither List, Set, SortedSet nor NavigableSet) → SynchronizedCollection
        Collection<Double> generic = new ArrayDeque<>(Arrays.asList(1.1, 2.2));
        Collection<Double> syncGeneric = CollectionUtilities.getSynchronizedCollection(generic);
        assertNotNull(syncGeneric);
        assertTrue("Expected a synchronized generic Collection wrapper, got: " + syncGeneric.getClass().getName(),
                syncGeneric.getClass().getName().contains("SynchronizedCollection"));
        syncGeneric.add(3.3);
        assertTrue(generic.containsAll(Arrays.asList(1.1, 2.2, 3.3)));

        // 6. Null handling – should throw NullPointerException (message not asserted to allow implementation flexibility)
        try {
            CollectionUtilities.getSynchronizedCollection(null);
            fail("Expected NullPointerException for null argument");
        } catch (NullPointerException e) {
            // Accept any NPE; optional check for a non‑null message
            assertNotNull(e.getMessage());
        }
    }
}
