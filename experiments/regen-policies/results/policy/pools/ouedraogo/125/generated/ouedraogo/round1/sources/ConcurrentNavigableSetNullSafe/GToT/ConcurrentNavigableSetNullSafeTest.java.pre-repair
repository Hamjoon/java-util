package com.cedarsoftware.util;

import org.junit.Test;
import java.util.*;
import static org.junit.Assert.*;

public class ConcurrentNavigableSetNullSafeTest {

    /* ----------------------------------------------------------------------
     * Helper comparators
     * ---------------------------------------------------------------------- */

    /** Natural order comparator that treats null as greater (same as default behavior). */
    private static final Comparator<Integer> NATURAL_WITH_NULLS = (a, b) -> {
        if (a == null && b == null) return 0;
        if (a == null) return 1;   // null greater
        if (b == null) return -1;
        return a.compareTo(b);
    };

    /** Reverse order comparator that treats null as lesser. */
    private static final Comparator<Integer> REVERSE_WITH_NULLS = (a, b) -> {
        if (a == null && b == null) return 0;
        if (a == null) return -1;   // null smaller
        if (b == null) return 1;
        return b.compareTo(a);
    };

    /* ----------------------------------------------------------------------
     * Constructor tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testEmptyConstructorNaturalOrdering() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
        assertNull(set.comparator());
    }

    @Test
    public void testConstructorWithComparator() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>(REVERSE_WITH_NULLS);
        assertEquals(REVERSE_WITH_NULLS, set.comparator());

        set.add(1);
        set.add(2);
        set.add(3);
        set.add(null); // null should be treated as smallest in this comparator

        List<Integer> expected = Arrays.asList(null, 3, 2, 1);
        List<Integer> actual = new ArrayList<>();
        for (Integer i : set) {
            actual.add(i);
        }
        assertEquals(expected, actual);
    }

    @Test
    public void testConstructorWithCollectionNaturalOrdering() {
        List<Integer> source = Arrays.asList(3, 1, null, 2, 2);
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>(source);
        assertEquals(4, set.size()); // duplicates removed, null kept once
        assertTrue(set.contains(null));
        assertTrue(set.contains(1));
        assertTrue(set.contains(2));
        assertTrue(set.contains(3));

        // Natural ordering: null should appear last
        Iterator<Integer> it = set.iterator();
        assertEquals(Integer.valueOf(1), it.next());
        assertEquals(Integer.valueOf(2), it.next());
        assertEquals(Integer.valueOf(3), it.next());
        assertNull(it.next());
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullCollectionThrows() {
        new ConcurrentNavigableSetNullSafe<Integer>((Collection<Integer>) null);
    }

    @Test
    public void testConstructorWithCollectionAndComparator() {
        List<Integer> source = Arrays.asList(5, null, 1, 3);
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>(source, REVERSE_WITH_NULLS);
        assertEquals(4, set.size());
        // Reverse order with null smallest
        List<Integer> expected = Arrays.asList(null, 5, 3, 1);
        List<Integer> actual = new ArrayList<>();
        for (Integer i : set) {
            actual.add(i);
        }
        assertEquals(expected, actual);
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullCollectionAndComparatorThrows() {
        new ConcurrentNavigableSetNullSafe<Integer>(null, REVERSE_WITH_NULLS);
    }

    /* ----------------------------------------------------------------------
     * Basic Set operations
     * ---------------------------------------------------------------------- */

    @Test
    public void testAddContainsRemoveAndClear() {
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        assertTrue(set.add("alpha"));
        assertTrue(set.add(null));
        assertTrue(set.add("beta"));
        assertFalse(set.add("alpha")); // duplicate

        assertEquals(3, set.size());
        assertTrue(set.contains("alpha"));
        assertTrue(set.contains(null));
        assertTrue(set.contains("beta"));
        assertFalse(set.contains("gamma"));

        assertTrue(set.remove(null));
        assertFalse(set.contains(null));
        assertEquals(2, set.size());

        set.clear();
        assertTrue(set.isEmpty());
    }

    @Test(expected = ClassCastException.class)
    public void testAddNonComparableThrows() {
        // Natural ordering, adding an Object that does not implement Comparable
        ConcurrentNavigableSetNullSafe<Object> set = new ConcurrentNavigableSetNullSafe<>();
        set.add(new Object()); // should throw ClassCastException inside the internal comparator
    }

    /* ----------------------------------------------------------------------
     * Navigation methods (lower, floor, ceiling, higher)
     * ---------------------------------------------------------------------- */

    @Test
    public void testNavigationMethodsWithNulls() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.add(10);
        set.add(20);
        set.add(null);
        set.add(30);

