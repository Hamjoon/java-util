package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import java.util.*;
import static org.junit.Assert.*;

public class CollectionUtilities_getCheckedCollection_10_SDTest {

    @Test
    public void testGetCheckedCollection() {
        // ----- List (checkedList) -----
        List<String> list = new ArrayList<>(Arrays.asList("a", "b"));
        Collection<String> checkedList = CollectionUtilities.getCheckedCollection(list, String.class);
        // The wrapper should be a different instance
        assertNotSame("Checked list should be a different instance", list, checkedList);
        // Adding a correct type works
        checkedList.add("c");
        assertEquals("Checked list should contain three elements", 3, checkedList.size());
        // Adding a wrong type throws ClassCastException
        try {
            ((Collection) checkedList).add(1); // raw add to bypass compile‑time generics
            fail("Expected ClassCastException when adding Integer to String‑checked collection");
        } catch (ClassCastException expected) {
            // expected
        }

        // ----- SortedSet (checkedSortedSet) -----
        SortedSet<Integer> sortedSet = new TreeSet<>(Arrays.asList(1, 2));
        Collection<Integer> checkedSortedSet = CollectionUtilities.getCheckedCollection(sortedSet, Integer.class);
        assertNotSame("Checked sorted set should be a different instance", sortedSet, checkedSortedSet);
        // Adding a correct type works
        checkedSortedSet.add(3);
        assertTrue("Checked sorted set should contain the newly added element",
                ((SortedSet<?>) checkedSortedSet).contains(3));
        // Adding a wrong type throws ClassCastException
        try {
            ((Collection) checkedSortedSet).add("bad");
            fail("Expected ClassCastException when adding String to Integer‑checked collection");
        } catch (ClassCastException expected) {
            // expected
        }

        // ----- Null collection argument -----
        try {
            CollectionUtilities.getCheckedCollection(null, String.class);
            fail("Expected NullPointerException for null collection argument");
        } catch (NullPointerException expected) {
            // expected
        }

        // ----- Null type argument -----
        try {
            CollectionUtilities.getCheckedCollection(list, null);
            fail("Expected NullPointerException for null type argument");
        } catch (NullPointerException expected) {
            // expected
        }
    }
}
