package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class ConcurrentNavigableSetNullSafeTest {

    // ----------------------------------------------------------------------
    // Basic add / contains / remove / clear / size / isEmpty
    // ----------------------------------------------------------------------
    @Test
    public void testBasicSetOperations() {
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();

        assertTrue(set.isEmpty());
        assertEquals(0, set.size());

        // add non‑null elements
        assertTrue(set.add("a"));
        assertTrue(set.add("c"));
        assertTrue(set.add("b"));
        assertFalse(set.add("a")); // duplicate

        assertFalse(set.isEmpty());
        assertEquals(3, set.size());

        // contains
        assertTrue(set.contains("a"));
        assertTrue(set.contains("b"));
        assertTrue(set.contains("c"));
        assertFalse(set.contains("d"));

        // remove
        assertTrue(set.remove("b"));
        assertFalse(set.contains("b"));
        assertEquals(2, set.size());

        // clear
        set.clear();
        assertTrue(set.isEmpty());
    }

    @Test
    public void testNullElementHandling() {
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();

        // null is allowed
        assertTrue(set.add(null));
        assertTrue(set.contains(null));
        assertEquals(1, set.size());

        // adding another null does nothing (set semantics)
        assertFalse(set.add(null));
        assertEquals(1, set.size());

        // remove null
        assertTrue(set.remove(null));
        assertFalse(set.contains(null));
        assertTrue(set.isEmpty());
    }

    // ----------------------------------------------------------------------
    // Ordering: lower / floor / ceiling / higher with natural ordering
    // ----------------------------------------------------------------------
    @Test
    public void testNavigableMethodsNaturalOrdering() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.add(10);
        set.add(20);
        set.add(30);
        set.add(null); // null should be considered greater than any non‑null

        // lower
        assertEquals(Integer.valueOf(20), set.lower(30));
        assertEquals(Integer.valueOf(10), set.lower(20));
        assertNull(set.lower(10)); // nothing lower than the smallest non‑null
        assertEquals(Integer.valueOf(30), set.lower(null)); // null is greatest

        // floor
        assertEquals(Integer.valueOf(30), set.floor(null));
        assertEquals(Integer.valueOf(20), set.floor(20));
        assertNull(set.floor(5));

        // ceiling
        assertEquals(Integer.valueOf(10), set.ceiling(5));
        assertEquals(Integer.valueOf(20), set.ceiling(20));
        assertEquals(null, set.ceiling(null)); // null is present and is ceiling of null

        // higher
        assertEquals(Integer.valueOf(30), set.higher(20));
        assertNull(set.higher(30));
        assertEquals(null, set.higher(null)); // nothing higher than null
    }

    @Test
    public void testPollFirstAndLast() {
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        set.add("alpha");
        set.add("beta");
        set.add(null); // null is last

        // pollFirst should return the smallest element ("alpha")
        assertEquals("alpha", set.pollFirst());
        assertFalse(set.contains("alpha"));
        assertEquals(2, set.size());

        // pollLast should return null (the sentinel)
        assertNull(set.pollLast());
        assertFalse(set.contains(null));
        assertEquals(1, set.size());
    }

    // ----------------------------------------------------------------------
    // Comparator handling (custom comparator)
    // ----------------------------------------------------------------------
    @Test
    public void testCustomComparatorReverseOrder() {
        Comparator<String> reverse = Comparator.reverseOrder();
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>(reverse);

        set.add("a");
        set.add("c");
        set.add("b");
        set.add(null); // null is considered greater (i.e., first in reverse order)

        // In reverse order, null should be first
        assertEquals(null, set.first());
        assertEquals("c", set.last());

        // lower (in reverse order) of "b" should be "c"
        assertEquals("c", set.lower("b"));
        // higher of "b" should be "a"
        assertEquals("a", set.higher("b"));
    }

    @Test
    public void testComparatorReturnedIsOriginal() {
        Comparator<String> caseInsensitive = String.CASE_INSENSITIVE_ORDER;
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>(caseInsensitive);
        assertSame(caseInsensitive, set.comparator());
    }

    // ----------------------------------------------------------------------
    // SubSet, headSet, tailSet with inclusivity flags
    // ----------------------------------------------------------------------
    @Test
    public void testSubSetInclusiveExclusive() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(Arrays.asList(1, 2, 3, 4, 5, null));

        // Subset from 2 (inclusive) to 4 (exclusive) => {2,3}
        NavigableSet<Integer> sub = set.subSet(2, true, 4, false);
        assertEquals(new HashSet<>(Arrays.asList(2, 3)), new HashSet<>(sub));

        // Subset from 2 (exclusive) to 4 (inclusive) => {3,4}
        NavigableSet<Integer> sub2 = set.subSet(2, false, 4, true);
        assertEquals(new HashSet<>(Arrays.asList(3, 4)), new HashSet<>(sub2));
    }

    @Test
    public void testHeadSetAndTailSet() {
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(Arrays.asList("apple", "banana", "cherry", null));

        // headSet up to "banana" (exclusive) => {"apple"}
        SortedSet<String> head = set.headSet("banana");
        assertEquals(Collections.singleton("apple"), new HashSet<>(head));

        // tailSet from "banana" (inclusive) => {"banana","cherry",null}
        SortedSet<String> tail = set.tailSet("banana");
        assertEquals(new HashSet<>(Arrays.asList("banana", "cherry", null)), new HashSet<>(tail));
    }

    // ----------------------------------------------------------------------
    // Descending set and iterator order
    // ----------------------------------------------------------------------
    @Test
    public void testDescendingSetAndIterator() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(Arrays.asList(1, 2, 3, null));

        NavigableSet<Integer> descending = set.descendingSet();

        // Expected order: null, 3, 2, 1
        Iterator<Integer> it = descending.iterator();
        List<Integer> actual = new ArrayList<>();
        while (it.hasNext()) {
            actual.add(it.next());
        }
        List<Integer> expected = Arrays.asList(null, 3, 2, 1);
        assertEquals(expected, actual);

        // descendingIterator on original set should give same order
        Iterator<Integer> dIt = set.descendingIterator();
        List<Integer> actualDesc = new ArrayList<>();
        while (dIt.hasNext()) {
            actualDesc.add(dIt.next());
        }
        assertEquals(expected, actualDesc);
    }

    // ----------------------------------------------------------------------
    // First and last element retrieval
    // ----------------------------------------------------------------------
    @Test
    public void testFirstAndLast() {
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        set.add("a");
        set.add("c");
        set.add("b");
        // natural ordering: "a" first, "c" last
        assertEquals("a", set.first());
        assertEquals("c", set.last());

        // after adding null, null becomes last
        set.add(null);
        assertEquals(null, set.last());
    }

    // ----------------------------------------------------------------------
    // Iterator remove operation
    // ----------------------------------------------------------------------
    @Test
    public void testIteratorRemove() {
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(Arrays.asList("x", "y", "z"));
        Iterator<String> it = set.iterator();
        while (it.hasNext()) {
            String val = it.next();
            if ("y".equals(val)) {
                it.remove();
            }
        }
        assertFalse(set.contains("y"));
        assertEquals(2, set.size());
    }

    // ----------------------------------------------------------------------
    // Construction from collection with nulls and custom comparator
    // ----------------------------------------------------------------------
    @Test
    public void testConstructionFromCollection() {
        List<String> list = Arrays.asList("delta", null, "alpha", "charlie");
        Comparator<String> comp = Comparator.naturalOrder();
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>(list, comp);

        // natural order with null considered greatest: [alpha, charlie, delta, null]
        List<String> expectedOrder = Arrays.asList("alpha", "charlie", "delta", null);
        List<String> actualOrder = new ArrayList<>();
        for (String s : set) {
            actualOrder.add(s);
        }
        assertEquals(expectedOrder, actualOrder);
    }

    // ----------------------------------------------------------------------
    // Ensure that internal sentinel never leaks through public API
    // ----------------------------------------------------------------------
    @Test
    public void testSentinelIsNeverReturned() {
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        set.add(null);
        // All public methods should return null, never the sentinel string
        assertNull(set.first());
        assertNull(set.last());
        assertNull(set.pollFirst());
        assertNull(set.pollLast());

        // iterator should produce a single null element
        Iterator<String> it = set.iterator();
        assertTrue(it.hasNext());
        assertNull(it.next());
        assertFalse(it.hasNext());
    }
}