        // Natural ordering treats null as greatest
        assertEquals(Integer.valueOf(20), set.lower(30));
        assertEquals(Integer.valueOf(30), set.higher(20));
        assertEquals(Integer.valueOf(20), set.floor(20));
        assertEquals(Integer.valueOf(20), set.ceiling(20));

        // For null argument, lower should be the greatest non‑null element
        assertEquals(Integer.valueOf(30), set.lower(null));
        // floor(null) returns null itself (since null is present)
        assertNull(set.floor(null));
        // ceiling(null) returns null itself
        assertNull(set.ceiling(null));
        // higher(null) returns null because null is greatest
        assertNull(set.higher(null));
    }

    @Test
    public void testPollFirstAndLast() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.add(2);
        set.add(1);
        set.add(null);
        set.add(3);

        // Natural order: first = 1, last = null
        assertEquals(Integer.valueOf(1), set.pollFirst());
        assertEquals(Integer.valueOf(3), set.pollLast()); // null is considered greatest, but pollLast removes the greatest -> null
        assertNull(set.pollLast()); // now null is the last element
        assertEquals(Integer.valueOf(2), set.pollFirst());
        assertTrue(set.isEmpty());
    }

    /* ----------------------------------------------------------------------
     * Iterator order and descending iterator
     * ---------------------------------------------------------------------- */

    @Test
    public void testIteratorOrder() {
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        set.add("b");
        set.add("a");
        set.add(null);
        set.add("c");

        List<String> expected = Arrays.asList("a", "b", "c", null);
        List<String> actual = new ArrayList<>();
        for (String s : set) {
            actual.add(s);
        }
        assertEquals(expected, actual);
    }

    @Test
    public void testDescendingIteratorOrder() {
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        set.add("x");
        set.add("y");
        set.add(null);
        set.add("z");

        // Natural order: x, y, z, null ; descending should be null, z, y, x
        List<String> expected = Arrays.asList(null, "z", "y", "x");
        List<String> actual = new ArrayList<>();
        Iterator<String> it = set.descendingIterator();
        while (it.hasNext()) {
            actual.add(it.next());
        }
        assertEquals(expected, actual);
    }

    /* ----------------------------------------------------------------------
     * SubSet, headSet, tailSet (both Navigable and Sorted variants)
     * ---------------------------------------------------------------------- */

    @Test
    public void testSubSetInclusiveExclusive() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(Arrays.asList(1, 2, 3, 4, 5, null));

        // Subset from 2 (inclusive) to 4 (exclusive) => 2,3
        NavigableSet<Integer> sub = set.subSet(2, true, 4, false);
        assertEquals(2, sub.size());
        assertTrue(sub.contains(2));
        assertTrue(sub.contains(3));
        assertFalse(sub.contains(4));

        // Verify that modifications affect the original set
        sub.add(2); // already present, no change
        assertTrue(set.contains(2));
    }

    @Test
    public void testHeadSetAndTailSet() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(Arrays.asList(10, 20, 30, null));

        // headSet(toElement=20, inclusive=false) => 10
        SortedSet<Integer> head = set.headSet(20);
        assertEquals(1, head.size());
        assertTrue(head.contains(10));
        assertFalse(head.contains(20));

        // tailSet(fromElement=20, inclusive=true) => 20,30,null
        SortedSet<Integer> tail = set.tailSet(20);
        assertEquals(3, tail.size());
        assertTrue(tail.contains(20));
        assertTrue(tail.contains(30));
        assertTrue(tail.contains(null));
    }

    @Test
    public void testDescendingSet() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(Arrays.asList(5, 1, 3, null));

        NavigableSet<Integer> descending = set.descendingSet();
        List<Integer> expected = Arrays.asList(null, 5, 3, 1);
        List<Integer> actual = new ArrayList<>(descending);
        assertEquals(expected, actual);
    }

    /* ----------------------------------------------------------------------
     * First and Last element access
     * ---------------------------------------------------------------------- */

    @Test
    public void testFirstAndLast() {
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        set.add("apple");
        set.add("banana");
        set.add(null);
        set.add("cherry");

        assertEquals("apple", set.first());
        // Natural ordering puts null as greatest
        assertNull(set.last());
    }

    /* ----------------------------------------------------------------------
     * Comparator accessor
     * ---------------------------------------------------------------------- */

    @Test
    public void testComparatorAccessor() {
        ConcurrentNavigableSetNullSafe<Integer> setWithComp = new ConcurrentNavigableSetNullSafe<>(REVERSE_WITH_NULLS);
        assertEquals(REVERSE_WITH_NULLS, setWithComp.comparator());

        ConcurrentNavigableSetNullSafe<Integer> setNatural = new ConcurrentNavigableSetNullSafe<>();
        assertNull(setNatural.comparator());
    }
}
