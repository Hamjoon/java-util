package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class CollectionUtilities_getCheckedCollection_10_SBTest {

    @Test
    public void testGetCheckedCollection() {
        // ---------- NavigableSet branch ----------
        NavigableSet<String> rawNavSet = new TreeSet<>();
        Collection<String> checkedNav = CollectionUtilities.getCheckedCollection(rawNavSet, String.class);
        assertTrue("Should be a NavigableSet", checkedNav instanceof NavigableSet);
        checkedNav.add("nav");
        assertTrue(checkedNav.contains("nav"));
        try {
            ((Collection) checkedNav).add(123); // wrong type
            fail("Expected ClassCastException for NavigableSet");
        } catch (ClassCastException ignored) {
        }

        // ---------- SortedSet (non‑Navigable) branch ----------
        SortedSet<Integer> rawSortedSet = Collections.unmodifiableSortedSet(new TreeSet<>());
        Collection<Integer> checkedSorted = CollectionUtilities.getCheckedCollection(rawSortedSet, Integer.class);
        assertTrue("Should be a SortedSet", checkedSorted instanceof SortedSet);
        // The unmodifiable wrapper prevents modification, so we test type‑checking via a mutable SortedSet
        SortedSet<Integer> mutableSorted = new TreeSet<>();
        Collection<Integer> checkedMutableSorted = CollectionUtilities.getCheckedCollection(mutableSorted, Integer.class);
        checkedMutableSorted.add(42);
        assertTrue(checkedMutableSorted.contains(42));
        try {
            ((Collection) checkedMutableSorted).add("bad"); // wrong type
            fail("Expected ClassCastException for SortedSet");
        } catch (ClassCastException ignored) {
        }

        // ---------- Set branch ----------
        Set<Long> rawSet = new HashSet<>();
        Collection<Long> checkedSet = CollectionUtilities.getCheckedCollection(rawSet, Long.class);
        assertTrue("Should be a Set", checkedSet instanceof Set);
        checkedSet.add(100L);
        assertTrue(checkedSet.contains(100L));
        try {
            ((Collection) checkedSet).add("oops");
            fail("Expected ClassCastException for Set");
        } catch (ClassCastException ignored) {
        }

        // ---------- List branch ----------
        List<Double> rawList = new ArrayList<>();
        Collection<Double> checkedList = CollectionUtilities.getCheckedCollection(rawList, Double.class);
        assertTrue("Should be a List", checkedList instanceof List);
        checkedList.add(3.14);
        assertTrue(checkedList.contains(3.14));
        try {
            ((Collection) checkedList).add(1); // wrong type
            fail("Expected ClassCastException for List");
        } catch (ClassCastException ignored) {
        }

        // ---------- Generic Collection branch ----------
        Collection<Character> rawColl = new ArrayDeque<>();
        Collection<Character> checkedColl = CollectionUtilities.getCheckedCollection(rawColl, Character.class);
        assertTrue("Should be a Collection", !(checkedColl instanceof List) && !(checkedColl instanceof Set));
        checkedColl.add('c');
        assertTrue(checkedColl.contains('c'));
        try {
            ((Collection) checkedColl).add(true); // wrong type
            fail("Expected ClassCastException for generic Collection");
        } catch (ClassCastException ignored) {
        }

        // ---------- Null arguments ----------
        try {
            CollectionUtilities.getCheckedCollection(null, String.class);
            fail("Expected NullPointerException for null collection");
        } catch (NullPointerException e) {
            assertEquals("Collection must not be null", e.getMessage());
        }

        try {
            CollectionUtilities.getCheckedCollection(new ArrayList<>(), null);
            fail("Expected NullPointerException for null type");
        } catch (NullPointerException e) {
            assertEquals("Type (Class) must not be null", e.getMessage());
        }
    }
}
