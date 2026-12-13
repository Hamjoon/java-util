package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class ConcurrentNavigableSetNullSafeTest {

    /** Helper to create a set with natural ordering */
    private ConcurrentNavigableSetNullSafe<Integer> createNaturalSet(Integer... values) {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        for (Integer v : values) {
            set.add(v);
        }
        return set;
    }

    /** Helper to create a set with a custom comparator */
    private ConcurrentNavigableSetNullSafe<Integer> createCustomSet(Comparator<? super Integer> comp, Integer... values) {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>(comp);
        for (Integer v : values) {
            set.add(v);
        }
        return set;
    }

    @Test
    public void testAddContainsAndSize_WithNullElements() {
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());

        assertTrue(set.add("alpha"));
        assertTrue(set.add(null));
        assertTrue(set.add("beta"));

        assertEquals(3, set.size());
        assertTrue(set.contains("alpha"));
        assertTrue(set.contains("beta"));
        assertTrue(set.contains(null));
        assertFalse(set.contains("gamma"));
    }

    @Test
    public void testNaturalOrderingAndNavigationMethods() {
        // null is considered greater than any non‑null element in natural ordering
        ConcurrentNavigableSetNullSafe<Integer> set = createNaturalSet(5, 1, 3, null, 2, 4);

        // first/last
        assertEquals(Integer.valueOf(1), set.first());
        assertNull(set.last()); // null should be the greatest element

        // iterator order (ascending, null last)
        List<Integer> iterated = new ArrayList<>();
        for (Integer i : set) {
            iterated.add(i);
        }
        assertThat(iterated, contains(1, 2, 3, 4, 5, null));

        // lower / floor / ceiling / higher
        assertEquals(Integer.valueOf(3), set.lower(4));
        assertEquals(Integer.valueOf(4), set.higher(3));
        assertEquals(Integer.valueOf(3), set.floor(3));
        assertEquals(Integer.valueOf(3), set.ceiling(3));

        // null navigation
        assertEquals(Integer.valueOf(5), set.lower(null));
        assertEquals(null, set.higher(null)); // nothing greater than null
        assertEquals(null, set.ceiling(null));
        assertEquals(Integer.valueOf(5), set.floor(null));
    }

    @Test
    public void testPollFirstAndPollLast_WithNull() {
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        set.add("a");
        set.add("c");
        set.add(null);
        set.add("b");

        // pollFirst should return the smallest (natural) element "a"
        assertEquals("a", set.pollFirst());
        // pollLast should return null (the sentinel is the greatest)
        assertNull(set.pollLast());

        // Remaining elements should be "b" and "c"
        assertThat(set, containsInAnyOrder("b", "c"));
        assertEquals(2, set.size());
    }

    @Test
    public void testCustomComparator_WithNullsFirst() {
        // Comparator that puts null first, then natural order
        Comparator<Integer> comp = Comparator.nullsFirst(Integer::compareTo);
        ConcurrentNavigableSetNullSafe<Integer> set = createCustomSet(comp, 10, null, 5, 20);

        // order should be null,5,10,20
        List<Integer> iterated = new ArrayList<>();
        for (Integer i : set) {
            iterated.add(i);
        }
        assertThat(iterated, contains(null, 5, 10, 20));

        // navigation checks
        assertNull(set.lower(5));               // null is less than 5
        assertEquals(Integer.valueOf(5), set.higher(null));
        assertEquals(Integer.valueOf(5), set.ceiling(5));
        assertEquals(Integer.valueOf(10), set.higher(5));
    }

    @Test
    public void testDescendingSetAndIterator() {
        ConcurrentNavigableSetNullSafe<Integer> set = createNaturalSet(1, 2, 3, null);
        NavigableSet<Integer> descending = set.descendingSet();

        // descending iterator should give elements in reverse order, null first
        List<Integer> descIterated = new ArrayList<>();
        for (Integer i : descending) {
            descIterated.add(i);
        }
        assertThat(descIterated, contains(null, 3, 2, 1));

        // first/last of descending view swap
        assertNull(descending.first());
        assertEquals(Integer.valueOf(1), descending.last());
    }

    @Test
    public void testSubSet_InclusiveExclusive() {
        ConcurrentNavigableSetNullSafe<Integer> set = createNaturalSet(1, 2, 3, 4, 5, null);
        NavigableSet<Integer> sub = set.subSet(2, true, 4, false); // should contain 2 and 3

        assertEquals(2, sub.size());
        assertTrue(sub.contains(2));
        assertTrue(sub.contains(3));
        assertFalse(sub.contains(4));
        assertFalse(sub.contains(1));
        assertFalse(sub.contains(null));

        // verify ordering inside subset
        List<Integer> subIter = new ArrayList<>(sub);
        assertThat(subIter, contains(2, 3));
    }

    @Test
    public void testHeadSetAndTailSet() {
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        set.add("apple");
        set.add("banana");
        set.add("cherry");
        set.add(null);
        set.add("date");

        // headSet up to "cherry" exclusive -> "apple", "banana"
        SortedSet<String> head = set.headSet("cherry");
        assertThat(head, containsInAnyOrder("apple", "banana"));
        assertEquals(2, head.size());

        // tailSet from "banana" inclusive -> "banana", "cherry", "date", null
        SortedSet<String> tail = set.tailSet("banana");
        assertThat(tail, containsInAnyOrder("banana", "cherry", "date", null));
        assertEquals(4, tail.size());
    }

    @Test
    public void testIteratorRemove() {
        ConcurrentNavigableSetNullSafe<Integer> set = createNaturalSet(1, 2, 3, null);
        Iterator<Integer> it = set.iterator();
        while (it.hasNext()) {
            Integer val = it.next();
            if (val != null && val % 2 == 1) { // remove odd numbers
                it.remove();
            }
        }
        // after removal, set should contain 2 and null
        assertThat(set, containsInAnyOrder(2, null));
        assertEquals(2, set.size());
    }

    @Test
    public void testClearAndIsEmpty() {
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        set.add("x");
        set.add(null);
        assertFalse(set.isEmpty());
        assertEquals(2, set.size());

        set.clear();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
        assertFalse(set.contains("x"));
        assertFalse(set.contains(null));
    }

    @Test
    public void testConstructorFromCollection() {
        List<String> source = Arrays.asList("one", null, "two", "three", null);
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>(source);

        // Duplicates and nulls should be de‑duplicated
        assertEquals(4, set.size());
        assertTrue(set.contains("one"));
        assertTrue(set.contains("two"));
        assertTrue(set.contains("three"));
        assertTrue(set.contains(null));
    }

    @Test
    public void testComparatorMethodReturnsOriginal() {
        Comparator<String> comp = Comparator.nullsFirst(String::compareTo);
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>(comp);
        assertSame(comp, set.comparator());

        ConcurrentNavigableSetNullSafe<String> naturalSet = new ConcurrentNavigableSetNullSafe<>();
        assertNull(naturalSet.comparator());
    }

    @Test
    public void testContainsAndRemoveMaskingNull() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        assertTrue(set.add(null));
        assertTrue(set.contains(null));
        assertTrue(set.remove(null));
        assertFalse(set.contains(null));
        assertTrue(set.isEmpty());
    }

    @Test
    public void testAddDuplicateElements() {
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        assertTrue(set.add("dup"));
        assertFalse(set.add("dup")); // duplicate should not be added
        assertTrue(set.add(null));
        assertFalse(set.add(null)); // duplicate null

        assertEquals(2, set.size());
    }
}
