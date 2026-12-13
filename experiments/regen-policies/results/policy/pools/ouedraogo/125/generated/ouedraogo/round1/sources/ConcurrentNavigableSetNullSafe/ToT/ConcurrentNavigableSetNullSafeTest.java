package com.cedarsoftware.util;

import org.junit.Test;
import org.junit.Before;
import java.util.*;
import java.util.concurrent.ConcurrentSkipListSet;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConcurrentNavigableSetNullSafeTest {

    private ConcurrentNavigableSetNullSafe<Integer> naturalSet;
    private ConcurrentNavigableSetNullSafe<String> comparatorSet;

    @Before
    public void setUp() {
        naturalSet = new ConcurrentNavigableSetNullSafe<>();
        Comparator<String> reverse = Comparator.reverseOrder();
        comparatorSet = new ConcurrentNavigableSetNullSafe<>(reverse);
    }

    /* ---------- Constructor Tests ---------- */

    @Test
    public void testDefaultConstructor_AllowsNullAndNaturalOrdering() {
        assertTrue(naturalSet.isEmpty());
        assertTrue(naturalSet.add(10));
        assertTrue(naturalSet.add(null));
        assertTrue(naturalSet.add(5));
        // natural ordering: 5,10,null (null considered greatest)
        List<Integer> expected = Arrays.asList(5, 10, null);
        List<Integer> actual = new ArrayList<>();
        for (Integer i : naturalSet) {
            actual.add(i);
        }
        assertEquals(expected, actual);
    }

    @Test
    public void testComparatorConstructor_UsesProvidedComparator() {
        assertTrue(comparatorSet.isEmpty());
        assertTrue(comparatorSet.add("a"));
        assertTrue(comparatorSet.add("c"));
        assertTrue(comparatorSet.add(null)); // null should be treated as greatest
        // reverse order: null, c, a
        List<String> expected = Arrays.asList(null, "c", "a");
        List<String> actual = new ArrayList<>();
        for (String s : comparatorSet) {
            actual.add(s);
        }
        assertEquals(expected, actual);
        assertThat(comparatorSet.comparator(), sameInstance((Comparator<?>) Comparator.reverseOrder()));
    }

    @Test(expected = NullPointerException.class)
    public void testCollectionConstructor_NullCollectionThrows() {
        new ConcurrentNavigableSetNullSafe<>(null);
    }

    @Test
    public void testCollectionConstructor_MasksNullElements() {
        List<String> list = Arrays.asList("x", null, "y");
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>(list);
        assertEquals(3, set.size());
        assertTrue(set.contains(null));
        assertTrue(set.contains("x"));
        assertTrue(set.contains("y"));
    }

    @Test
    public void testCollectionAndComparatorConstructor_MasksNullAndOrdersByComparator() {
        List<Integer> list = Arrays.asList(3, null, 1, 2);
        Comparator<Integer> reverse = Comparator.reverseOrder();
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>(list, reverse);
        // reverse order: null, 3, 2, 1
        List<Integer> expected = Arrays.asList(null, 3, 2, 1);
        List<Integer> actual = new ArrayList<>();
        for (Integer i : set) {
            actual.add(i);
        }
        assertEquals(expected, actual);
    }

    /* ---------- Basic Set Operations ---------- */

    @Test
    public void testAddRemoveContains_SizeAndEmpty() {
        assertTrue(naturalSet.isEmpty());
        assertTrue(naturalSet.add(42));
        assertFalse(naturalSet.isEmpty());
        assertEquals(1, naturalSet.size());

        assertTrue(naturalSet.contains(42));
        assertTrue(naturalSet.remove(42));
        assertFalse(naturalSet.contains(42));
        assertTrue(naturalSet.isEmpty());
    }

    @Test
    public void testAddDuplicate_ReturnsFalse() {
        assertTrue(naturalSet.add(7));
        assertFalse(naturalSet.add(7)); // duplicate
        assertEquals(1, naturalSet.size());
    }

    @Test
    public void testContainsHandlesNullSentinel() {
        naturalSet.add(null);
        assertTrue(naturalSet.contains(null));
        assertFalse(naturalSet.contains(123));
    }

    @Test
    public void testClearEmptiesSet() {
        naturalSet.add(1);
        naturalSet.add(2);
        naturalSet.add(null);
        assertEquals(3, naturalSet.size());
        naturalSet.clear();
        assertTrue(naturalSet.isEmpty());
    }

    /* ---------- NavigableSet Methods ---------- */

    @Test
    public void testLowerFloorCeilingHigher_WithNulls() {
        naturalSet.add(10);
        naturalSet.add(20);
        naturalSet.add(null); // sentinel is greatest
        assertEquals(Integer.valueOf(10), naturalSet.lower(20));
        assertEquals(Integer.valueOf(20), naturalSet.floor(20));
        assertEquals(Integer.valueOf(20), naturalSet.ceiling(15));
        assertEquals(null, naturalSet.higher(20)); // null is greater than any non‑null
    }

    @Test
    public void testPollFirstAndPollLast_WithNulls() {
        naturalSet.add(5);
        naturalSet.add(15);
        naturalSet.add(null);
        assertEquals(Integer.valueOf(5), naturalSet.pollFirst());
        assertEquals(Integer.valueOf(null), naturalSet.pollLast()); // null is last
        assertEquals(Integer.valueOf(15), naturalSet.pollFirst());
        assertTrue(naturalSet.isEmpty());
    }

    @Test
    public void testFirstAndLast_NaturalOrdering() {
        naturalSet.add(3);
        naturalSet.add(1);
        naturalSet.add(null);
        assertEquals(Integer.valueOf(1), naturalSet.first());
        assertEquals(null, naturalSet.last());
    }

    @Test
    public void testDescendingSetAndIterator() {
        naturalSet.add(1);
        naturalSet.add(2);
        naturalSet.add(3);
        NavigableSet<Integer> desc = naturalSet.descendingSet();
        // descending order: 3,2,1
        List<Integer> expected = Arrays.asList(3, 2, 1);
        List<Integer> actual = new ArrayList<>(desc);
        assertEquals(expected, actual);

        Iterator<Integer> it = desc.iterator();
        assertTrue(it.hasNext());
        assertEquals(Integer.valueOf(3), it.next());
        it.remove(); // remove 3 via descending iterator
        assertFalse(desc.contains(3));
        assertTrue(naturalSet.contains(3) == false);
        assertEquals(2, naturalSet.size());
    }

    @Test
    public void testSubSet_InclusiveExclusive() {
        naturalSet.add(1);
        naturalSet.add(2);
        naturalSet.add(3);
        naturalSet.add(4);
        NavigableSet<Integer> sub = naturalSet.subSet(2, true, 4, false); // should contain 2,3
        List<Integer> expected = Arrays.asList(2, 3);
        List<Integer> actual = new ArrayList<>(sub);
        assertEquals(expected, actual);
    }

    @Test
    public void testHeadSetAndTailSet_WithNulls() {
        naturalSet.add(10);
        naturalSet.add(20);
        naturalSet.add(null);
        SortedSet<Integer> head = naturalSet.headSet(20); // exclusive
        assertThat(head, contains(10));
        SortedSet<Integer> tail = naturalSet.tailSet(20); // inclusive
        assertThat(tail, contains(20, null));
    }

    @Test
    public void testDescendingIterator_RemovesElementsCorrectly() {
        naturalSet.add(100);
        naturalSet.add(200);
        Iterator<Integer> it = naturalSet.descendingIterator();
        assertTrue(it.hasNext());
        assertEquals(Integer.valueOf(200), it.next());
        it.remove(); // removes 200
        assertFalse(naturalSet.contains(200));
        assertEquals(1, naturalSet.size());
    }

    /* ---------- Comparator Edge Cases ---------- */

    @Test
    public void testComparatorWithCustomLogic_NullIsGreatest() {
        Comparator<String> lengthThenAlpha = (a, b) -> {
            if (a == null && b == null) return 0;
            if (a == null) return 1;
            if (b == null) return -1;
            int len = Integer.compare(a.length(), b.length());
            return len != 0 ? len : a.compareTo(b);
        };
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>(lengthThenAlpha);
        set.add("aa");
        set.add("b");
        set.add(null);
        // order: null (greatest), "aa" (len2), "b" (len1)
        List<String> expected = Arrays.asList("b", "aa", null);
        List<String> actual = new ArrayList<>(set);
        assertEquals(expected, actual);
    }

    @Test
    public void testComparatorReturnedIsOriginal() {
        Comparator<Integer> comp = Comparator.naturalOrder();
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>(comp);
        assertThat(set.comparator(), sameInstance(comp));
    }

    /* ---------- Iterator Remove Consistency ---------- */

    @Test
    public void testIteratorRemoveAllElements() {
        naturalSet.add(1);
        naturalSet.add(2);
        naturalSet.add(3);
        Iterator<Integer> it = naturalSet.iterator();
        while (it.hasNext()) {
            it.next();
            it.remove();
        }
        assertTrue(naturalSet.isEmpty());
    }

    /* ---------- Stress Test with Mixed Nulls and Duplicates ---------- */

    @Test
    public void testMixedOperationsMaintainIntegrity() {
        naturalSet.add(null);
        naturalSet.add(5);
        naturalSet.add(1);
        naturalSet.add(5); // duplicate, ignored
        naturalSet.add(3);
        // Expected order: 1,3,5,null
        List<Integer> expected = Arrays.asList(1,3,5,null);
        List<Integer> actual = new ArrayList<>(naturalSet);
        assertEquals(expected, actual);

        // Remove middle element
        assertTrue(naturalSet.remove(3));
        expected = Arrays.asList(1,5,null);
        actual = new ArrayList<>(naturalSet);
        assertEquals(expected, actual);

        // Poll first and last
        assertEquals(Integer.valueOf(1), naturalSet.pollFirst());
        assertEquals(null, naturalSet.pollLast());
        assertEquals(1, naturalSet.size());
        assertTrue(naturalSet.contains(5));
    }

    /* ---------- Verify that internal sentinel never leaks ---------- */

    @Test
    public void testSentinelNeverAppearsInPublicViews() {
        naturalSet.add(null);
        naturalSet.add(42);
        // The internal sentinel string should never be visible via toString or iterator
        String sentinel = (String) getPrivateStaticField(ConcurrentNavigableSetNullSafe.class, "NULL_ELEMENT_SENTINEL");
        assertFalse(naturalSet.toString().contains(sentinel));
        for (Integer i : naturalSet) {
            assertFalse(i != null && i.toString().contains(sentinel));
        }
    }

    // Helper to access private static field for verification (reflection allowed in tests)
    private static Object getPrivateStaticField(Class<?> cls, String name) {
        try {
            java.lang.reflect.Field f = cls.getDeclaredField(name);
            f.setAccessible(true);
            return f.get(null);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
