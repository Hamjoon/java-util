package com.cedarsoftware.util;

import org.junit.Test;
import java.util.*;
import static org.junit.Assert.*;

public class ConcurrentNavigableSetNullSafeTest {

    /* --------------------------------------------------------------------- *
     *  Helper comparator that handles nulls (null is considered greater)   *
     * --------------------------------------------------------------------- */
    private static Comparator<String> lengthThenAlphaComparator() {
        return (a, b) -> {
            if (a == b) return 0;
            if (a == null) return 1;   // null greater than any non‑null
            if (b == null) return -1;
            int lenDiff = Integer.compare(a.length(), b.length());
            return (lenDiff != 0) ? lenDiff : a.compareTo(b);
        };
    }

    @Test
    public void testNaturalOrderingWithNulls() {
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();

        // add elements (including null) and verify containment
        assertTrue(set.add("b"));
        assertTrue(set.add(null));
        assertTrue(set.add("a"));
        assertFalse(set.add("a")); // duplicate

        assertTrue(set.contains("a"));
        assertTrue(set.contains("b"));
        assertTrue(set.contains(null));
        assertEquals(3, set.size());

        // natural order: "a" < "b" < null (null considered greater)
        assertEquals("a", set.first());
        assertEquals(null, set.last());

        // lower/floor/ceiling/higher checks
        assertNull(set.lower(null));               // nothing greater than null
        assertEquals("b", set.lower(null));        // lower than null is "b"
        assertEquals("b", set.floor("b"));
        assertEquals("a", set.lower("b"));
        assertEquals("a", set.floor("a"));
        assertEquals("b", set.ceiling("a"));
        assertEquals(null, set.ceiling(null));
        assertEquals(null, set.higher("b"));      // higher than "b" is null
        assertNull(set.higher(null));              // no element higher than null
    }

    @Test
    public void testRemoveAndClear() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.add(1);
        set.add(2);
        set.add(null);

        assertTrue(set.remove(1));
        assertFalse(set.contains(1));
        assertEquals(2, set.size());

        assertTrue(set.remove(null));
        assertFalse(set.contains(null));
        assertEquals(1, set.size());

        set.clear();
        assertTrue(set.isEmpty());
    }

    @Test
    public void testIteratorOrderAndRemove() {
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        set.add("c");
        set.add("a");
        set.add(null);
        set.add("b");

        List<String> iterated = new ArrayList<>();
        Iterator<String> it = set.iterator();
        while (it.hasNext()) {
            iterated.add(it.next());
        }
        // Expected natural order: a, b, c, null
        assertEquals(Arrays.asList("a", "b", "c", null), iterated);

        // remove "b" via iterator
        it = set.iterator();
        while (it.hasNext()) {
            if ("b".equals(it.next())) {
                it.remove();
                break;
            }
        }
        assertFalse(set.contains("b"));
        assertEquals(3, set.size());
    }

    @Test
    public void testDescendingSetAndIterator() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.add(10);
        set.add(20);
        set.add(null);
        set.add(5);

        NavigableSet<Integer> desc = set.descendingSet();
        List<Integer> descIterated = new ArrayList<>();
        for (Integer i : desc) {
            descIterated.add(i);
        }
        // Expected descending order: null, 20, 10, 5
        assertEquals(Arrays.asList(null, 20, 10, 5), descIterated);

        // remove 10 via descending iterator and verify original set
        Iterator<Integer> dit = desc.descendingIterator(); // actually descendingIterator of original set
        while (dit.hasNext()) {
            if (Integer.valueOf(10).equals(dit.next())) {
                dit.remove();
                break;
            }
        }
        assertFalse(set.contains(10));
        assertEquals(3, set.size());
    }

    @Test
    public void testSubSetInclusiveExclusive() {
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        set.add("a");
        set.add("b");
        set.add("c");
        set.add(null);

        // subSet from "a" (inclusive) to null (exclusive) => a, b, c
        NavigableSet<String> sub = set.subSet("a", true, null, false);
        assertTrue(sub.containsAll(Arrays.asList("a", "b", "c")));
        assertFalse(sub.contains(null));
        assertEquals(3, sub.size());

        // subSet from "b" (exclusive) to "c" (inclusive) => only "c"
        NavigableSet<String> sub2 = set.subSet("b", false, "c", true);
        assertEquals(Collections.singleton("c"), sub2);
    }

    @Test
    public void testHeadSetAndTailSet() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.add(1);
        set.add(2);
        set.add(3);
        set.add(null);

        // headSet up to 2 (exclusive) => 1
        SortedSet<Integer> head = set.headSet(2);
        assertEquals(Collections.singleton(1), head);

        // tailSet from 2 (inclusive) => 2,3,null
        SortedSet<Integer> tail = set.tailSet(2);
        assertTrue(tail.containsAll(Arrays.asList(2, 3, null)));
        assertEquals(3, tail.size());
    }

    @Test
    public void testPollFirstAndPollLast() {
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        set.add("x");
        set.add("y");
        set.add(null);

        assertEquals("x", set.pollFirst());
        assertEquals(null, set.pollLast());
        assertEquals(1, set.size());
        assertTrue(set.contains("y"));
    }

    @Test
    public void testCustomComparatorBehavior() {
        Comparator<String> comp = lengthThenAlphaComparator();
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>(comp);

        // Verify that comparator() returns the same instance we passed
        assertSame(comp, set.comparator());

        set.add("aa");   // length 2
        set.add("b");    // length 1
        set.add("ccc"); // length 3
        set.add(null);

        // Order should be by length then alphabetic: "b", "aa", "ccc", null
        List<String> expected = Arrays.asList("b", "aa", "ccc", null);
        List<String> actual = new ArrayList<>();
        for (String s : set) {
            actual.add(s);
        }
        assertEquals(expected, actual);

        assertEquals("b", set.first());
        assertEquals(null, set.last());

        // lower/ceiling with custom comparator
        assertNull(set.lower("b"));           // nothing lower than smallest element
        assertEquals("b", set.ceiling("b"));
        assertEquals("aa", set.higher("b"));
    }

    @Test
    public void testConstructorFromCollection() {
        List<String> list = Arrays.asList("alpha", null, "beta", "alpha");
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>(list);

        // Duplicates removed, null kept
        assertEquals(3, set.size());
        assertTrue(set.containsAll(Arrays.asList("alpha", "beta", null)));

        // Natural order: "alpha", "beta", null
        Iterator<String> it = set.iterator();
        assertEquals("alpha", it.next());
        assertEquals("beta", it.next());
        assertNull(it.next());
    }

    @Test
    public void testComparatorIsNullForNaturalOrdering() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        assertNull(set.comparator());
    }

    @Test
    public void testDescendingIteratorOrder() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.add(1);
        set.add(3);
        set.add(2);
        set.add(null);

        Iterator<Integer> dit = set.descendingIterator();
        List<Integer> descending = new ArrayList<>();
        while (dit.hasNext()) {
            descending.add(dit.next());
        }
        // Expected descending order: null, 3, 2, 1
        assertEquals(Arrays.asList(null, 3, 2, 1), descending);
    }

    @Test
    public void testAddReturnsFalseOnDuplicateIncludingNull() {
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        assertTrue(set.add(null));
        assertFalse(set.add(null)); // duplicate null
        assertTrue(set.add("test"));
        assertFalse(set.add("test")); // duplicate non‑null
        assertEquals(2, set.size());
    }
}
