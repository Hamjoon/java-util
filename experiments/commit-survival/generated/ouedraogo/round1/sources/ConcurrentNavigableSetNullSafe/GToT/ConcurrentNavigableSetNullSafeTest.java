package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class ConcurrentNavigableSetNullSafeTest {

    /* ----------------------------------------------------------------------
     *  Helper methods to create sets with sample data
     * ---------------------------------------------------------------------- */
    private ConcurrentNavigableSetNullSafe<Integer> createSet(Integer... values) {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        for (Integer v : values) {
            set.add(v);
        }
        return set;
    }

    private ConcurrentNavigableSetNullSafe<Integer> createSetWithComparator(Comparator<? super Integer> comp, Integer... values) {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>(comp);
        for (Integer v : values) {
            set.add(v);
        }
        return set;
    }

    /* ----------------------------------------------------------------------
     *  Constructor tests
     * ---------------------------------------------------------------------- */
    @Test
    public void testDefaultConstructorCreatesEmptySet() {
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    @Test
    public void testComparatorConstructorUsesProvidedComparator() {
        Comparator<String> reverse = Collections.reverseOrder();
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>(reverse);
        set.add("a");
        set.add("b");
        assertEquals("b", set.first()); // reverse order, so "b" is first
    }

    @Test(expected = NullPointerException.class)
    public void testCollectionConstructorNullThrowsNPE() {
        new ConcurrentNavigableSetNullSafe<>(null);
    }

    @Test
    public void testCollectionConstructorCopiesElements() {
        List<Integer> list = Arrays.asList(3, 1, 2);
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>(list);
        assertEquals(3, set.size());
        assertEquals(Integer.valueOf(1), set.first());
        assertEquals(Integer.valueOf(3), set.last());
    }

    @Test
    public void testCollectionAndComparatorConstructor() {
        List<Integer> list = Arrays.asList(5, 2, 8);
        Comparator<Integer> comp = Integer::compareTo;
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>(list, comp);
        assertEquals(3, set.size());
        assertEquals(Integer.valueOf(2), set.first());
    }

    /* ----------------------------------------------------------------------
     *  Basic Set operations
     * ---------------------------------------------------------------------- */
    @Test
    public void testAddContainsAndSize() {
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        assertTrue(set.add("hello"));
        assertTrue(set.contains("hello"));
        assertEquals(1, set.size());
        // duplicate add returns false
        assertFalse(set.add("hello"));
        assertEquals(1, set.size());
    }

    @Test
    public void testAddNullAndContainsNull() {
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        assertTrue(set.add(null));
        assertTrue(set.contains(null));
        assertEquals(1, set.size());
        // duplicate null
        assertFalse(set.add(null));
        assertEquals(1, set.size());
    }

    @Test
    public void testRemoveElements() {
        ConcurrentNavigableSetNullSafe<Integer> set = createSet(1, 2, 3);
        assertTrue(set.remove(2));
        assertFalse(set.contains(2));
        assertEquals(2, set.size());

        // remove null
        set.add(null);
        assertTrue(set.remove(null));
        assertFalse(set.contains(null));
    }

    @Test
    public void testClearEmptiesSet() {
        ConcurrentNavigableSetNullSafe<Integer> set = createSet(10, 20, null);
        set.clear();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    /* ----------------------------------------------------------------------
     *  NavigableSet specific methods – natural ordering (null considered greatest)
     * ---------------------------------------------------------------------- */
    @Test
    public void testFirstAndLastWithNull() {
        ConcurrentNavigableSetNullSafe<Integer> set = createSet(5, 1, null);
        assertEquals(Integer.valueOf(1), set.first()); // smallest non‑null
        assertNull(set.last()); // null is treated as greatest
    }

    @Test
    public void testLowerFloorCeilingHigher() {
        ConcurrentNavigableSetNullSafe<Integer> set = createSet(10, 20, 30, null);
        // lower: greatest element < given
        assertEquals(Integer.valueOf(20), set.lower(30));
        assertEquals(Integer.valueOf(20), set.lower(25));

        // floor: greatest element ≤ given
        assertEquals(Integer.valueOf(30), set.floor(30));
        assertEquals(Integer.valueOf(10), set.floor(15));

        // ceiling: smallest element ≥ given
        assertEquals(Integer.valueOf(20), set.ceiling(15));
        assertEquals(Integer.valueOf(30), set.ceiling(30));
        // null is greatest, so ceiling(null) returns null
        assertNull(set.ceiling(null));

        // higher: smallest element > given
        assertEquals(Integer.valueOf(30), set.higher(20));
        assertNull(set.higher(30)); // null is considered greater, but higher returns null only when null is present
        assertNull(set.higher(null)); // nothing greater than null
    }

    @Test
    public void testPollFirstAndPollLast() {
        ConcurrentNavigableSetNullSafe<Integer> set = createSet(3, 1, 2, null);
        assertEquals(Integer.valueOf(1), set.pollFirst());
        assertEquals(Integer.valueOf(2), set.pollFirst());
        assertEquals(Integer.valueOf(3), set.pollFirst());
        assertNull(set.pollFirst()); // now only null remains, which is returned as null
        assertTrue(set.isEmpty());

        // repopulate
        set.add(5);
        set.add(null);
        assertNull(set.pollLast()); // null is last
        assertEquals(Integer.valueOf(5), set.pollLast());
        assertTrue(set.isEmpty());
    }

    @Test
    public void testIteratorOrderAndRemove() {
        ConcurrentNavigableSetNullSafe<Integer> set = createSet(2, 1, 3, null);
        Iterator<Integer> it = set.iterator();
        List<Integer> iterated = new ArrayList<>();
        while (it.hasNext()) {
            iterated.add(it.next());
        }
        // Expected order: 1,2,3,null
        assertThat(iterated, contains(1, 2, 3, null));

        // Remove via iterator
        it = set.iterator();
        while (it.hasNext()) {
            Integer val = it.next();
            if (val != null && val % 2 == 1) { // remove odd numbers
                it.remove();
            }
        }
        assertFalse(set.contains(1));
        assertFalse(set.contains(3));
        assertTrue(set.contains(2));
        assertTrue(set.contains(null));
    }

    @Test
    public void testDescendingSetAndIterator() {
        ConcurrentNavigableSetNullSafe<Integer> set = createSet(1, 2, 3, null);
        NavigableSet<Integer> desc = set.descendingSet();
        Iterator<Integer> it = desc.iterator();
        List<Integer> descending = new ArrayList<>();
        while (it.hasNext()) {
            descending.add(it.next());
        }
        // Expected descending order: null,3,2,1
        assertThat(descending, contains(null, 3, 2, 1));

        // Verify first/last on descending view
        assertNull(desc.first());
        assertEquals(Integer.valueOf(1), desc.last());
    }

    @Test
    public void testSubSetHeadSetTailSetInclusiveFlags() {
        ConcurrentNavigableSetNullSafe<Integer> set = createSet(1, 2, 3, 4, 5, null);

        NavigableSet<Integer> sub = set.subSet(2, true, 4, false); // [2,4)
        assertThat(sub, contains(2, 3));

        NavigableSet<Integer> head = set.headSet(3, true); // ≤3
        assertThat(head, contains(1, 2, 3));

        NavigableSet<Integer> tail = set.tailSet(4, false); // >4
        assertThat(tail, contains(5, null));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSubSetInvalidRangeThrowsException() {
        ConcurrentNavigableSetNullSafe<Integer> set = createSet(1, 2, 3);
        // from > to should throw IllegalArgumentException per ConcurrentSkipListSet contract
        set.subSet(5, true, 2, true);
    }

    /* ----------------------------------------------------------------------
     *  Comparator handling – custom comparator that places null first
     * ---------------------------------------------------------------------- */
    @Test
    public void testCustomComparatorWithNullFirst() {
        Comparator<Integer> nullFirst = (a, b) -> {
            if (a == null && b == null) return 0;
            if (a == null) return -1; // null is less
            if (b == null) return 1;
            return a.compareTo(b);
        };

        ConcurrentNavigableSetNullSafe<Integer> set = createSetWithComparator(nullFirst, 5, null, 3, 7);
        assertEquals(Integer.valueOf(null), set.first()); // null should be first
        assertEquals(Integer.valueOf(7), set.last());

        // lower, floor, ceiling, higher with respect to null
        assertNull(set.lower(null));
        assertNull(set.floor(null));
        assertEquals(Integer.valueOf(3), set.higher(null));
        assertEquals(Integer.valueOf(3), set.ceiling(3));
    }

    /* ----------------------------------------------------------------------
     *  SortedSet view methods (subSet, headSet, tailSet without inclusive flags)
     * ---------------------------------------------------------------------- */
    @Test
    public void testSortedSetViews() {
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(Arrays.asList("a", "b", "c", "d", "e"));

        SortedSet<String> sub = set.subSet("b", "d"); // b inclusive, d exclusive
        assertThat(sub, contains("b", "c"));

        SortedSet<String> head = set.headSet("c"); // up to c exclusive
        assertThat(head, contains("a", "b"));

        SortedSet<String> tail = set.tailSet("c"); // from c inclusive
        assertThat(tail, contains("c", "d", "e"));
    }

    /* ----------------------------------------------------------------------
     *  Edge case: operations on empty set
     * ---------------------------------------------------------------------- */
    @Test
    public void testOperationsOnEmptySetReturnNullOrFalse() {
        ConcurrentNavigableSetNullSafe<Integer> empty = new ConcurrentNavigableSetNullSafe<>();
        assertNull(empty.first());
        assertNull(empty.last());
        assertNull(empty.lower(10));
        assertNull(empty.floor(10));
        assertNull(empty.ceiling(10));
        assertNull(empty.higher(10));
        assertNull(empty.pollFirst());
        assertNull(empty.pollLast());
        assertFalse(empty.contains(1));
        assertFalse(empty.remove(1));
    }

    /* ----------------------------------------------------------------------
     *  Verify that comparator() returns the original comparator (or null for natural order)
     * ---------------------------------------------------------------------- */
    @Test
    public void testComparatorMethod() {
        Comparator<String> comp = String.CASE_INSENSITIVE_ORDER;
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>(comp);
        assertSame(comp, set.comparator());

        ConcurrentNavigableSetNullSafe<String> natural = new ConcurrentNavigableSetNullSafe<>();
        assertNull(natural.comparator());
    }
}
