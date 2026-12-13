package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;

/**
 * Unit tests for {@link SealableNavigableSet}.
 *
 * The tests are organized in three parts:
 *
 * 1. **Public API extraction** – a comment block that lists every public method
 *    (including constructors) together with its signature.
 *
 * 2. **Basic functionality tests** – one test per method that verifies the
 *    normal (un‑sealed) behaviour.
 *
 * 3. **Edge‑case / exception tests** – tests that exercise sealed state,
 *    iterator‑remove, empty‑set edge cases, null handling, etc.
 *
 * All tests use only the classes and constructors that appear in the source
 * file (or in the JDK) and do not employ any mocking frameworks.
 */
public class SealableNavigableSetTest {

    /* -----------------------------------------------------------
     * 1. PUBLIC METHODS (including constructors) of SealableNavigableSet
     * ----------------------------------------------------------- */
    // Constructors
    // SealableNavigableSet(Supplier<Boolean> sealedSupplier)
    // SealableNavigableSet(Comparator<? super E> comparator, Supplier<Boolean> sealedSupplier)
    // SealableNavigableSet(Collection<? extends E> col, Supplier<Boolean> sealedSupplier)
    // SealableNavigableSet(SortedSet<E> set, Supplier<Boolean> sealedSupplier)
    // SealableNavigableSet(NavigableSet<E> set, Supplier<Boolean> sealedSupplier)

    // Immutable APIs
    // boolean equals(Object o)
    // int hashCode()
    // String toString()
    // int size()
    // boolean isEmpty()
    // boolean contains(Object o)
    // boolean containsAll(Collection<?> col)
    // Comparator<? super E> comparator()
    // E first()
    // E last()
    // Object[] toArray()
    // <T1> T1[] toArray(T1[] a)
    // E lower(E e)
    // E floor(E e)
    // E ceiling(E e)
    // E higher(E e)
    // Iterator<E> iterator()
    // Iterator<E> descendingIterator()
    // NavigableSet<E> descendingSet()
    // SortedSet<E> subSet(E fromElement, E toElement)
    // NavigableSet<E> subSet(E fromElement, boolean fromInclusive, E toElement, boolean toInclusive)
    // SortedSet<E> headSet(E toElement)
    // NavigableSet<E> headSet(E toElement, boolean inclusive)
    // SortedSet<E> tailSet(E fromElement)
    // NavigableSet<E> tailSet(E fromElement, boolean inclusive)

    // Mutable APIs
    // boolean add(E e)
    // boolean addAll(Collection<? extends E> col)
    // void clear()
    // boolean remove(Object o)
    // boolean removeAll(Collection<?> col)
    // boolean retainAll(Collection<?> col)
    // E pollFirst()
    // E pollLast()

    /* -----------------------------------------------------------
     * 2. BASIC FUNCTIONALITY TESTS (un‑sealed state)
     * ----------------------------------------------------------- */

    private Supplier<Boolean> mutableSupplier() {
        return () -> false; // always mutable
    }

    private Supplier<Boolean> sealedSupplier(AtomicBoolean flag) {
        return flag::get;
    }

    @Test
    public void testAddAndContains() {
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(mutableSupplier());
        assertTrue(set.add(10));
        assertTrue(set.contains(10));
        // duplicate add must return false (Set semantics)
        assertFalse(set.add(10));
    }

    @Test
    public void testAddAllAndSize() {
        List<Integer> src = Arrays.asList(1, 2, 3, 4);
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(src, mutableSupplier());
        assertEquals(4, set.size());
        assertTrue(set.containsAll(src));
    }

    @Test
    public void testRemoveAndClear() {
        SealableNavigableSet<String> set = new SealableNavigableSet<>(mutableSupplier());
        set.addAll(Arrays.asList("a", "b", "c"));
        assertTrue(set.remove("b"));
        assertFalse(set.contains("b"));
        assertEquals(2, set.size());

        set.clear();
        assertTrue(set.isEmpty());
    }

