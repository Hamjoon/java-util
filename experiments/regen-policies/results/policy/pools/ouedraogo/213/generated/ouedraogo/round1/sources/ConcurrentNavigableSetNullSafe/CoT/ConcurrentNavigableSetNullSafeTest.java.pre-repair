package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.util.*;

public class ConcurrentNavigableSetNullSafeTest {

    /* ----------------------------------------------------------------------
     *  Public API extracted from ConcurrentNavigableSetNullSafe
     * ---------------------------------------------------------------------- */
    // Constructors
    //   ConcurrentNavigableSetNullSafe()
    //   ConcurrentNavigableSetNullSafe(Comparator<? super E> comparator)
    //   ConcurrentNavigableSetNullSafe(Collection<? extends E> c)
    //   ConcurrentNavigableSetNullSafe(Collection<? extends E> c, Comparator<? super E> comparator)

    // Methods
    //   Comparator<? super E> comparator()
    //   E lower(E e)
    //   E floor(E e)
    //   E ceiling(E e)
    //   E higher(E e)
    //   E pollFirst()
    //   E pollLast()
    //   Iterator<E> iterator()
    //   NavigableSet<E> descendingSet()
    //   Iterator<E> descendingIterator()
    //   NavigableSet<E> subSet(E fromElement, boolean fromInclusive, E toElement, boolean toInclusive)
    //   NavigableSet<E> headSet(E toElement, boolean inclusive)
    //   NavigableSet<E> tailSet(E fromElement, boolean inclusive)
    //   SortedSet<E> subSet(E fromElement, E toElement)
    //   SortedSet<E> headSet(E toElement)
    //   SortedSet<E> tailSet(E fromElement)
    //   E first()
    //   E last()
    //   int size()
    //   boolean isEmpty()
    //   boolean contains(Object o)
    //   boolean add(E e)
    //   boolean remove(Object o)
    //   void clear()

