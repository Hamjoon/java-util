package com.cedarsoftware.util;

import org.junit.Test;
import java.util.*;
import static org.junit.Assert.*;

public class ConcurrentNavigableSetNullSafeTest {

    /* ----------------------------------------------------------------------
     * Public methods of ConcurrentNavigableSetNullSafe (including those from
     * NavigableSet/SortedSet):
     *
     * Comparator<? super E> comparator()
     * E lower(E e)
     * E floor(E e)
     * E ceiling(E e)
     * E higher(E e)
     * E pollFirst()
     * E pollLast()
     * Iterator<E> iterator()
     * NavigableSet<E> descendingSet()
     * Iterator<E> descendingIterator()
     * NavigableSet<E> subSet(E fromElement, boolean fromInclusive,
     *                       E toElement, boolean toInclusive)
     * NavigableSet<E> headSet(E toElement, boolean inclusive)
     * NavigableSet<E> tailSet(E fromElement, boolean inclusive)
     * SortedSet<E> subSet(E fromElement, E toElement)
     * SortedSet<E> headSet(E toElement)
     * SortedSet<E> tailSet(E fromElement)
     * E first()
     * E last()
     * int size()
     * boolean isEmpty()
     * boolean contains(Object o)
     * boolean add(E e)
     * boolean remove(Object o)
     * void clear()
     *
     * Constructors (tested indirectly):
     * - ConcurrentNavigableSetNullSafe()
     * - ConcurrentNavigableSetNullSafe(Comparator<? super E>)
     * - ConcurrentNavigableSetNullSafe(Collection<? extends E>)
     * - ConcurrentNavigableSetNullSafe(Collection<? extends E>, Comparator<? super E>)
     * ---------------------------------------------------------------------- */

    /* -------------------------- Basic Functionality ----------------------- */

