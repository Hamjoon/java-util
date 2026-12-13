package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CollectionUtilities_getSynchronizedCollection_11_SBTest {

    @Test
    public void testGetSynchronizedCollection() {
        // null argument must throw NPE
        try {
            CollectionUtilities.getSynchronizedCollection(null);
            fail("Expected NullPointerException for null argument");
        } catch (NullPointerException ignored) {
        }

        // List -> synchronized List
        List<Integer> list = new ArrayList<>();
        list.add(1);
        Collection<Integer> syncList = CollectionUtilities.getSynchronizedCollection(list);
        assertNotSame("Synchronized wrapper should be a different instance", list, syncList);
        assertTrue("Wrapper class should be a synchronized collection",
                syncList.getClass().getName().startsWith("java.util.Collections$Synchronized"));
        assertTrue("Wrapper should still be a List", syncList instanceof List);
        assertEquals(1, syncList.size());

        // Set -> synchronized Set
        Set<String> set = new HashSet<>();
        set.add("a");
        Collection<String> syncSet = CollectionUtilities.getSynchronizedCollection(set);
        assertNotSame("Synchronized wrapper should be a different instance", set, syncSet);
        assertTrue("Wrapper class should be a synchronized collection",
                syncSet.getClass().getName().startsWith("java.util.Collections$Synchronized"));
        assertTrue("Wrapper should still be a Set", syncSet instanceof Set);
        assertEquals(1, syncSet.size());

        // NavigableSet (TreeSet) -> synchronized NavigableSet
        NavigableSet<Integer> navSet = new TreeSet<>();
        navSet.add(5);
        Collection<Integer> syncNavSet = CollectionUtilities.getSynchronizedCollection(navSet);
        assertNotSame("Synchronized wrapper should be a different instance", navSet, syncNavSet);
        assertTrue("Wrapper class should be a synchronized collection",
                syncNavSet.getClass().getName().startsWith("java.util.Collections$Synchronized"));
        assertTrue("Wrapper should still be a NavigableSet", syncNavSet instanceof NavigableSet);
        assertEquals(1, syncNavSet.size());

        // Generic Collection (ArrayDeque) -> synchronized Collection
        Collection<Double> deque = new ArrayDeque<>();
        deque.add(3.14);
        Collection<Double> syncDeque = CollectionUtilities.getSynchronizedCollection(deque);
        assertNotSame("Synchronized wrapper should be a different instance", deque, syncDeque);
        assertTrue("Wrapper class should be a synchronized collection",
                syncDeque.getClass().getName().startsWith("java.util.Collections$Synchronized"));
        assertEquals(1, syncDeque.size());
    }
}
