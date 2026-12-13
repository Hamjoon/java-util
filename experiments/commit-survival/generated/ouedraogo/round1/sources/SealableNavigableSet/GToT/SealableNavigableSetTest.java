package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;

/**
 * Comprehensive JUnit‑4 test suite for {@link SealableNavigableSet}.
 *
 * The tests are organised in the order dictated by the task:
 *
 * 1. List of public methods (see {@link #listPublicMethods()} – this is not a test, just documentation).
 * 2. Basic functionality tests for each method when the set is *unsealed*.
 * 3. Edge‑case / exception tests that exercise the *sealed* behaviour and boundary
 *    conditions of view methods.
 * 4. A final, merged test class that can be compiled and run directly.
 *
 * No mocking frameworks are used – all objects are created via the public constructors
 * of the class under test or via standard JDK collections.
 */
public class SealableNavigableSetTest {

    /* ----------------------------------------------------------------------
     * Helper – a mutable Supplier<Boolean> that can be switched between sealed /
     * unsealed states.
     * ---------------------------------------------------------------------- */
    private static Supplier<Boolean> mutableSupplier(AtomicBoolean flag) {
        return flag::get;
    }

    /* ----------------------------------------------------------------------
     * 1. List of public methods (generated for documentation purposes only)
     * ---------------------------------------------------------------------- */
    @SuppressWarnings("unused")
    private void listPublicMethods() {
        // Constructors
        // SealableNavigableSet(Supplier<Boolean> sealedSupplier)
        // SealableNavigableSet(Comparator<? super E> comparator, Supplier<Boolean> sealedSupplier)
        // SealableNavigableSet(Collection<? extends E> col, Supplier<Boolean> sealedSupplier)
        // SealableNavigableSet(SortedSet<E> set, Supplier<Boolean> sealedSupplier)
        // SealableNavigableSet(NavigableSet<E> set, Supplier<Boolean> sealedSupplier)

        // Immutable (read‑only) APIs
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
        // NavigableSet<E> subSet(E fromElement, boolean fromInclusive,
        //                       E toElement, boolean toInclusive)
        // SortedSet<E> headSet(E toElement)
        // NavigableSet<E> headSet(E toElement, boolean inclusive)
        // SortedSet<E> tailSet(E fromElement)
        // NavigableSet<E> tailSet(E fromElement, boolean inclusive)

        // Mutable APIs (throw when sealed)
        // boolean add(E e)
        // boolean addAll(Collection<? extends E> col)
        // void clear()
        // boolean remove(Object o)
        // boolean removeAll(Collection<?> col)
        // boolean retainAll(Collection<?> col)
        // E pollFirst()
        // E pollLast()
    }

    /* ----------------------------------------------------------------------
     * 2. BASIC FUNCTIONALITY – UNSEALED
     * ---------------------------------------------------------------------- */

    @Test
    public void testAddAndContains_Unsealed() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(mutableSupplier(sealed));