    @Test
    public void testAddContainsAndSize() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());

        assertTrue(set.add(5));
        assertTrue(set.contains(5));
        assertEquals(1, set.size());

        // duplicate add should return false and not change size
        assertFalse(set.add(5));
        assertEquals(1, set.size());
    }

    @Test
    public void testAddNullElement() {
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        assertTrue(set.add(null));
        assertTrue(set.contains(null));
        assertEquals(1, set.size());

        // second null add should be duplicate
        assertFalse(set.add(null));
        assertEquals(1, set.size());
    }

    @Test
    public void testRemoveElements() {
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        set.add("a");
        set.add(null);
        set.add("b");

        assertTrue(set.remove("a"));
        assertFalse(set.contains("a"));
        assertEquals(2, set.size());

        assertTrue(set.remove(null));
        assertFalse(set.contains(null));
        assertEquals(1, set.size());

        // removing non‑existing element
        assertFalse(set.remove("nonexistent"));
    }

    @Test
    public void testClear() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.add(1);
        set.add(2);
        set.add(null);
        assertFalse(set.isEmpty());
        set.clear();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    /* -------------------------- Navigation Methods ----------------------- */

    @Test
    public void testNavigationMethodsWithNaturalOrdering() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.add(10);
        set.add(20);
        set.add(30);
        set.add(null); // null is considered greater than any non‑null

        // lower
        assertEquals(Integer.valueOf(20), set.lower(30));
        assertEquals(Integer.valueOf(10), set.lower(20));
        assertNull(set.lower(10)); // nothing lower than smallest non‑null
        assertEquals(Integer.valueOf(30), set.lower(null)); // null is greatest

        // floor
        assertEquals(Integer.valueOf(30), set.floor(null));
        assertEquals(Integer.valueOf(20), set.floor(20));
        assertNull(set.floor(5));

        // ceiling
        assertEquals(Integer.valueOf(10), set.ceiling(5));
        assertEquals(Integer.valueOf(20), set.ceiling(20));
        assertNull(set.ceiling(null)); // no element greater than null

        // higher
        assertEquals(Integer.valueOf(20), set.higher(10));
        assertEquals(Integer.valueOf(null), set.higher(30));
        assertNull(set.higher(null));
    }

    @Test
    public void testNavigationMethodsWithCustomComparator() {
        // Comparator that orders strings by length, null is treated as length 0 (smallest)
        Comparator<String> lengthComparator = (s1, s2) -> {
            int len1 = (s1 == null) ? 0 : s1.length();
            int len2 = (s2 == null) ? 0 : s2.length();
            return Integer.compare(len1, len2);
        };
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
        set.add("aa");
        set.add("bbbb");
        set.add(null);
        set.add("c");

        // Order by length: null(0), "c"(1), "aa"(2), "bbbb"(4)

        assertNull(set.lower("c")); // null is lower than "c"
        assertEquals(null, set.floor(null));
        assertEquals("c", set.higher(null));
        assertEquals("aa", set.ceiling("a"));
    }

    @Test
    public void testFirstLastPoll() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.add(2);
        set.add(1);
        set.add(null);
        set.add(3);

        assertEquals(Integer.valueOf(1), set.first());
        assertEquals(null, set.last()); // null is greatest

        assertEquals(Integer.valueOf(1), set.pollFirst());
        assertEquals(Integer.valueOf(2), set.first());

        assertEquals(null, set.pollLast());
        assertFalse(set.contains(null));
    }

    /* -------------------------- Iterator Tests --------------------------- */

    @Test
    public void testIteratorOrderAndRemove() {
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        set.add("b");
        set.add("a");
        set.add(null);
        set.add("c");

        Iterator<String> it = set.iterator();
        List<String> elements = new ArrayList<>();
        while (it.hasNext()) {
            elements.add(it.next());
        }
        // Natural ordering: "a", "b", "c", null
        assertEquals(Arrays.asList("a", "b", "c", null), elements);

        // Remove via iterator
        it = set.iterator();
        while (it.hasNext()) {
            String v = it.next();
            if ("b".equals(v)) {
                it.remove();
            }
        }
        assertFalse(set.contains("b"));
        assertEquals(3, set.size());
    }

    @Test
    public void testDescendingIterator() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.add(1);
        set.add(2);
        set.add(3);
        set.add(null); // greatest

        Iterator<Integer> dit = set.descendingIterator();
        List<Integer> desc = new ArrayList<>();
        while (dit.hasNext()) {
            desc.add(dit.next());
        }
        assertEquals(Arrays.asList(null, 3, 2, 1), desc);
    }

    /* -------------------------- View Tests (subSet, headSet, tailSet) -------------------------- */

    @Test
    public void testSubSetInclusiveExclusive() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        for (int i = 1; i <= 5; i++) {
            set.add(i);
        }

        NavigableSet<Integer> sub = set.subSet(2, true, 4, false);
        assertEquals(new HashSet<>(Arrays.asList(2, 3)), new HashSet<>(sub));

        // modify view and ensure original reflects change
        sub.remove(2);
        assertFalse(set.contains(2));
        assertEquals(4, set.size());
    }

    @Test
    public void testHeadSetAndTailSet() {
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        set.add("a");
        set.add("b");
        set.add("c");
        set.add(null);

        NavigableSet<String> head = set.headSet("b", true);
        assertEquals(new HashSet<>(Arrays.asList("a", "b")), new HashSet<>(head));

        NavigableSet<String> tail = set.tailSet("b", false);
        assertEquals(new HashSet<>(Arrays.asList("c", null)), new HashSet<>(tail));

        // Adding via view should affect original set
        head.add("aa");
        assertTrue(set.contains("aa"));
    }

    @Test
    public void testSortedSetViews() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.add(10);
        set.add(20);
        set.add(30);

        SortedSet<Integer> ssHead = set.headSet(20);
        assertEquals(new HashSet<>(Collections.singletonList(10)), new HashSet<>(ssHead));

        SortedSet<Integer> ssTail = set.tailSet(20);
        assertEquals(new HashSet<>(Arrays.asList(20, 30)), new HashSet<>(ssTail));

        SortedSet<Integer> ssSub = set.subSet(10, 30);
        assertEquals(new HashSet<>(Arrays.asList(10, 20)), new HashSet<>(ssSub));
    }

    /* -------------------------- Descending Set View ----------------------- */

    @Test
    public void testDescendingSetView() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.add(1);
        set.add(2);
        set.add(3);
        set.add(null);

        NavigableSet<Integer> descending = set.descendingSet();
        List<Integer> expected = Arrays.asList(null, 3, 2, 1);
        List<Integer> actual = new ArrayList<>(descending);
        assertEquals(expected, actual);

        // Remove via descending view
        descending.remove(3);
        assertFalse(set.contains(3));
        assertEquals(3, set.size());
    }

    /* -------------------------- Comparator Retrieval ----------------------- */

    @Test
    public void testComparatorReturned() {
        Comparator<String> comp = Comparator.reverseOrder();
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>(comp);
        assertSame(comp, set.comparator());

        // Natural ordering case
        ConcurrentNavigableSetNullSafe<Integer> naturalSet = new ConcurrentNavigableSetNullSafe<>();
        assertNull(naturalSet.comparator());
    }

    /* -------------------------- Constructor Edge Cases ---------------------- */

    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullCollectionThrows() {
        new ConcurrentNavigableSetNullSafe<>(null);
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullCollectionAndComparatorThrows() {
        new ConcurrentNavigableSetNullSafe<>(null, null);
    }

    @Test
    public void testCollectionConstructorCopiesElementsIncludingNull() {
        List<String> list = Arrays.asList("x", null, "y");
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>(list);
        assertTrue(set.contains("x"));
        assertTrue(set.contains("y"));
        assertTrue(set.contains(null));
        assertEquals(3, set.size());
    }

    /* -------------------------- Edge Cases for Navigation with Empty Set ---------------------- */

    @Test
    public void testNavigationMethodsOnEmptySetReturnNull() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        assertNull(set.lower(10));
        assertNull(set.floor(10));
        assertNull(set.ceiling(10));
        assertNull(set.higher(10));
        assertNull(set.first());
        assertNull(set.last());
        assertNull(set.pollFirst());
        assertNull(set.pollLast());
    }

    /* -------------------------- Null Handling in Contains/Remove ---------------------- */

    @Test
    public void testContainsRemoveWithNullArgument() {
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        set.add(null);
        assertTrue(set.contains(null));
        assertTrue(set.remove(null));
        assertFalse(set.contains(null));
    }

    /* -------------------------- Stress Test of Null Ordering ---------------------- */

    @Test
    public void testMultipleNullsAndOrdering() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.add(5);
        set.add(null);
        set.add(1);
        set.add(3);

        // Expected natural order: 1,3,5,null
        List<Integer> expected = Arrays.asList(1, 3, 5, null);
        List<Integer> actual = new ArrayList<>();
        for (Integer i : set) {
            actual.add(i);
        }
        assertEquals(expected, actual);
    }
}
