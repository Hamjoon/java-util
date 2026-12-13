package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import java.util.*;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class CollectionUtilities_getCheckedCollection_10_SBDTest {

    @Test
    public void testGetCheckedCollection() {
        // ---------- List ----------
        List<String> arrayList = new ArrayList<>(List.of("one", "two"));
        Collection<String> checkedList = CollectionUtilities.getCheckedCollection(arrayList, String.class);
        // The wrapper class name may be CheckedList or CheckedRandomAccessList (both are acceptable)
        assertThat(checkedList.getClass().getSimpleName(),
                anyOf(containsString("CheckedList"), containsString("CheckedRandomAccessList")));
        // Adding a correct type works
        checkedList.add("three");
        // Adding a wrong type throws ClassCastException
        try {
            // force a raw add to bypass compile‑time check
            @SuppressWarnings("unchecked")
            Collection raw = checkedList;
            raw.add(42);
            fail("Expected ClassCastException when adding Integer to a String‑checked List");
        } catch (ClassCastException expected) {
            // expected
        }

        // ---------- Set ----------
        Set<Integer> hashSet = new HashSet<>(Set.of(1, 2, 3));
        Collection<Integer> checkedSet = CollectionUtilities.getCheckedCollection(hashSet, Integer.class);
        assertThat(checkedSet.getClass().getSimpleName(), containsString("CheckedSet"));
        checkedSet.add(4);
        try {
            @SuppressWarnings("unchecked")
            Collection raw = checkedSet;
            raw.add("not an integer");
            fail("Expected ClassCastException when adding String to an Integer‑checked Set");
        } catch (ClassCastException expected) {
            // expected
        }

        // ---------- SortedSet ----------
        SortedSet<String> treeSorted = new TreeSet<>(List.of("a", "b"));
        Collection<String> checkedSorted = CollectionUtilities.getCheckedCollection(treeSorted, String.class);
        assertThat(checkedSorted.getClass().getSimpleName(), containsString("CheckedSortedSet"));
        checkedSorted.add("c");
        try {
            @SuppressWarnings("unchecked")
            Collection raw = checkedSorted;
            raw.add(100);
            fail("Expected ClassCastException when adding Integer to a String‑checked SortedSet");
        } catch (ClassCastException expected) {
            // expected
        }

        // ---------- NavigableSet ----------
        NavigableSet<Integer> navSet = new TreeSet<>(List.of(10, 20));
        Collection<Integer> checkedNav = CollectionUtilities.getCheckedCollection(navSet, Integer.class);
        assertThat(checkedNav.getClass().getSimpleName(), containsString("CheckedNavigableSet"));
        checkedNav.add(30);
        try {
            @SuppressWarnings("unchecked")
            Collection raw = checkedNav;
            raw.add("bad");
            fail("Expected ClassCastException when adding String to an Integer‑checked NavigableSet");
        } catch (ClassCastException expected) {
            // expected
        }

        // ---------- Generic Collection (neither List nor Set) ----------
        Deque<String> deque = new ArrayDeque<>(List.of("x", "y"));
        Collection<String> checkedDeque = CollectionUtilities.getCheckedCollection(deque, String.class);
        assertThat(checkedDeque.getClass().getSimpleName(), containsString("CheckedCollection"));
        checkedDeque.add("z");
        try {
            @SuppressWarnings("unchecked")
            Collection raw = checkedDeque;
            raw.add(999);
            fail("Expected ClassCastException when adding Integer to a String‑checked Collection");
        } catch (ClassCastException expected) {
            // expected
        }

        // ---------- Null handling ----------
        try {
            CollectionUtilities.getCheckedCollection(null, String.class);
            fail("Expected NullPointerException for null collection");
        } catch (NullPointerException e) {
            assertThat(e.getMessage(), containsString("Collection must not be null"));
        }

        try {
            CollectionUtilities.getCheckedCollection(arrayList, null);
            fail("Expected NullPointerException for null type");
        } catch (NullPointerException e) {
            assertThat(e.getMessage(), containsString("Type (Class) must not be null"));
        }
    }
}