    @Test
    public void testPollFirstAndPollLast() {
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(mutableSupplier());
        set.addAll(Arrays.asList(5, 1, 9));
        assertEquals(Integer.valueOf(1), set.pollFirst());
        assertEquals(Integer.valueOf(9), set.pollLast());
        assertEquals(1, set.size());
        assertEquals(Integer.valueOf(5), set.first());
    }

    @Test
    public void testComparatorAndOrdering() {
        Comparator<String> rev = Comparator.reverseOrder();
        SealableNavigableSet<String> set = new SealableNavigableSet<>(rev, mutableSupplier());
        set.addAll(Arrays.asList("a", "b", "c"));
        assertEquals(rev, set.comparator());
        // because comparator is reverse, first() should be the greatest element
        assertEquals("c", set.first());
        assertEquals("a", set.last());
    }

    @Test
    public void testNavigableViews() {
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(mutableSupplier());
        set.addAll(Arrays.asList(1, 2, 3, 4, 5));

        NavigableSet<Integer> head = set.headSet(3, true);
        assertThat(head, contains(1, 2, 3));

        NavigableSet<Integer> tail = set.tailSet(3, false);
        assertThat(tail, contains(4, 5));

        NavigableSet<Integer> sub = set.subSet(2, true, 5, false);
        assertThat(sub, contains(2, 3, 4));

        NavigableSet<Integer> descending = set.descendingSet();
        assertThat(descending, contains(5, 4, 3, 2, 1));
    }

    @Test
    public void testIteratorAndRemove() {
        SealableNavigableSet<String> set = new SealableNavigableSet<>(mutableSupplier());
        set.addAll(Arrays.asList("x", "y", "z"));
        Iterator<String> it = set.iterator();
        assertTrue(it.hasNext());
        assertEquals("x", it.next());
        it.remove(); // should remove "x"
        assertFalse(set.contains("x"));
        assertEquals(2, set.size());
    }

    @Test
    public void testDescendingIterator() {
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(mutableSupplier());
        set.addAll(Arrays.asList(1, 2, 3));
        Iterator<Integer> it = set.descendingIterator();
        assertEquals(Integer.valueOf(3), it.next());
        assertEquals(Integer.valueOf(2), it.next());
        assertEquals(Integer.valueOf(1), it.next());
        assertFalse(it.hasNext());
    }

    @Test
    public void testEqualsHashCodeToString() {
        SealableNavigableSet<Integer> s1 = new SealableNavigableSet<>(mutableSupplier());
        SealableNavigableSet<Integer> s2 = new SealableNavigableSet<>(mutableSupplier());
        s1.addAll(Arrays.asList(1, 2, 3));
        s2.addAll(Arrays.asList(1, 2, 3));

        assertTrue(s1.equals(s2));
        assertEquals(s1.hashCode(), s2.hashCode());
        assertEquals("[1, 2, 3]", s1.toString());
    }

    /* -----------------------------------------------------------
     * 3. EDGE‑CASE / EXCEPTION TESTS (sealed state, iterator remove, etc.)
     * ----------------------------------------------------------- */

