package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class ConcurrentNavigableSetNullSafeTest {

    @Test
    public void testNaturalOrderingAndNullPlacement() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();

        assertTrue(set.add(2));
        assertTrue(set.add(null));
        assertTrue(set.add(1));
        assertTrue(set.add(3));

        assertEquals(4, set.size());

        // Expected order: 1, 2, 3, null (null is considered greatest)
        Iterator<Integer> it = set.iterator();
        assertEquals(Integer.valueOf(1), it.next());
        assertEquals(Integer.valueOf(2), it.next());
        assertEquals(Integer.valueOf(3), it.next());
        assertNull(it.next());

        assertEquals(Integer.valueOf(1), set.first());
        assertNull(set.last());

        // Navigational queries
        assertEquals(Integer.valueOf(3), set.lower(null));   // element just before null
        assertNull(set.floor(null));                         // null itself
        assertEquals(Integer.valueOf(2), set.higher(2));    // element after 2
        assertEquals(Integer.valueOf(1), set.lower(2));      // element before 2
        assertNull(set.lower(1));                           // nothing less than 1
        assertEquals(Integer.valueOf(2), set.ceiling(2));   // exact match
        assertEquals(Integer.valueOf(3), set.ceiling(2));    // also works for > element
    }

    @Test
    public void testCustomComparatorHandlesNulls() {
        Comparator<Integer> comp = (a, b) -> {
            if (a == null && b == null) return 0;
            if (a == null) return -1; // null is smallest in this comparator
            if (b == null) return 1;
            // descending order for non‑null values
            return b.compareTo(a);
        };

        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>(comp);
        assertTrue(set.add(1));
        assertTrue(set.add(2));
        assertTrue(set.add(null));

        // Expected order according to comparator: null, 2, 1
        List<Integer> expected = Arrays.asList(null, 2, 1);
        List<Integer> actual = new ArrayList<>();
        for (Integer i : set) {
            actual.add(i);
        }
        assertEquals(expected, actual);

        assertNull(set.first());   // null is first according to the custom comparator
        assertEquals(Integer.valueOf(1), set.last());

        // Comparator returned should be the same instance we supplied
        assertSame(comp, set.comparator());
    }

    @Test
    public void testContainsAndRemoveNull() {
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        assertTrue(set.add(null));
        assertTrue(set.add("foo"));
        assertTrue(set.contains(null));
        assertTrue(set.contains("foo"));

        // Removing null should succeed and size should decrease
        assertTrue(set.remove(null));
        assertFalse(set.contains(null));
        assertEquals(1, set.size());

        // Removing a non‑existing null again should return false
        assertFalse(set.remove(null));
    }

    @Test
    public void testPollFirstAndPollLast() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.add(10);
        set.add(5);
        set.add(null);
        set.add(7);

        // Natural ordering: 5,7,10,null
        assertEquals(Integer.valueOf(5), set.pollFirst());
        assertEquals(Integer.valueOf(null), set.pollLast());
        assertEquals(2, set.size());
        // Remaining elements should be 7 and 10
        List<Integer> remaining = new ArrayList<>();
        for (Integer i : set) {
            remaining.add(i);
        }
        assertEquals(Arrays.asList(7, 10), remaining);
    }

    @Test
    public void testDescendingSetAndIterator() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.add(1);
        set.add(2);
        set.add(3);
        set.add(null); // ordering: 1,2,3,null

        NavigableSet<Integer> descending = set.descendingSet();
        Iterator<Integer> it = descending.iterator();

        // Expected descending order: null,3,2,1
        assertNull(it.next());
        assertEquals(Integer.valueOf(3), it.next());
        assertEquals(Integer.valueOf(2), it.next());
        assertEquals(Integer.valueOf(1), it.next());
        assertFalse(it.hasNext());

        assertNull(descending.first());
        assertEquals(Integer.valueOf(1), descending.last());

        // descendingIterator on original set should give same sequence
        Iterator<Integer> dIt = set.descendingIterator();
        assertNull(dIt.next());
        assertEquals(Integer.valueOf(3), dIt.next());
        assertEquals(Integer.valueOf(2), dIt.next());
        assertEquals(Integer.valueOf(1), dIt.next());
    }

    @Test
    public void testSubSetInclusiveExclusive() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.add(1);
        set.add(2);
        set.add(3);
        set.add(null); // natural ordering: 1,2,3,null

        // Subset from 2 (inclusive) to null (exclusive) => [2,3]
        NavigableSet<Integer> sub1 = set.subSet(2, true, null, false);
        List<Integer> list1 = new ArrayList<>(sub1);
        assertEquals(Arrays.asList(2, 3), list1);

        // Subset from 2 (exclusive) to null (inclusive) => [3,null]
        NavigableSet<Integer> sub2 = set.subSet(2, false, null, true);
        List<Integer> list2 = new ArrayList<>(sub2);
        assertEquals(Arrays.asList(3, null), list2);
    }

    @Test
    public void testHeadSetAndTailSet() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.add(1);
        set.add(2);
        set.add(3);
        set.add(null); // ordering: 1,2,3,null

        // headSet up to 2 (exclusive) => [1]
        SortedSet<Integer> head = set.headSet(2);
        assertEquals(Arrays.asList(1), new ArrayList<>(head));

        // headSet up to null (inclusive) => all elements
        SortedSet<Integer> headAll = set.headSet(null);
        assertEquals(Arrays.asList(1, 2, 3, null), new ArrayList<>(headAll));

        // tailSet from 2 (inclusive) => [2,3,null]
        SortedSet<Integer> tail = set.tailSet(2);
        assertEquals(Arrays.asList(2, 3, null), new ArrayList<>(tail));

        // tailSet from null (exclusive) => empty
        SortedSet<Integer> tailEmpty = set.tailSet(null);
        assertTrue(tailEmpty.isEmpty());
    }

    @Test
    public void testComparatorMethod() {
        // Natural ordering -> comparator() returns null
        ConcurrentNavigableSetNullSafe<String> natural = new ConcurrentNavigableSetNullSafe<>();
        assertNull(natural.comparator());

        // Custom comparator
        Comparator<String> comp = (a, b) -> {
            if (a == null && b == null) return 0;
            if (a == null) return -1;
            if (b == null) return 1;
            return a.compareToIgnoreCase(b);
        };
        ConcurrentNavigableSetNullSafe<String> custom = new ConcurrentNavigableSetNullSafe<>(comp);
        assertSame(comp, custom.comparator());
    }

    @Test
    public void testCollectionConstructor() {
        List<Integer> source = Arrays.asList(3, null, 1);
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>(source);

        // Expected natural order: 1,3,null
        List<Integer> expected = Arrays.asList(1, 3, null);
        List<Integer> actual = new ArrayList<>();
        for (Integer i : set) {
            actual.add(i);
        }
        assertEquals(expected, actual);
    }

    @Test
    public void testClearAndIsEmpty() {
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        set.add("a");
        set.add(null);
        assertFalse(set.isEmpty());
        assertEquals(2, set.size());

        set.clear();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
        assertFalse(set.contains("a"));
        assertFalse(set.contains(null));
    }

    @Test
    public void testDuplicateNullAddReturnsFalse() {
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        assertTrue(set.add(null));
        // second add of null should be false because set already contains it
        assertFalse(set.add(null));
        assertEquals(1, set.size());
    }
}
