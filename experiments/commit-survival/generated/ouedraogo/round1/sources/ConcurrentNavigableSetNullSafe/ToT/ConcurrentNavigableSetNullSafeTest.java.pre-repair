package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.NavigableSet;
import java.util.NoSuchElementException;
import java.util.SortedSet;

import static org.junit.Assert.*;

public class ConcurrentNavigableSetNullSafeTest {

    /* ----------------------------------------------------------------------
     * Helper comparators used in several tests
     * ---------------------------------------------------------------------- */
    private static final Comparator<Integer> REVERSE_ORDER = (a, b) -> {
        if (a == null && b == null) return 0;
        if (a == null) return -1;   // null is considered *smaller* in this comparator
        if (b == null) return 1;
        return b.compareTo(a);
    };

    private static final Comparator<Integer> NULL_FIRST = (a, b) -> {
        if (a == null && b == null) return 0;
        if (a == null) return -1;   // null comes *before* any non‑null value
        if (b == null) return 1;
        return a.compareTo(b);
    };

    /* ----------------------------------------------------------------------
     * Constructor tests
     * ---------------------------------------------------------------------- */
    @Test
    public void testDefaultConstructorNaturalOrdering() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        assertTrue(set.isEmpty());
        assertNull(set.comparator());

        // add a mix of values and a null
        set.add(3);
        set.add(null);
        set.add(1);
        set.add(2);

