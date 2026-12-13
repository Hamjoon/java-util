package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class ConcurrentNavigableSetNullSafeTest {

    // ----------- Helper comparator that treats null as the smallest element ------------
    private static class NullSmallestStringComparator implements Comparator<String> {
        @Override
        public int compare(String o1, String o2) {
            if (o1 == null && o2 == null) return 0;
            if (o1 == null) return -1;   // null is smaller
            if (o2 == null) return 1;
            return o1.compareToIgnoreCase(o2);
        }
    }

    // -------------------------- Constructor Tests -----------------------------------

    @Test
    public void testDefaultConstructor_NaturalOrdering() {
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());

        // add a mix of values including null
        assertTrue(set.add("beta"));
        assertTrue(set.add("alpha"));
        assertTrue(set.add(null));
        assertFalse(set.add(null)); // duplicate null should be ignored

        // size should be 3 (alpha, beta, null)
        assertEquals(3, set.size());
        assertTrue(set.contains("alpha"));
        assertTrue(set.contains("beta"));
        assertTrue(set.contains(null));

        // natural ordering: null is considered greater than any non‑null
        assertEquals("alpha", set.first());
        assertEquals(null, set.last());
    }

    @Test
    public void testConstructorWithComparator_NullHandledAsSmallest() {
        Comparator<String> comp = new NullSmallestStringComparator();
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>(comp);

        set.add("Charlie");
        set.add("Bravo");
        set.add("Alpha");
        set.add(null);

        // With the custom comparator null is the smallest element
        assertEquals(null, set.first());
        assertEquals("Charlie", set.last()); // highest (case‑insensitive)
    }

    @Test
    public void testCollectionConstructor_MasksNulls() {
        List<String> source = Arrays.asList("x", null, "y", null);
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>(source);

        // Duplicates (including duplicate null) are eliminated
        assertEquals(3, set.size());
        assertTrue(set.contains("x"));
        assertTrue(set.contains("y"));
        assertTrue(set.contains(null));
    }

    @Test
    public void testCollectionConstructorWithComparator() {
        List<String> source = Arrays.asList("b", "a", null);
        Comparator<String> comp = new NullSmallestStringComparator();
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>(source, comp);

        // Verify ordering according to comparator
        assertEquals(null, set.first());
        assertEquals("b", set.last());
    }

    // -------------------------- Basic Set Operations --------------------------------

    @Test
    public void testAddRemoveContainsClear() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();

        assertTrue(set.add(10));
        assertTrue(set.add(5));
        assertTrue(set.add(null));
        assertFalse(set.add(10)); // duplicate

        assertTrue(set.contains(10));
        assertTrue(set.contains(5));
        assertTrue(set.contains(null));
        assertFalse(set.contains(99));

        assertTrue(set.remove(5));
        assertFalse(set.contains(5));
        assertEquals(2, set.size());

        assertTrue(set.remove(null));
        assertFalse(set.contains(null));
        assertEquals(1, set.size());

        set.clear();
        assertTrue(set.isEmpty());
    }

    // -------------------------- NavigableSet Methods --------------------------------

    @Test
    public void testNavigationalMethods_NaturalOrdering() {
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        set.add("apple");
        set.add("banana");
        set.add("cherry");
        set.add(null); // null considered greatest

        // lower
        assertEquals("banana", set.lower("cherry"));
        assertNull(set.lower("apple")); // nothing lower than smallest non‑null
        assertEquals("cherry", set.lower(null)); // null is greatest

        // floor
        assertEquals("banana", set.floor("banana"));
        assertEquals("apple", set.floor("apricot"));
        assertEquals(null, set.floor(null));

        // ceiling
        assertEquals("banana", set.ceiling("banana"));
        assertEquals("cherry", set.ceiling("cabbage"));
        assertEquals(null, set.ceiling(null));

        // higher
        assertEquals("cherry", set.higher("banana"));
        assertNull(set.higher("cherry"));
        assertNull(set.higher(null)); // null is greatest
    }

    @Test
    public void testNavigationalMethods_WithCustomComparator() {
        Comparator<String> comp = new NullSmallestStringComparator();
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>(comp);
        set.add("delta");
        set.add("alpha");
        set.add(null);
        set.add("charlie");

        // With null smallest:
        assertNull(set.lower("alpha")); // null is lower than any non‑null
        assertEquals(null, set.floor(null));
        assertEquals("alpha", set.ceiling(null));
        assertEquals("alpha", set.higher(null));
    }

    @Test
    public void testPollFirstAndPollLast() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.add(3);
        set.add(1);
        set.add(2);
        set.add(null); // null greatest

        assertEquals(Integer.valueOf(1), set.pollFirst());
        assertEquals(Integer.valueOf(null), set.pollLast()); // last is null

        // remaining elements
        assertEquals(2, set.size());
        assertTrue(set.contains(2));
        assertTrue(set.contains(3));
    }

    // -------------------------- SubSet, HeadSet, TailSet ----------------------------

    @Test
    public void testSubSetInclusiveExclusive() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(Arrays.asList(1, 2, 3, 4, 5, null));

        // Subset from 2 (inclusive) to 4 (exclusive) => {2,3}
        NavigableSet<Integer> sub = set.subSet(2, true, 4, false);
        assertEquals(2, sub.size());
        assertTrue(sub.contains(2));
        assertTrue(sub.contains(3));
        assertFalse(sub.contains(4));

        // Subset with null bounds
        NavigableSet<Integer> subNull = set.subSet(null, true, null, true);
        assertEquals(1, subNull.size());
        assertTrue(subNull.contains(null));
    }

    @Test
    public void testHeadSetAndTailSet() {
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(Arrays.asList("a", "b", "c", "d", null));

        // headSet up to "c" exclusive => {a,b}
        SortedSet<String> head = set.headSet("c");
        assertEquals(2, head.size());
        assertTrue(head.contains("a"));
        assertTrue(head.contains("b"));
        assertFalse(head.contains("c"));

        // tailSet from "c" inclusive => {c,d,null}
        SortedSet<String> tail = set.tailSet("c");
        assertEquals(3, tail.size());
        assertTrue(tail.contains("c"));
        assertTrue(tail.contains("d"));
        assertTrue(tail.contains(null));
    }

    // -------------------------- Descending Views ------------------------------------

    @Test
    public void testDescendingSetOrder() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(Arrays.asList(1, 2, 3, null));

        NavigableSet<Integer> desc = set.descendingSet();
        Iterator<Integer> it = desc.iterator();

        // Expected order: null, 3, 2, 1 (null greatest)
        List<Integer> expected = Arrays.asList(null, 3, 2, 1);
        List<Integer> actual = new ArrayList<>();
        while (it.hasNext()) {
            actual.add(it.next());
        }
        assertEquals(expected, actual);
    }

    @Test
    public void testDescendingIteratorRemove() {
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(Arrays.asList("x", "y", "z"));
        Iterator<String> it = set.descendingIterator();

        // remove the first element returned by descending iterator ("z")
        assertTrue(it.hasNext());
        assertEquals("z", it.next());
        it.remove();

        assertFalse(set.contains("z"));
        assertEquals(2, set.size());
    }

    // -------------------------- Iterator Behavior -----------------------------------

    @Test
    public void testIteratorOrderAndRemove() {
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(Arrays.asList("first", null, "second"));

        Iterator<String> it = set.iterator();
        List<String> iterated = new ArrayList<>();
        while (it.hasNext()) {
            iterated.add(it.next());
        }
        // Natural ordering: "first", "second", null (null greatest)
        List<String> expected = Arrays.asList("first", "second", null);
        assertEquals(expected, iterated);

        // Remove "second" via iterator
        it = set.iterator();
        while (it.hasNext()) {
            String val = it.next();
            if ("second".equals(val)) {
                it.remove();
            }
        }
        assertFalse(set.contains("second"));
        assertEquals(2, set.size());
    }

    // -------------------------- Comparator Exposure --------------------------------

    @Test
    public void testComparatorMethodReturnsOriginal() {
        Comparator<String> comp = new NullSmallestStringComparator();
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>(comp);
        assertSame(comp, set.comparator());

        ConcurrentNavigableSetNullSafe<Integer> natural = new ConcurrentNavigableSetNullSafe<>();
        assertNull(natural.comparator());
    }

    // -------------------------- Edge Cases -----------------------------------------

    @Test
    public void testAddAllDuplicatesAndNulls() {
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        set.add("dup");
        set.add("dup"); // duplicate
        set.add(null);
        set.add(null); // duplicate null

        assertEquals(2, set.size());
        assertTrue(set.contains("dup"));
        assertTrue(set.contains(null));
    }

    @Test
    public void testRemoveNonExistingElements() {
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        set.add("present");
        assertFalse(set.remove("absent"));
        assertFalse(set.remove(null)); // null not present
    }
}
