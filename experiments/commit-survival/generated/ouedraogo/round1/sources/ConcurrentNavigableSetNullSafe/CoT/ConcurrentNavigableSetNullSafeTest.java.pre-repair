package com.cedarsoftware.util;

import org.junit.Test;
import java.util.*;
import java.util.concurrent.ConcurrentSkipListSet;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ConcurrentNavigableSetNullSafeTest {

    /* ----------------------------------------------------------------------
     *  Public constructors
     * ---------------------------------------------------------------------- */
    @Test
    public void testDefaultConstructorCreatesEmptySet() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    @Test
    public void testConstructorWithComparatorCreatesEmptySet() {
        Comparator<Integer> reverse = Comparator.reverseOrder();
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>(reverse);
        assertTrue(set.isEmpty());
        assertEquals(reverse, set.comparator());
    }

    @Test
    public void testConstructorWithCollectionCopiesElementsIncludingNull() {
        List<Integer> src = Arrays.asList(1, 2, null, 3);
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>(src);
        assertEquals(4, set.size());
        assertTrue(set.contains(2));
        assertTrue(set.contains(null));
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullCollectionThrowsNPE() {
        new ConcurrentNavigableSetNullSafe<Integer>((Collection<Integer>) null);
    }

    @Test
    public void testConstructorWithCollectionAndComparatorCopiesElements() {
        Comparator<Integer> reverse = Comparator.reverseOrder();
        List<Integer> src = Arrays.asList(5, null, 1);
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>(src, reverse);
        assertEquals(3, set.size());
        assertTrue(set.contains(null));
        assertEquals(reverse, set.comparator());
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullCollectionAndComparatorThrowsNPE() {
        new ConcurrentNavigableSetNullSafe<Integer>((Collection<Integer>) null, Comparator.naturalOrder());
    }

    /* ----------------------------------------------------------------------
     *  Basic add/remove/contains/size/isEmpty
     * ---------------------------------------------------------------------- */
    @Test
    public void testAddContainsRemoveAndSize() {
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        assertTrue(set.add("a"));
        assertTrue(set.add("b"));
        assertTrue(set.add(null));
        assertEquals(3, set.size());
        assertTrue(set.contains("a"));
        assertTrue(set.contains(null));
        assertTrue(set.remove("a"));
        assertFalse(set.contains("a"));
        assertEquals(2, set.size());
        assertTrue(set.remove(null));
        assertFalse(set.contains(null));
        assertEquals(1, set.size());
    }

    @Test
    public void testAddDuplicateReturnsFalse() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        assertTrue(set.add(10));
        assertFalse(set.add(10)); // duplicate
        assertEquals(1, set.size());
    }

    @Test
    public void testClearEmptiesSet() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.add(1);
        set.add(2);
        set.clear();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    /* ----------------------------------------------------------------------
     *  Null‑handling in navigation methods (natural ordering)
     * ---------------------------------------------------------------------- */
    @Test
    public void testNavigationMethodsWithNullNaturalOrdering() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.add(1);
        set.add(3);
        set.add(null); // null is considered greater than any non‑null

        // lower(null) should be the greatest non‑null element (3)
        assertEquals(Integer.valueOf(3), set.lower(null));

        // floor(null) should be null itself
        assertNull(set.floor(null));

        // ceiling(2) should be 3
        assertEquals(Integer.valueOf(3), set.ceiling(2));

        // higher(3) should be null
        assertNull(set.higher(3));

        // first() should be the smallest element (1)
        assertEquals(Integer.valueOf(1), set.first());

        // last() should be null (greatest)
        assertNull(set.last());
    }

    @Test
    public void testPollFirstAndPollLastWithNull() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.add(10);
        set.add(null);
        set.add(5);

        // Natural ordering: 5,10,null
        assertEquals(Integer.valueOf(5), set.pollFirst()); // removes 5
        assertEquals(Integer.valueOf(10), set.pollFirst()); // removes 10
        assertNull(set.pollFirst()); // removes null
        assertTrue(set.isEmpty());
    }

    /* ----------------------------------------------------------------------
     *  Custom comparator that treats null as less than any value
     * ---------------------------------------------------------------------- */
    private static class NullLowComparator implements Comparator<Integer> {
        @Override
        public int compare(Integer o1, Integer o2) {
            if (o1 == null && o2 == null) return 0;
            if (o1 == null) return -1; // null is lower
            if (o2 == null) return 1;
            return o1.compareTo(o2);
        }
    }

    @Test
    public void testNavigationWithCustomComparatorNullLow() {
        Comparator<Integer> cmp = new NullLowComparator();
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>(cmp);
        set.add(20);
        set.add(null);
        set.add(5);

        // Order: null,5,20
        assertNull(set.first());
        assertEquals(Integer.valueOf(20), set.last());

        // lower(5) should be null
        assertNull(set.lower(5));

        // higher(null) should be 5
        assertEquals(Integer.valueOf(5), set.higher(null));
    }

    /* ----------------------------------------------------------------------
     *  Iterator and descending iterator
     * ---------------------------------------------------------------------- */
    @Test
    public void testIteratorReturnsElementsInOrderIncludingNull() {
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        set.add("b");
        set.add(null);
        set.add("a");

        Iterator<String> it = set.iterator();
        List<String> result = new ArrayList<>();
        while (it.hasNext()) {
            result.add(it.next());
        }
        // Natural ordering: "a","b",null
        assertThat(result, contains("a", "b", null));
    }

    @Test
    public void testDescendingIteratorReversesOrder() {
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        set.add("x");
        set.add("y");
        set.add(null);

        Iterator<String> dit = set.descendingIterator();
        List<String> result = new ArrayList<>();
        while (dit.hasNext()) {
            result.add(dit.next());
        }
        // Descending order: null, "y", "x"
        assertThat(result, contains(null, "y", "x"));
    }

    @Test
    public void testDescendingSetIsConsistentWithDescendingIterator() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.add(1);
        set.add(2);
        set.add(null);

        NavigableSet<Integer> descending = set.descendingSet();
        Iterator<Integer> it = descending.iterator();
        List<Integer> result = new ArrayList<>();
        while (it.hasNext()) result.add(it.next());

        // Expected descending: null,2,1
        assertThat(result, contains(null, 2, 1));
    }

    /* ----------------------------------------------------------------------
     *  SubSet, headSet, tailSet with inclusive flags
     * ---------------------------------------------------------------------- */
    @Test
    public void testSubSetInclusiveFlags() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.add(1);
        set.add(2);
        set.add(3);
        set.add(4);
        set.add(null); // greatest element

        NavigableSet<Integer> sub = set.subSet(2, true, 4, false);
        // Should contain 2 and 3
        assertTrue(sub.contains(2));
        assertTrue(sub.contains(3));
        assertFalse(sub.contains(4));
        assertFalse(sub.contains(null));
        assertEquals(2, sub.size());
    }

    @Test
    public void testHeadSetInclusive() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(Arrays.asList(10, 20, 30, null));

        NavigableSet<Integer> head = set.headSet(20, true);
        // Should contain 10 and 20
        assertTrue(head.contains(10));
        assertTrue(head.contains(20));
        assertFalse(head.contains(30));
        assertEquals(2, head.size());
    }

    @Test
    public void testTailSetInclusive() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(Arrays.asList(5, 15, 25, null));

        NavigableSet<Integer> tail = set.tailSet(15, false);
        // Should contain 25 and null (but not 15)
        assertFalse(tail.contains(15));
        assertTrue(tail.contains(25));
        assertTrue(tail.contains(null));
        assertEquals(2, tail.size());
    }

    @Test
    public void testSortedSetViewsDelegateToNavigableSetMethods() {
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        set.add("a");
        set.add("b");
        set.add("c");

        SortedSet<String> head = set.headSet("b");
        assertTrue(head.contains("a"));
        assertFalse(head.contains("b"));
        assertEquals(1, head.size());

        SortedSet<String> tail = set.tailSet("b");
        assertTrue(tail.contains("b"));
        assertTrue(tail.contains("c"));
        assertEquals(2, tail.size());

        SortedSet<String> sub = set.subSet("a", "c");
        assertTrue(sub.contains("a"));
        assertTrue(sub.contains("b"));
        assertFalse(sub.contains("c"));
        assertEquals(2, sub.size());
    }

    /* ----------------------------------------------------------------------
     *  Edge cases for contains/remove with null and non‑existent elements
     * ---------------------------------------------------------------------- */
    @Test
    public void testContainsAndRemoveWithNonexistentElements() {
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        set.add("x");
        assertFalse(set.contains("y"));
        assertFalse(set.remove("y"));
    }

    @Test
    public void testContainsAndRemoveWithNullWhenNullNotPresent() {
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        set.add("alpha");
        assertFalse(set.contains(null));
        assertFalse(set.remove(null));
    }

    /* ----------------------------------------------------------------------
     *  Verify that comparator() returns the original comparator (or null)
     * ---------------------------------------------------------------------- */
    @Test
    public void testComparatorMethod() {
        ConcurrentNavigableSetNullSafe<Integer> natural = new ConcurrentNavigableSetNullSafe<>();
        assertNull(natural.comparator());

        Comparator<Integer> cmp = Comparator.reverseOrder();
        ConcurrentNavigableSetNullSafe<Integer> custom = new ConcurrentNavigableSetNullSafe<>(cmp);
        assertEquals(cmp, custom.comparator());
    }
}
