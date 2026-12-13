package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import java.util.*;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class CollectionUtilities_getCheckedCollection_10_SDTest {

    @Test
    public void testGetCheckedCollection() {
        // ---------- List case ----------
        List<String> list = new ArrayList<>(Arrays.asList("a", "b"));
        Collection<String> checkedList = CollectionUtilities.getCheckedCollection(list, String.class);
        // The wrapper class name should contain "CheckedRandomAccessList"
        assertThat(checkedList.getClass().getName(), containsString("CheckedRandomAccessList"));
        // Adding a correct type works
        checkedList.add("c");
        // Adding a wrong type throws ClassCastException
        try {
            // need to cast via Object to bypass compile‑time check
            checkedList.add((String) (Object) Integer.valueOf(42));
            fail("Expected ClassCastException when adding wrong element type to checked List");
        } catch (ClassCastException ignored) {
        }

        // ---------- SortedSet case ----------
        SortedSet<Integer> sortedSet = new TreeSet<>(Arrays.asList(1, 2));
        Collection<Integer> checkedSortedSet = CollectionUtilities.getCheckedCollection(sortedSet, Integer.class);
        // Wrapper class name should contain "CheckedSortedSet"
        assertThat(checkedSortedSet.getClass().getName(), containsString("CheckedSortedSet"));
        checkedSortedSet.add(3);
        try {
            checkedSortedSet.add((Integer) (Object) "not an integer");
            fail("Expected ClassCastException when adding wrong element type to checked SortedSet");
        } catch (ClassCastException ignored) {
        }

        // ---------- NavigableSet case ----------
        NavigableSet<Double> navigableSet = new TreeSet<>(Arrays.asList(1.0, 2.0));
        Collection<Double> checkedNavigableSet = CollectionUtilities.getCheckedCollection(navigableSet, Double.class);
        // Wrapper class name should contain "CheckedNavigableSet"
        assertThat(checkedNavigableSet.getClass().getName(), containsString("CheckedNavigableSet"));
        checkedNavigableSet.add(3.14);
        try {
            checkedNavigableSet.add((Double) (Object) Boolean.TRUE);
            fail("Expected ClassCastException when adding wrong element type to checked NavigableSet");
        } catch (ClassCastException ignored) {
        }

        // ---------- Generic Collection case (neither Set nor List) ----------
        Collection<String> genericColl = new ArrayDeque<>(Arrays.asList("x", "y"));
        Collection<String> checkedGeneric = CollectionUtilities.getCheckedCollection(genericColl, String.class);
        // Wrapper class name should contain "CheckedCollection"
        assertThat(checkedGeneric.getClass().getName(), containsString("CheckedCollection"));
        checkedGeneric.add("z");
        try {
            checkedGeneric.add((String) (Object) Long.valueOf(123L));
            fail("Expected ClassCastException when adding wrong element type to checked Collection");
        } catch (ClassCastException ignored) {
        }

        // ---------- Null handling ----------
        try {
            CollectionUtilities.getCheckedCollection(null, String.class);
            fail("Expected NullPointerException when collection argument is null");
        } catch (NullPointerException ignored) {
        }

        try {
            CollectionUtilities.getCheckedCollection(list, null);
            fail("Expected NullPointerException when type argument is null");
        } catch (NullPointerException ignored) {
        }
    }
}
