package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.NavigableSet;
import java.util.Set;
import java.util.SortedSet;
import java.util.TreeSet;

/**
 * Tests for {@link CollectionUtilities#getCheckedCollection(java.util.Collection, Class)}.
 */
public class CollectionUtilities_getCheckedCollection_10_SBDTest {

    @Test
    public void testGetCheckedCollection() {
        // ----- List (checkedList) -----
        List<String> list = new ArrayList<>(Arrays.asList("one", "two"));
        Collection<String> checkedList = CollectionUtilities.getCheckedCollection(list, String.class);
        // The JDK may return either CheckedList or CheckedRandomAccessList depending on the list implementation.
        assertThat(checkedList.getClass().getName(),
                Matchers.anyOf(
                        Matchers.containsString("CheckedList"),
                        Matchers.containsString("CheckedRandomAccessList")
                ));
        // adding correct type works
        checkedList.add("three");
        // adding wrong type throws ClassCastException
        try {
            // need an Object that is not a String; cast to String to bypass compile‑time check
            @SuppressWarnings("unchecked")
            String bad = (String) (Object) Integer.valueOf(42);
            checkedList.add(bad);
            fail("Expected ClassCastException when adding wrong element type to checked List");
        } catch (ClassCastException ignored) {
        }

        // ----- Set (checkedSet) -----
        Set<Integer> set = new HashSet<>(Arrays.asList(1, 2, 3));
        Collection<Integer> checkedSet = CollectionUtilities.getCheckedCollection(set, Integer.class);
        assertThat(checkedSet.getClass().getName(), Matchers.containsString("CheckedSet"));
        checkedSet.add(4);
        try {
            @SuppressWarnings("unchecked")
            Integer bad = (Integer) (Object) "not an integer";
            checkedSet.add(bad);
            fail("Expected ClassCastException when adding wrong element type to checked Set");
        } catch (ClassCastException ignored) {
        }

        // ----- SortedSet (checkedSortedSet) -----
        SortedSet<Double> sorted = new TreeSet<>(Arrays.asList(1.1, 2.2));
        Collection<Double> checkedSorted = CollectionUtilities.getCheckedCollection(sorted, Double.class);
        assertThat(checkedSorted.getClass().getName(), Matchers.containsString("CheckedSortedSet"));
        checkedSorted.add(3.3);
        try {
            @SuppressWarnings("unchecked")
            Double bad = (Double) (Object) "bad";
            checkedSorted.add(bad);
            fail("Expected ClassCastException when adding wrong element type to checked SortedSet");
        } catch (ClassCastException ignored) {
        }

        // ----- NavigableSet (checkedNavigableSet) -----
        NavigableSet<Long> navigable = new TreeSet<>(Arrays.asList(10L, 20L));
        Collection<Long> checkedNav = CollectionUtilities.getCheckedCollection(navigable, Long.class);
        assertThat(checkedNav.getClass().getName(), Matchers.containsString("CheckedNavigableSet"));
        checkedNav.add(30L);
        try {
            @SuppressWarnings("unchecked")
            Long bad = (Long) (Object) "bad";
            checkedNav.add(bad);
            fail("Expected ClassCastException when adding wrong element type to checked NavigableSet");
        } catch (ClassCastException ignored) {
        }

        // ----- Null collection -----
        try {
            CollectionUtilities.getCheckedCollection(null, String.class);
            fail("Expected NullPointerException for null collection");
        } catch (NullPointerException e) {
            assertEquals("Collection must not be null", e.getMessage());
        }

        // ----- Null type -----
        try {
            CollectionUtilities.getCheckedCollection(list, null);
            fail("Expected NullPointerException for null type");
        } catch (NullPointerException e) {
            assertEquals("Type (Class) must not be null", e.getMessage());
        }
    }
}