        // natural ordering: null is considered *greater* (see wrapComparator)
        Iterator<Integer> it = set.iterator();
        assertEquals(Integer.valueOf(1), it.next());
        assertEquals(Integer.valueOf(2), it.next());
        assertEquals(Integer.valueOf(3), it.next());
        assertNull(it.next());
        assertFalse(it.hasNext());
    }

    @Test
    public void testConstructorWithComparator() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>(NULL_FIRST);
        assertEquals(NULL_FIRST, set.comparator());

        set.add(5);
        set.add(2);
        set.add(null);
        set.add(4);

        // null should be the first element according to NULL_FIRST comparator
        Iterator<Integer> it = set.iterator();
        assertNull(it.next());
        assertEquals(Integer.valueOf(2), it.next());
        assertEquals(Integer.valueOf(4), it.next());
        assertEquals(Integer.valueOf(5), it.next());
        assertFalse(it.hasNext());
    }

    @Test(expected = NullPointerException.class)
    public void testCollectionConstructorNullPointer() {
        new ConcurrentNavigableSetNullSafe<Integer>((Collection<Integer>) null);
    }

    @Test
    public void testCollectionConstructorMasksNull() {
        Collection<Integer> src = Arrays.asList(10, null, 20);
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>(src);

        assertEquals(3, set.size());
        assertTrue(set.contains(null));
        assertTrue(set.contains(10));
        assertTrue(set.contains(20));

        // natural ordering: 10,20,null
        Iterator<Integer> it = set.iterator();
        assertEquals(Integer.valueOf(10), it.next());
        assertEquals(Integer.valueOf(20), it.next());
        assertNull(it.next());
    }

    @Test
    public void testCollectionConstructorWithComparator() {
        Collection<Integer> src = Arrays.asList(30, null, 15);
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>(src, NULL_FIRST);

        assertEquals(3, set.size());
        assertTrue(set.contains(null));
        assertTrue(set.contains(15));
        assertTrue(set.contains(30));

        // NULL_FIRST makes null the first element
        Iterator<Integer> it = set.iterator();
        assertNull(it.next());
        assertEquals(Integer.valueOf(15), it.next());
        assertEquals(Integer.valueOf(30), it.next());
    }

    /* ----------------------------------------------------------------------
     * Basic Set operations
     * ---------------------------------------------------------------------- */
    @Test
    public void testAddContainsRemoveAndClear() {
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        assertTrue(set.add("apple"));
        assertTrue(set.add("banana"));
        assertTrue(set.add(null));

        assertTrue(set.contains("apple"));
        assertTrue(set.contains(null));
        assertFalse(set.contains("cherry"));

        assertTrue(set.remove("banana"));
        assertFalse(set.contains("banana"));
        assertEquals(2, set.size());

        set.clear();
        assertTrue(set.isEmpty());
    }

    @Test
    public void testSizeAndIsEmpty() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());

        set.add(1);
        assertFalse(set.isEmpty());
        assertEquals(1, set.size());
    }

    /* ----------------------------------------------------------------------
     * NavigableSet specific methods
     * ---------------------------------------------------------------------- */
    @Test
    public void testFirstAndLast() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.add(7);
        set.add(3);
        set.add(null);
        set.add(5);

        // natural ordering (null is greatest)
        assertEquals(Integer.valueOf(3), set.first());
        assertNull(set.last());
    }

    @Test
    public void testPollFirstAndPollLast() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.add(8);
        set.add(2);
        set.add(null);
        set.add(5);

        assertEquals(Integer.valueOf(2), set.pollFirst()); // smallest non‑null
        assertEquals(Integer.valueOf(8), set.pollLast()); // greatest non‑null (null is greater, but pollLast returns null)
        assertNull(set.pollLast()); // now the null element is the greatest
        assertEquals(1, set.size());
        assertEquals(Integer.valueOf(5), set.first());
        assertEquals(Integer.valueOf(5), set.last());
    }

    @Test
    public void testLowerFloorCeilingHigher() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.add(1);
        set.add(3);
        set.add(5);
        set.add(null); // null is greatest

        assertEquals(Integer.valueOf(3), set.lower(5));   // element just below 5
        assertEquals(Integer.valueOf(5), set.floor(5));  // element <= 5
        assertEquals(Integer.valueOf(5), set.ceiling(5)); // element >= 5
        assertNull(set.higher(null)); // nothing higher than null

        // null handling: null is considered greater than any non‑null
        assertEquals(Integer.valueOf(5), set.lower(null));
        assertEquals(Integer.valueOf(5), set.floor(null));
        assertNull(set.ceiling(null));
        assertNull(set.higher(null));
    }

    @Test
    public void testDescendingSetAndIterator() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.add(1);
        set.add(2);
        set.add(3);
        set.add(null);

        NavigableSet<Integer> descending = set.descendingSet();
        Iterator<Integer> it = descending.iterator();

        // Expected order: null,3,2,1
        assertNull(it.next());
        assertEquals(Integer.valueOf(3), it.next());
        assertEquals(Integer.valueOf(2), it.next());
        assertEquals(Integer.valueOf(1), it.next());
        assertFalse(it.hasNext());
    }

    @Test
    public void testSubSetInclusiveExclusive() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(Arrays.asList(1, 2, 3, 4, null));

        // Subset from 2 (inclusive) to null (exclusive) -> should contain 2,3,4
        NavigableSet<Integer> sub = set.subSet(2, true, null, false);
        assertEquals(3, sub.size());
        assertTrue(sub.contains(2));
        assertTrue(sub.contains(3));
        assertTrue(sub.contains(4));
        assertFalse(sub.contains(null));
    }

    @Test
    public void testHeadSetInclusive() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(Arrays.asList(10, 20, 30, null));

        // headSet up to 20 inclusive -> 10,20
        SortedSet<Integer> head = set.headSet(20, true);
        assertEquals(2, head.size());
        assertTrue(head.contains(10));
        assertTrue(head.contains(20));
    }

    @Test
    public void testTailSetExclusive() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(Arrays.asList(5, 15, 25, null));

        // tailSet from 15 exclusive -> 25,null
        SortedSet<Integer> tail = set.tailSet(15, false);
        assertEquals(2, tail.size());
        assertTrue(tail.contains(25));
        assertTrue(tail.contains(null));
        assertFalse(tail.contains(15));
    }

    @Test
    public void testSubSetWithCustomComparator() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>(NULL_FIRST);
        set.addAll(Arrays.asList(null, 2, 4, 6));

        // Using NULL_FIRST, null is first. Subset from null (inclusive) to 4 (exclusive)
        NavigableSet<Integer> sub = set.subSet(null, true, 4, false);
        assertEquals(2, sub.size());
        assertTrue(sub.contains(null));
        assertTrue(sub.contains(2));
        assertFalse(sub.contains(4));
    }

    @Test
    public void testIteratorRemove() {
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        set.add("x");
        set.add("y");
        set.add(null);

        Iterator<String> it = set.iterator();
        while (it.hasNext()) {
            String v = it.next();
            if ("y".equals(v)) {
                it.remove(); // remove element during iteration
            }
        }
        assertFalse(set.contains("y"));
        assertEquals(2, set.size());
    }

    @Test(expected = NoSuchElementException.class)
    public void testIteratorNextBeyondEndThrows() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.add(1);
        Iterator<Integer> it = set.iterator();
        assertTrue(it.hasNext());
        assertEquals(Integer.valueOf(1), it.next());
        assertFalse(it.hasNext());
        // This call must throw NoSuchElementException
        it.next();
    }

    /* ----------------------------------------------------------------------
     * Custom comparator behavior (null handling)
     * ---------------------------------------------------------------------- */
    @Test
    public void testCustomComparatorNullFirst() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>(NULL_FIRST);
        set.addAll(Arrays.asList(5, null, 1, 3));

        // Expected order: null,1,3,5
        Iterator<Integer> it = set.iterator();
        assertNull(it.next());
        assertEquals(Integer.valueOf(1), it.next());
        assertEquals(Integer.valueOf(3), it.next());
        assertEquals(Integer.valueOf(5), it.next());
    }

    @Test
    public void testCustomComparatorReverseOrder() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>(REVERSE_ORDER);
        set.addAll(Arrays.asList(10, 30, 20, null));

        // REVERSE_ORDER puts null *smallest*: null,30,20,10
        Iterator<Integer> it = set.iterator();
        assertNull(it.next());
        assertEquals(Integer.valueOf(30), it.next());
        assertEquals(Integer.valueOf(20), it.next());
        assertEquals(Integer.valueOf(10), it.next());
    }
}
