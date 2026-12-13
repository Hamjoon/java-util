package com.cedarsoftware.util;

import org.junit.Test;
import java.util.*;
import static org.junit.Assert.*;

public class ConcurrentNavigableSetNullSafeTest {

    /** Helper comparator that orders Integers in descending order and treats {@code null}
     *  as the smallest element. */
    private static Comparator<Integer> descendingWithNullFirst() {
        return (a, b) -> {
            if (a == null && b == null) return 0;
            if (a == null) return -1;   // null is smaller
            if (b == null) return 1;
            // descending order for non‑null integers
            return Integer.compare(b, a);
        };
    }

    @Test
    public void testAddContainsAndSize() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        assertTrue(set.isEmpty());

        assertTrue(set.add(10));
        assertTrue(set.add(20));
        assertTrue(set.add(null));
        // duplicate adds must return false and not increase size
        assertFalse(set.add(10));
        assertFalse(set.add(null));

        assertEquals(3, set.size());
        assertTrue(set.contains(10));
        assertTrue(set.contains(20));
        assertTrue(set.contains(null));
        assertFalse(set.contains(30));
    }

    @Test
    public void testRemoveAndClear() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.add(1);
        set.add(2);
        set.add(null);

        assertTrue(set.remove(2));
        assertFalse(set.contains(2));
        assertEquals(2, set.size());

        assertTrue(set.remove(null));
        assertFalse(set.contains(null));
        assertEquals(1, set.size());

        set.clear();
        assertTrue(set.isEmpty());
    }

    @Test
    public void testIteratorOrderAndUnmasking() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.add(3);
        set.add(1);
        set.add(2);
        set.add(null);

        // Natural ordering: null is considered greater (see wrapComparator)
        List<Integer> expected = Arrays.asList(1, 2, 3, null);
        List<Integer> actual = new ArrayList<>();
        for (Integer i : set) {
            actual.add(i);
        }
        assertEquals(expected, actual);
    }

    @Test
    public void testFirstAndLast() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.add(5);
        set.add(1);
        set.add(3);
        set.add(null);

        assertEquals(Integer.valueOf(1), set.first());
        assertEquals(null, set.last());
    }

    @Test
    public void testNavigableMethods_NaturalOrdering() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(Arrays.asList(1, 2, 3, null));

        // lower, floor, ceiling, higher for a present element
        assertEquals(Integer.valueOf(1), set.lower(2));
        assertEquals(Integer.valueOf(2), set.floor(2));
        assertEquals(Integer.valueOf(2), set.ceiling(2));
        assertEquals(Integer.valueOf(3), set.higher(2));

        // lower of null should be the greatest non‑null element (3)
        assertEquals(Integer.valueOf(3), set.lower(null));
        // floor/ceiling of null is null itself
        assertNull(set.floor(null));
        assertNull(set.ceiling(null));
        // higher of null is null (nothing greater)
        assertNull(set.higher(null));

        // lower of a value not in the set
        assertEquals(Integer.valueOf(3), set.lower(4));
        assertEquals(Integer.valueOf(4), set.higher(4)); // 4 not present, higher should be null (since null is greatest)
        assertNull(set.higher(4));
    }

    @Test
    public void testPollFirstAndPollLast() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(Arrays.asList(10, 20, null));

        Integer first = set.pollFirst();
        assertEquals(Integer.valueOf(10), first);
        assertEquals(2, set.size());

        Integer last = set.pollLast();
        assertNull(last);
        assertEquals(1, set.size());
        assertEquals(Integer.valueOf(20), set.first());
    }

    @Test
    public void testDescendingSetAndIterator() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(Arrays.asList(1, 2, 3, null));

        NavigableSet<Integer> descending = set.descendingSet();
        List<Integer> expected = Arrays.asList(null, 3, 2, 1);
        List<Integer> actual = new ArrayList<>();
        for (Integer i : descending) {
            actual.add(i);
        }
        assertEquals(expected, actual);

        // first() of descending view should be the original last (null)
        assertNull(descending.first());
        // last() of descending view should be the original first (1)
        assertEquals(Integer.valueOf(1), descending.last());
    }

    @Test
    public void testSubSetInclusiveExclusive() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(Arrays.asList(1, 2, 3, 4, 5, null));

        NavigableSet<Integer> sub = set.subSet(2, true, 4, false);
        List<Integer> expected = Arrays.asList(2, 3);
        List<Integer> actual = new ArrayList<>(sub);
        assertEquals(expected, actual);
        assertEquals(2, sub.size());

        // Verify that modifications affect the original set
        assertTrue(sub.remove(2));
        assertFalse(set.contains(2));
        assertEquals(5, set.size());
    }

    @Test
    public void testHeadSetAndTailSet() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(Arrays.asList(1, 2, 3, 4, 5, null));

        // headSet to 3 exclusive
        SortedSet<Integer> head = set.headSet(3);
        List<Integer> expectedHead = Arrays.asList(1, 2);
        assertEquals(expectedHead, new ArrayList<>(head));

        // tailSet from 3 inclusive
        SortedSet<Integer> tail = set.tailSet(3);
        List<Integer> expectedTail = Arrays.asList(3, 4, 5, null);
        assertEquals(expectedTail, new ArrayList<>(tail));
    }

    @Test
    public void testCustomComparatorNullFirst() {
        Comparator<Integer> comp = descendingWithNullFirst();
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>(comp);
        set.addAll(Arrays.asList(1, 2, 3, null));

        // Expected order: null (smallest), 3, 2, 1 (descending)
        List<Integer> expected = Arrays.asList(null, 3, 2, 1);
        List<Integer> actual = new ArrayList<>();
        for (Integer i : set) {
            actual.add(i);
        }
        assertEquals(expected, actual);

        // first should be null, last should be 1
        assertNull(set.first());
        assertEquals(Integer.valueOf(1), set.last());

        // lower/ceiling/floor/higher respecting the custom comparator
        assertNull(set.lower(3));          // null is smaller than any non‑null
        assertNull(set.floor(3));           // null is the greatest element less than or equal to 3
        assertEquals(Integer.valueOf(3), set.ceiling(3));
        assertEquals(Integer.valueOf(2), set.higher(3));
    }

    @Test
    public void testConstructorFromCollection() {
        List<Integer> source = Arrays.asList(5, null, 10);
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>(source);
        assertEquals(3, set.size());
        assertTrue(set.containsAll(source));
    }

    @Test
    public void testConstructorFromCollectionWithComparator() {
        List<Integer> source = Arrays.asList(5, null, 10);
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>(source, descendingWithNullFirst());

        // order should be null, 10, 5
        List<Integer> expected = Arrays.asList(null, 10, 5);
        List<Integer> actual = new ArrayList<>();
        for (Integer i : set) {
            actual.add(i);
        }
        assertEquals(expected, actual);
    }

    @Test
    public void testComparatorMethodReturnsOriginalComparator() {
        Comparator<Integer> comp = descendingWithNullFirst();
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>(comp);
        assertSame(comp, set.comparator());

        ConcurrentNavigableSetNullSafe<Integer> natural = new ConcurrentNavigableSetNullSafe<>();
        assertNull(natural.comparator());
    }

    @Test
    public void testContainsAndRemoveWithNullSentinelInternally() {
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        set.add(null);
        set.add("a");
        set.add("b");

        assertTrue(set.contains(null));
        assertTrue(set.contains("a"));
        assertTrue(set.remove(null));
        assertFalse(set.contains(null));
        assertEquals(2, set.size());
    }

    @Test
    public void testDescendingIterator() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(Arrays.asList(1, 2, 3, null));

        Iterator<Integer> it = set.descendingIterator();
        List<Integer> expected = Arrays.asList(null, 3, 2, 1);
        List<Integer> actual = new ArrayList<>();
        while (it.hasNext()) {
            actual.add(it.next());
        }
        assertEquals(expected, actual);
    }

    @Test
    public void testSubSetViaSortedSetMethod() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(Arrays.asList(1, 2, 3, 4, 5));

        SortedSet<Integer> subset = set.subSet(2, 4); // fromInclusive true, toInclusive false
        List<Integer> expected = Arrays.asList(2, 3);
        assertEquals(expected, new ArrayList<>(subset));
    }

    @Test
    public void testHeadSetViaSortedSetMethod() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(Arrays.asList(1, 2, 3, 4));

        SortedSet<Integer> head = set.headSet(3); // exclusive
        List<Integer> expected = Arrays.asList(1, 2);
        assertEquals(expected, new ArrayList<>(head));
    }

    @Test
    public void testTailSetViaSortedSetMethod() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(Arrays.asList(1, 2, 3, 4));

        SortedSet<Integer> tail = set.tailSet(2); // inclusive
        List<Integer> expected = Arrays.asList(2, 3, 4);
        assertEquals(expected, new ArrayList<>(tail));
    }
}
