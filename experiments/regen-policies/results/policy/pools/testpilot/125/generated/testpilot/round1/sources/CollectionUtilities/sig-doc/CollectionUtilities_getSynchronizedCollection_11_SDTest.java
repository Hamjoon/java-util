package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class CollectionUtilities_getSynchronizedCollection_11_SDTest {

    @Test
    public void testGetSynchronizedCollection() {
        // ----- List -----
        List<Integer> list = new ArrayList<>(Arrays.asList(1, 2, 3));
        Collection<Integer> syncList = CollectionUtilities.getSynchronizedCollection(list);
        assertNotSame("Synchronized wrapper should be a different instance", list, syncList);
        assertTrue("Wrapper class name should indicate synchronization",
                syncList.getClass().getName().contains("Synchronized"));
        syncList.add(4);
        assertTrue("Modification through wrapper must affect original list", list.contains(4));

        // ----- Set -----
        Set<String> set = new HashSet<>(Arrays.asList("a", "b"));
        Collection<String> syncSet = CollectionUtilities.getSynchronizedCollection(set);
        assertNotSame(set, syncSet);
        assertTrue(syncSet.getClass().getName().contains("Synchronized"));
        syncSet.add("c");
        assertTrue(set.contains("c"));

        // ----- SortedSet (TreeSet) -----
        SortedSet<Long> sortedSet = new TreeSet<>(Arrays.asList(10L, 20L));
        Collection<Long> syncSortedSet = CollectionUtilities.getSynchronizedCollection(sortedSet);
        assertNotSame(sortedSet, syncSortedSet);
        assertTrue(syncSortedSet.getClass().getName().contains("Synchronized"));
        syncSortedSet.add(30L);
        assertTrue(sortedSet.contains(30L));

        // ----- NavigableSet (TreeSet implements NavigableSet) -----
        NavigableSet<Double> navigableSet = new TreeSet<>(Arrays.asList(1.1, 2.2));
        Collection<Double> syncNavigableSet = CollectionUtilities.getSynchronizedCollection(navigableSet);
        assertNotSame(navigableSet, syncNavigableSet);
        assertTrue(syncNavigableSet.getClass().getName().contains("Synchronized"));
        syncNavigableSet.add(3.3);
        assertTrue(navigableSet.contains(3.3));

        // ----- Generic Collection (ArrayDeque) -----
        Collection<Character> deque = new ArrayDeque<>(Arrays.asList('x', 'y'));
        Collection<Character> syncDeque = CollectionUtilities.getSynchronizedCollection(deque);
        assertNotSame(deque, syncDeque);
        assertTrue(syncDeque.getClass().getName().contains("Synchronized"));
        syncDeque.add('z');
        assertTrue(deque.contains('z'));

        // ----- Null handling -----
        try {
            CollectionUtilities.getSynchronizedCollection(null);
            fail("Expected NullPointerException when passing null");
        } catch (NullPointerException e) {
            assertThat(e.getMessage(), containsString("null"));
        }
    }
}
