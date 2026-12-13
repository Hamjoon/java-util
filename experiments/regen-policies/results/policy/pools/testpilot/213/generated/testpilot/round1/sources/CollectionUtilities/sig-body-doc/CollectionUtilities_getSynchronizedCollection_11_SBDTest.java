package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import java.util.*;
import static org.junit.Assert.*;

public class CollectionUtilities_getSynchronizedCollection_11_SBDTest {

    @Test
    public void testGetSynchronizedCollection() {
        // 1. Null handling – should throw NPE with the expected message
        try {
            CollectionUtilities.getSynchronizedCollection(null);
            fail("Expected NullPointerException for null argument");
        } catch (NullPointerException e) {
            assertEquals("Collection must not be null", e.getMessage());
        }

        // 2. List – should be wrapped with a synchronized List
        List<Integer> list = new ArrayList<>(Arrays.asList(1, 2, 3));
        Collection<Integer> syncList = CollectionUtilities.getSynchronizedCollection(list);
        assertNotSame("Synchronized wrapper must be a different instance", list, syncList);
        assertTrue("Wrapper class name should indicate synchronization",
                syncList.getClass().getName().contains("Synchronized"));
        syncList.add(4);
        assertTrue("Modification through wrapper must affect original list", list.contains(4));

        // 3. Set – should be wrapped with a synchronized Set
        Set<String> set = new HashSet<>(Arrays.asList("a", "b"));
        Collection<String> syncSet = CollectionUtilities.getSynchronizedCollection(set);
        assertNotSame(set, syncSet);
        assertTrue(syncSet.getClass().getName().contains("Synchronized"));
        syncSet.remove("a");
        assertFalse("Removal through wrapper must affect original set", set.contains("a"));

        // 4. SortedSet – should be wrapped with a synchronized SortedSet (or NavigableSet)
        SortedSet<Integer> sorted = new TreeSet<>(Arrays.asList(5, 6));
        Collection<Integer> syncSorted = CollectionUtilities.getSynchronizedCollection(sorted);
        assertNotSame(sorted, syncSorted);
        assertTrue(syncSorted.getClass().getName().contains("Synchronized"));
        assertTrue("Wrapper should still be a SortedSet", syncSorted instanceof SortedSet);
        assertEquals(Integer.valueOf(5), ((SortedSet<Integer>) syncSorted).first());

        // 5. Generic Collection (neither List nor Set) – should be wrapped with a synchronized Collection
        Collection<Integer> deque = new ArrayDeque<>(Arrays.asList(7, 8));
        Collection<Integer> syncColl = CollectionUtilities.getSynchronizedCollection(deque);
        assertNotSame(deque, syncColl);
        assertTrue(syncColl.getClass().getName().contains("Synchronized"));
        assertTrue(syncColl.containsAll(Arrays.asList(7, 8)));
    }
}
