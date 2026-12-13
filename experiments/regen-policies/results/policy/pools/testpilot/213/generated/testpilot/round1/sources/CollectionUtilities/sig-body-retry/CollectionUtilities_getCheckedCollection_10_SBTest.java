package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CollectionUtilities_getCheckedCollection_10_SBTest {

    @Test
    public void testGetCheckedCollection() {
        // ----- List branch -----
        List<String> stringList = new ArrayList<>();
        Collection<String> checkedList = CollectionUtilities.getCheckedCollection(stringList, String.class);
        assertTrue("Returned collection should still be a List", checkedList instanceof List);
        // Adding a correct type works
        checkedList.add("hello");
        assertEquals(1, checkedList.size());
        // Adding an incorrect type throws ClassCastException
        try {
            @SuppressWarnings("unchecked")
            Collection raw = checkedList; // raw to bypass compile‑time generics
            raw.add(123); // int is not a String
            fail("Expected ClassCastException when adding wrong type to checked List");
        } catch (ClassCastException expected) {
            // expected
        }

        // ----- Set branch -----
        Set<Integer> intSet = new HashSet<>();
        Collection<Integer> checkedSet = CollectionUtilities.getCheckedCollection(intSet, Integer.class);
        assertTrue("Returned collection should still be a Set", checkedSet instanceof Set);
        checkedSet.add(42);
        assertTrue(checkedSet.contains(42));
        try {
            @SuppressWarnings("unchecked")
            Collection raw = checkedSet;
            raw.add("not an integer");
            fail("Expected ClassCastException when adding wrong type to checked Set");
        } catch (ClassCastException expected) {
            // expected
        }

        // ----- Generic Collection branch (e.g., Queue) -----
        Queue<Double> doubleQueue = new LinkedList<>();
        Collection<Double> checkedQueue = CollectionUtilities.getCheckedCollection(doubleQueue, Double.class);
        // The checked collection may be wrapped and not implement Queue directly,
        // but it should still behave like a Queue for the purposes of this test.
        assertTrue("Returned collection should be a Collection", checkedQueue instanceof Collection);
        checkedQueue.add(3.14);
        // Verify queue semantics via the original Queue reference
        assertEquals(Double.valueOf(3.14), ((Queue<Double>) checkedQueue).peek());
        try {
            @SuppressWarnings("unchecked")
            Collection raw = checkedQueue;
            raw.add("string");
            fail("Expected ClassCastException when adding wrong type to checked Collection");
        } catch (ClassCastException expected) {
            // expected
        }

        // ----- Null collection argument -----
        try {
            CollectionUtilities.getCheckedCollection(null, String.class);
            fail("Expected NullPointerException for null collection");
        } catch (NullPointerException expected) {
            // expected
        }

        // ----- Null type argument -----
        try {
            CollectionUtilities.getCheckedCollection(new ArrayList<>(), null);
            fail("Expected NullPointerException for null type");
        } catch (NullPointerException expected) {
            // expected
        }
    }
}
