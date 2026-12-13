package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import com.cedarsoftware.util.convert.CollectionsWrappers;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CollectionUtilities_getSynchronizedCollection_11_SBTest {

    @Test
    public void testGetSynchronizedCollection() {
        // List → synchronizedList
        List<Integer> list = new ArrayList<>(Arrays.asList(1, 2, 3));
        Collection<Integer> syncList = CollectionUtilities.getSynchronizedCollection(list);
        assertNotSame("List wrapper should be a different instance", list, syncList);
        assertTrue("List wrapper class name should contain 'Synchronized'",
                syncList.getClass().getName().contains("Synchronized"));
        syncList.add(4);
        assertEquals("Original list should reflect modifications made through wrapper", 4, list.size());

        // Set → synchronizedSet
        Set<String> set = new HashSet<>(Arrays.asList("a", "b"));
        Collection<String> syncSet = CollectionUtilities.getSynchronizedCollection(set);
        assertNotSame("Set wrapper should be a different instance", set, syncSet);
        assertTrue("Set wrapper class name should contain 'Synchronized'",
                syncSet.getClass().getName().contains("Synchronized"));
        syncSet.remove("a");
        assertFalse("Original set should reflect removal through wrapper", set.contains("a"));

        // SortedSet → synchronizedSortedSet
        SortedSet<Integer> sortedSet = new TreeSet<>(Arrays.asList(5, 1, 3));
        Collection<Integer> syncSortedSet = CollectionUtilities.getSynchronizedCollection(sortedSet);
        assertNotSame("SortedSet wrapper should be a different instance", sortedSet, syncSortedSet);
        assertTrue("SortedSet wrapper class name should contain 'Synchronized'",
                syncSortedSet.getClass().getName().contains("Synchronized"));

        // NavigableSet → synchronizedNavigableSet
        NavigableSet<Integer> navigableSet = new TreeSet<>(Arrays.asList(10, 20));
        Collection<Integer> syncNavigableSet = CollectionUtilities.getSynchronizedCollection(navigableSet);
        assertNotSame("NavigableSet wrapper should be a different instance", navigableSet, syncNavigableSet);
        assertTrue("NavigableSet wrapper class name should contain 'Synchronized'",
                syncNavigableSet.getClass().getName().contains("Synchronized"));

        // Generic Collection (Queue) → synchronizedCollection
        Queue<String> queue = new ArrayDeque<>(Arrays.asList("x", "y"));
        Collection<String> syncCollection = CollectionUtilities.getSynchronizedCollection(queue);
        assertNotSame("Generic collection wrapper should be a different instance", queue, syncCollection);
        assertTrue("Generic collection wrapper class name should contain 'Synchronized'",
                syncCollection.getClass().getName().contains("Synchronized"));

        // Null argument should throw NullPointerException
        try {
            CollectionUtilities.getSynchronizedCollection(null);
            fail("Expected NullPointerException when collection is null");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