    /* ----------------------------------------------------------------------
     *  Basic functionality tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testAddAndContainsBasicElements() {
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        assertTrue(set.isEmpty());

        assertTrue(set.add("apple"));
        assertTrue(set.add("banana"));
        assertFalse(set.add("apple")); // duplicate

        assertEquals(2, set.size());
        assertTrue(set.contains("apple"));
        assertTrue(set.contains("banana"));
        assertFalse(set.contains("cherry"));
    }

    @Test
    public void testAddNullElementAndContains() {
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        assertTrue(set.add(null));
        assertTrue(set.contains(null));
        assertEquals(1, set.size());

        // adding another null should not increase size
        assertFalse(set.add(null));
        assertEquals(1, set.size());
    }

    @Test
    public void testIteratorIncludesNull() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.add(10);
        set.add(null);
        set.add(5);

        List<Integer> iterated = new ArrayList<>();
        for (Integer i : set) {
            iterated.add(i);
        }

        // natural order: 5,10,null (null is considered greater)
        assertThat(iterated, contains(5, 10, null));
    }

    @Test
    public void testFirstAndLastWithNull() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.add(2);
        set.add(1);
        set.add(null);

        assertEquals(Integer.valueOf(1), set.first()); // smallest non‑null
        assertNull(set.last()); // null is considered greatest
    }

    @Test
    public void testPollFirstAndPollLast() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.add(3);
        set.add(1);
        set.add(null);
        set.add(2);

        assertEquals(Integer.valueOf(1), set.pollFirst());
        assertEquals(Integer.valueOf(2), set.pollFirst());
        assertEquals(Integer.valueOf(3), set.pollFirst());
        assertNull(set.pollFirst()); // last element was null

        // after all elements removed, set is empty
        assertTrue(set.isEmpty());
    }

    @Test
    public void testLowerFloorCeilingHigher() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.add(10);
        set.add(20);
        set.add(null);
        set.add(30);

        // lower
        assertEquals(Integer.valueOf(10), set.lower(20));
        assertNull(set.lower(10)); // nothing lower than 10 (null is greater)

        // floor
        assertEquals(Integer.valueOf(20), set.floor(20));
        assertNull(set.floor(null)); // null is greatest, floor(null) is null itself

        // ceiling
        assertEquals(Integer.valueOf(20), set.ceiling(20));
        assertEquals(Integer.valueOf(null), set.ceiling(null)); // ceiling(null) returns null

        // higher
        assertEquals(Integer.valueOf(30), set.higher(20));
        assertNull(set.higher(null)); // nothing higher than null
    }

    @Test
    public void testDescendingSetOrder() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.add(1);
        set.add(2);
        set.add(3);
        set.add(null);

        NavigableSet<Integer> descending = set.descendingSet();
        Iterator<Integer> it = descending.iterator();

        // Expected descending order: null,3,2,1
        assertEquals(null, it.next());
        assertEquals(Integer.valueOf(3), it.next());
        assertEquals(Integer.valueOf(2), it.next());
        assertEquals(Integer.valueOf(1), it.next());
        assertFalse(it.hasNext());
    }

    @Test
    public void testSubSetInclusiveExclusive() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(Arrays.asList(1, 2, 3, 4, 5, null));

        NavigableSet<Integer> sub = set.subSet(2, true, 4, false); // [2,4)
        assertThat(sub, contains(2, 3));
    }

    @Test
    public void testHeadSetAndTailSet() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(Arrays.asList(1, 2, 3, 4, null));

        SortedSet<Integer> head = set.headSet(3); // exclusive
        assertThat(head, contains(1, 2));

        SortedSet<Integer> tail = set.tailSet(3); // inclusive
        assertThat(tail, contains(3, 4, null));
    }

    @Test
    public void testClearAndIsEmpty() {
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        set.add("x");
        set.add(null);
        assertFalse(set.isEmpty());

        set.clear();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    @Test
    public void testComparatorReturned() {
        Comparator<Integer> reverse = Comparator.reverseOrder();
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>(reverse);
        assertSame(reverse, set.comparator());
    }

    /* ----------------------------------------------------------------------
     *  Edge‑case & exception tests
     * ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullCollectionThrows() {
        new ConcurrentNavigableSetNullSafe<String>((Collection<String>) null);
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullCollectionAndComparatorThrows() {
        new ConcurrentNavigableSetNullSafe<String>((Collection<String>) null, Comparator.naturalOrder());
    }

    @Test
    public void testCustomComparatorHandlesNulls() {
        // Comparator that puts nulls first (opposite of the default behavior)
        Comparator<String> nullFirst = (a, b) -> {
            if (a == null && b == null) return 0;
            if (a == null) return -1;
            if (b == null) return 1;
            return a.compareTo(b);
        };

        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>(nullFirst);
        set.add("b");
        set.add(null);
        set.add("a");

        // Expected order according to nullFirst: null, a, b
        List<String> order = new ArrayList<>();
        for (String s : set) {
            order.add(s);
        }
        assertThat(order, contains(null, "a", "b"));
    }

    @Test
    public void testSubSetWithNullBoundaries() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(Arrays.asList(1, 2, null, 3));

        // Subset from null (inclusive) to null (exclusive) should be empty
        NavigableSet<Integer> empty = set.subSet(null, true, null, false);
        assertTrue(empty.isEmpty());

        // Subset from 1 (inclusive) to null (exclusive) should contain 1,2,3
        NavigableSet<Integer> upToNull = set.subSet(1, true, null, false);
        assertThat(upToNull, contains(1, 2, 3));
    }

    @Test
    public void testDescendingIteratorWithNull() {
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        set.add("a");
        set.add(null);
        set.add("b");

        Iterator<String> it = set.descendingIterator();
        assertEquals(null, it.next());
        assertEquals("b", it.next());
        assertEquals("a", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    public void testRemoveNullAndNonNull() {
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        set.add("x");
        set.add(null);
        assertTrue(set.contains(null));
        assertTrue(set.remove(null));
        assertFalse(set.contains(null));
        assertTrue(set.remove("x"));
        assertFalse(set.contains("x"));
        assertTrue(set.isEmpty());
    }

    @Test
    public void testAddAllViaCollectionConstructor() {
        List<Integer> list = Arrays.asList(5, null, 1, 3);
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>(list);
        assertEquals(4, set.size());
        assertTrue(set.contains(null));
        assertTrue(set.contains(1));
        assertTrue(set.contains(3));
        assertTrue(set.contains(5));
    }

    @Test
    public void testAddAllViaCollectionAndComparatorConstructor() {
        List<String> list = Arrays.asList("c", null, "a", "b");
        Comparator<String> reverse = Comparator.reverseOrder();
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>(list, reverse);

        // Order should be null, c, b, a (null is considered greater by wrapper, then reverse order)
        Iterator<String> it = set.iterator();
        assertEquals(null, it.next());
        assertEquals("c", it.next());
        assertEquals("b", it.next());
        assertEquals("a", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    public void testContainsWithWrongTypeReturnsFalse() {
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        set.add("hello");
        assertFalse(set.contains(123)); // different type, should be false, not throw
    }

    @Test
    public void testSizeReflectsInternalSet() {
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        assertEquals(0, set.size());
        set.add(1);
        assertEquals(1, set.size());
        set.add(null);
        assertEquals(2, set.size());
        set.remove(1);
        assertEquals(1, set.size());
        set.clear();
        assertEquals(0, set.size());
    }
}