        assertTrue(set.add(10));
        assertTrue(set.contains(10));
        assertEquals(1, set.size());
    }

    @Test
    public void testAddAll_Unsealed() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableNavigableSet<String> set = new SealableNavigableSet<>(mutableSupplier(sealed));

        List<String> list = Arrays.asList("a", "b", "c");
        assertTrue(set.addAll(list));
        assertTrue(set.containsAll(list));
        assertEquals(3, set.size());
    }

    @Test
    public void testRemove_Unsealed() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableNavigableSet<String> set = new SealableNavigableSet<>(mutableSupplier(sealed));
        set.addAll(Arrays.asList("x", "y", "z"));

        assertTrue(set.remove("y"));
        assertFalse(set.contains("y"));
        assertEquals(2, set.size());
    }

    @Test
    public void testClear_Unsealed() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(mutableSupplier(sealed));
        set.addAll(Arrays.asList(1, 2, 3));

        set.clear();
        assertTrue(set.isEmpty());
    }

    @Test
    public void testPollFirstAndLast_Unsealed() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(mutableSupplier(sealed));
        set.addAll(Arrays.asList(5, 1, 3));

        assertEquals(Integer.valueOf(1), set.pollFirst());
        assertEquals(Integer.valueOf(5), set.pollLast());
        assertEquals(1, set.size());
        assertTrue(set.contains(3));
    }

    @Test
    public void testIteratorAndRemove_Unsealed() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(mutableSupplier(sealed));
        set.addAll(Arrays.asList(10, 20, 30));

        Iterator<Integer> it = set.iterator();
        assertTrue(it.hasNext());
        assertEquals(Integer.valueOf(10), it.next());
        it.remove(); // should remove 10
        assertFalse(set.contains(10));
        assertEquals(2, set.size());
    }

    @Test
    public void testDescendingIterator_Unsealed() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(mutableSupplier(sealed));
        set.addAll(Arrays.asList(1, 2, 3));

        Iterator<Integer> dit = set.descendingIterator();
        List<Integer> descending = new ArrayList<>();
        while (dit.hasNext()) {
            descending.add(dit.next());
        }
        assertThat(descending, contains(3, 2, 1));
    }

    @Test
    public void testSubSet_InclusiveExclusive_Unsealed() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(mutableSupplier(sealed));
        set.addAll(Arrays.asList(1, 2, 3, 4, 5));

        NavigableSet<Integer> sub = set.subSet(2, true, 4, false); // {2,3}
        assertThat(sub, contains(2, 3));

        // Mutating the view should affect the original when unsealed
        assertTrue(sub.remove(2));
        assertFalse(set.contains(2));
    }

    @Test
    public void testHeadSetAndTailSet_Unsealed() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(mutableSupplier(sealed));
        set.addAll(Arrays.asList(10, 20, 30, 40));

        NavigableSet<Integer> head = set.headSet(30, true); // {10,20,30}
        assertThat(head, contains(10, 20, 30));

        NavigableSet<Integer> tail = set.tailSet(20, false); // {30,40}
        assertThat(tail, contains(30, 40));

        // Mutate via view
        head.add(5);
        assertTrue(set.contains(5));
    }

    @Test
    public void testDescendingSet_Unsealed() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableNavigableSet<String> set = new SealableNavigableSet<>(mutableSupplier(sealed));
        set.addAll(Arrays.asList("a", "b", "c"));

        NavigableSet<String> desc = set.descendingSet();
        assertThat(desc, contains("c", "b", "a"));
    }

    @Test
    public void testEqualsHashCodeToString_Unsealed() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableNavigableSet<Integer> set1 = new SealableNavigableSet<>(mutableSupplier(sealed));
        SealableNavigableSet<Integer> set2 = new SealableNavigableSet<>(mutableSupplier(sealed));

        set1.addAll(Arrays.asList(1, 2, 3));
        set2.addAll(Arrays.asList(1, 2, 3));

        assertEquals(set1, set2);
        assertEquals(set1.hashCode(), set2.hashCode());
        assertEquals("[1, 2, 3]", set1.toString());
    }

    /* ----------------------------------------------------------------------
     * 3. EDGE CASES & EXCEPTION SCENARIOS – SEALED
     * ---------------------------------------------------------------------- */

    @Test(expected = UnsupportedOperationException.class)
    public void testAdd_WhenSealed_Throws() {
        AtomicBoolean sealed = new AtomicBoolean(true);
        SealableNavigableSet<String> set = new SealableNavigableSet<>(mutableSupplier(sealed));
        set.add("illegal");
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddAll_WhenSealed_Throws() {
        AtomicBoolean sealed = new AtomicBoolean(true);
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(mutableSupplier(sealed));
        set.addAll(Arrays.asList(1, 2));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRemove_WhenSealed_Throws() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(mutableSupplier(sealed));
        set.add(42);
        sealed.set(true); // now sealed
        set.remove(42);
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testClear_WhenSealed_Throws() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableNavigableSet<String> set = new SealableNavigableSet<>(mutableSupplier(sealed));
        set.addAll(Arrays.asList("x", "y"));
        sealed.set(true);
        set.clear();
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testPollFirst_WhenSealed_Throws() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(mutableSupplier(sealed));
        set.addAll(Arrays.asList(1, 2));
        sealed.set(true);
        set.pollFirst();
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testIteratorRemove_WhenSealed_Throws() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(mutableSupplier(sealed));
        set.addAll(Arrays.asList(5, 6));
        Iterator<Integer> it = set.iterator();
        it.next(); // advance
        sealed.set(true); // seal before calling remove
        it.remove(); // should throw
    }

    @Test
    public void testViewModificationWhenSealed() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableNavigableSet<Integer> base = new SealableNavigableSet<>(mutableSupplier(sealed));
        base.addAll(Arrays.asList(1, 2, 3, 4, 5));

        // Obtain a view before sealing
        NavigableSet<Integer> head = base.headSet(4, true); // {1,2,3,4}
        NavigableSet<Integer> tail = base.tailSet(3, false); // {4,5}

        // Seal the underlying set
        sealed.set(true);

        // Mutating via view must still be prohibited
        try {
            head.add(0);
            fail("Expected UnsupportedOperationException from headSet.add when sealed");
        } catch (UnsupportedOperationException ignored) {}

        try {
            tail.remove(5);
            fail("Expected UnsupportedOperationException from tailSet.remove when sealed");
        } catch (UnsupportedOperationException ignored) {}

        // Read‑only operations should still work
        assertTrue(head.contains(3));
        assertTrue(tail.contains(4));
    }

    @Test
    public void testBoundaryConditions_SubSetEmptyResult() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(mutableSupplier(sealed));
        set.addAll(Arrays.asList(10, 20, 30));

        // from == to with exclusive upper bound -> empty set
        NavigableSet<Integer> empty = set.subSet(20, true, 20, false);
        assertTrue(empty.isEmpty());

        // from > to should throw IllegalArgumentException (as per NavigableSet contract)
        try {
            set.subSet(30, true, 10, true);
            fail("Expected IllegalArgumentException for invalid range");
        } catch (IllegalArgumentException ignored) {}
    }

    @Test
    public void testComparatorAndOrdering_WithCustomComparator() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        Comparator<String> reverse = Comparator.reverseOrder();
        SealableNavigableSet<String> set = new SealableNavigableSet<>(reverse, mutableSupplier(sealed));
        set.addAll(Arrays.asList("a", "b", "c"));

        assertEquals(reverse, set.comparator());
        // natural order is reversed, so first should be "c"
        assertEquals("c", set.first());
        assertEquals("a", set.last());
    }

    /* ----------------------------------------------------------------------
     * 4. MERGED TEST CLASS – all tests above are part of this file.
     * ---------------------------------------------------------------------- */
}