    @Test(expected = UnsupportedOperationException.class)
    public void testAddWhenSealedThrows() {
        AtomicBoolean sealed = new AtomicBoolean(true);
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(sealedSupplier(sealed));
        set.add(42); // should throw
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddAllWhenSealedThrows() {
        AtomicBoolean sealed = new AtomicBoolean(true);
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(sealedSupplier(sealed));
        set.addAll(Arrays.asList(1, 2));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testClearWhenSealedThrows() {
        AtomicBoolean sealed = new AtomicBoolean(true);
        SealableNavigableSet<String> set = new SealableNavigableSet<>(sealedSupplier(sealed));
        set.clear();
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveWhenSealedThrows() {
        AtomicBoolean sealed = new AtomicBoolean(true);
        SealableNavigableSet<String> set = new SealableNavigableSet<>(sealedSupplier(sealed));
        set.remove("any");
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveAllWhenSealedThrows() {
        AtomicBoolean sealed = new AtomicBoolean(true);
        SealableNavigableSet<String> set = new SealableNavigableSet<>(sealedSupplier(sealed));
        set.removeAll(Collections.singleton("x"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRetainAllWhenSealedThrows() {
        AtomicBoolean sealed = new AtomicBoolean(true);
        SealableNavigableSet<String> set = new SealableNavigableSet<>(sealedSupplier(sealed));
        set.retainAll(Collections.singleton("x"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testPollFirstWhenSealedThrows() {
        AtomicBoolean sealed = new AtomicBoolean(true);
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(sealedSupplier(sealed));
        set.pollFirst();
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testPollLastWhenSealedThrows() {
        AtomicBoolean sealed = new AtomicBoolean(true);
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(sealedSupplier(sealed));
        set.pollLast();
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testIteratorRemoveWhenSealedThrows() {
        SealableNavigableSet<Integer> mutable = new SealableNavigableSet<>(mutableSupplier());
        mutable.addAll(Arrays.asList(1, 2, 3));

        AtomicBoolean sealed = new AtomicBoolean(true);
        SealableNavigableSet<Integer> sealedSet = new SealableNavigableSet<>(mutable, sealedSupplier(sealed));

        Iterator<Integer> it = sealedSet.iterator();
        it.next(); // advance
        it.remove(); // must throw
    }

    @Test
    public void testIteratorRemoveWorksWhenUnsealedAfterBeingSealed() {
        AtomicBoolean sealed = new AtomicBoolean(true);
        SealableNavigableSet<String> set = new SealableNavigableSet<>(sealedSupplier(sealed));
        // initially sealed – cannot add
        sealed.set(false); // unseal
        set.addAll(Arrays.asList("a", "b", "c"));
        sealed.set(true); // seal again

        // iterator should still allow reading
        Iterator<String> it = set.iterator();
        assertEquals("a", it.next());
        // removal should fail because set is sealed now
        try {
            it.remove();
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    @Test
    public void testPollFirstAndPollLastOnEmptySetReturnNull() {
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(mutableSupplier());
        assertNull(set.pollFirst());
        assertNull(set.pollLast());
    }

    @Test(expected = NullPointerException.class)
    public void testAddNullElement() {
        // Underlying ConcurrentNavigableSetNullSafe does not allow nulls – same as most NavigableSets
        SealableNavigableSet<String> set = new SealableNavigableSet<>(mutableSupplier());
        set.add(null);
    }

    @Test
    public void testSubSetBoundaries() {
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(mutableSupplier());
        set.addAll(Arrays.asList(10, 20, 30, 40, 50));

        NavigableSet<Integer> sub = set.subSet(20, true, 40, false);
        assertThat(sub, contains(20, 30));
        assertTrue(sub.add(35));
        assertFalse(sub.contains(40)); // upper bound exclusive
        assertEquals(6, set.size()); // original set sees the added element
    }

    @Test
    public void testHeadSetAndTailSetInclusiveFlags() {
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(mutableSupplier());
        set.addAll(Arrays.asList(1, 2, 3, 4, 5));

        NavigableSet<Integer> headInc = set.headSet(3, true);
        assertThat(headInc, contains(1, 2, 3));

        NavigableSet<Integer> tailInc = set.tailSet(3, true);
        assertThat(tailInc, contains(3, 4, 5));
    }

    @Test
    public void testDescendingSetReflectsMutations() {
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(mutableSupplier());
        set.addAll(Arrays.asList(1, 2, 3));
        NavigableSet<Integer> desc = set.descendingSet();

        // remove via descending view
        desc.remove(3);
        assertFalse(set.contains(3));
        assertEquals(2, set.size());

        // add via descending view (allowed because set is mutable)
        desc.add(0);
        assertTrue(set.contains(0));
        assertEquals(Integer.valueOf(0), set.first());
    }

    @Test
    public void testToArrayMethods() {
        SealableNavigableSet<String> set = new SealableNavigableSet<>(mutableSupplier());
        set.addAll(Arrays.asList("x", "y", "z"));

        Object[] arr = set.toArray();
        assertArrayEquals(new Object[]{"x", "y", "z"}, arr);

        String[] typed = set.toArray(new String[0]);
        assertArrayEquals(new String[]{"x", "y", "z"}, typed);
    }
}
