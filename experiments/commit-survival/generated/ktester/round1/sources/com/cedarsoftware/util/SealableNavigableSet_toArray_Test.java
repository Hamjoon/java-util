package com.cedarsoftware.util;

import java.util.function.Supplier;
import java.util.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Field;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.CountDownLatch;
import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SealableNavigableSet_toArray_Test {

    private SealableNavigableSet<Integer> set;

    private volatile boolean sealedState = false;

    private Supplier<Boolean> sealedSupplier = () -> sealedState;

    /**
     * The underlying set that actually stores the elements.
     */
//     private NavigableSet<E> navSet;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh set for each test
        set = new SealableNavigableSet<>(sealedSupplier);
        // Populate with a mixture of values (including null) to verify that toArray
        // returns exactly what is stored.
        set.add(null);
        set.add(30);
        set.add(10);
        set.add(20);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference for GC; not strictly required but keeps the pattern consistent
        set = null;
    }

    /* Helper to replace the private delegate field 'navSet' via reflection */
    private static void injectNavSet(SealableNavigableSet<?> wrapper, NavigableSet<?> delegate) {
        try {
            Field f = SealableNavigableSet.class.getDeclaredField("navSet");
            f.setAccessible(true);
            f.set(wrapper, delegate);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Helper that throws if the set is currently sealed.
     */
    private void ensureNotSealed() {
        if (Boolean.TRUE.equals(sealedSupplier.get())) {
            throw new IllegalStateException("Set is sealed – mutation not allowed");
        }
    }

    @Test
    void toArrayReturnsAllElementsInSet() {
        Object[] array = set.toArray();
        // Expect 4 elements (null, 10, 20, 30)
        assertEquals(4, array.length, "Array length should match set size");
        // Verify that each expected element is present – order is not guaranteed for null,
        // but the underlying set preserves natural ordering for non‑null values.
        assertTrue(Arrays.stream(array).anyMatch(Objects::isNull), "Array should contain null");
        assertTrue(Arrays.asList(array).containsAll(Arrays.asList(10, 20, 30)), "Array should contain 10, 20 and 30");
    }

    @Test
    void toArrayReflectsCurrentStateWhenSealed() {
        // Seal the set – mutating operations should now throw, but reading should work.
        sealedState = true;
        // toArray must still succeed and return the current snapshot.
        Object[] array = assertDoesNotThrow(() -> set.toArray(), "toArray should not throw even when the set is sealed");
        assertEquals(4, array.length);
        assertTrue(Arrays.asList(array).containsAll(Arrays.asList(null, 10, 20, 30)));
    }

    @Test
    void modificationsToReturnedArrayDoNotAffectSet() {
        // re‑populate to ensure expected elements are present
        set.clear();
        set.add(null);
        set.add(30);
        set.add(10);
        set.add(20);
        Object[] array = set.toArray();
        // modify the snapshot
        array[0] = 9999;
        assertEquals(4, set.size(), "Set size must remain unchanged after modifying the returned array");
        assertTrue(set.contains(null));
        assertTrue(set.contains(10));
        assertTrue(set.contains(20));
        assertTrue(set.contains(30));
        assertFalse(set.contains(9999), "Modified value must not appear in the set");
    }

    /* 1. Empty Set */
    @Test
    void toArrayOnEmptySetReturnsEmptyArray() {
        // Clear the set so it is empty
        set.clear();
        Object[] array = set.toArray();
        assertNotNull(array, "Returned array must not be null");
        assertEquals(0, array.length, "Empty set should produce an empty array");
    }

    /* 2. Non‑Empty Set – Natural Ordering */
    @Test
    void toArrayNaturalOrdering() {
        NavigableSet<Integer> tree = new TreeSet<>(Arrays.asList(3, 1, 2));
        injectNavSet(set, tree);
        Object[] array = set.toArray();
        assertArrayEquals(new Object[] { 1, 2, 3 }, array, "toArray must follow the natural ordering of the underlying TreeSet");
    }

    /* 3. Non‑Empty Set – Custom Comparator */
    @Test
    void toArrayCustomComparatorReverseOrder() {
        NavigableSet<Integer> rev = new TreeSet<>(Comparator.reverseOrder());
        rev.addAll(Arrays.asList(1, 2, 3));
        injectNavSet(set, rev);
        Object[] array = set.toArray();
        assertArrayEquals(new Object[] { 3, 2, 1 }, array, "toArray must respect the custom comparator order");
    }

    /* 4. Snapshot Behaviour */
    @Test
    void toArrayProvidesSnapshotEvenAfterModification() {
        NavigableSet<Integer> base = new TreeSet<>(Arrays.asList(10, 20));
        injectNavSet(set, base);
        // capture snapshot
        Object[] snapshot = set.toArray();
        // modify underlying set after snapshot
        base.add(30);
        assertArrayEquals(new Object[] { 10, 20 }, snapshot, "Snapshot must remain unchanged after underlying set mutation");
    }

    /* 5. Underlying Set Throws RuntimeException */
    @Test
    void toArrayPropagatesRuntimeExceptionFromDelegate() {
        @SuppressWarnings("unchecked")
        NavigableSet<Integer> mock = mock(NavigableSet.class);
        when(mock.toArray()).thenThrow(new RuntimeException("boom"));
        injectNavSet(set, mock);
        RuntimeException ex = assertThrows(RuntimeException.class, set::toArray, "Exception from underlying set must be propagated");
        assertEquals("boom", ex.getMessage());
    }

    /* 6. Array Reference Independence */
    @Test
    void toArrayReturnsDistinctArrayInstances() {
        set.clear();
        set.add(1);
        set.add(2);
        Object[] first = set.toArray();
        Object[] second = set.toArray();
        assertNotSame(first, second, "Each call to toArray must return a new array instance");
        assertArrayEquals(first, second, "Contents of the two arrays must be equal");
    }

    /* 7. Returned Array Is Not Backed (already covered, but kept for completeness) */
    @Test
    void toArrayReturnedArrayIsCopyNotBacked() {
        set.clear();
        set.add(5);
        set.add(6);
        Object[] array = set.toArray();
        array[0] = 999;
        assertFalse(set.contains(999), "Modifying the returned array must not affect the set");
    }

    /* 8. Null Element Support */
    @Test
    void toArrayHandlesNullsWithNullsFirstComparator() {
        Comparator<Integer> nullsFirst = Comparator.nullsFirst(Integer::compareTo);
        NavigableSet<Integer> tree = new TreeSet<>(nullsFirst);
        tree.addAll(Arrays.asList(1, 2, null));
        injectNavSet(set, tree);
        Object[] array = set.toArray();
        assertArrayEquals(new Object[] { null, 1, 2 }, array, "Array must contain null first when using Comparator.nullsFirst");
    }

    /* 9. Large Set Size */
    @Test
    void toArrayLargeSetReturnsAllElementsInOrder() {
        NavigableSet<Integer> large = new TreeSet<>();
        for (int i = 0; i < 100; i++) {
            large.add(i);
        }
        injectNavSet(set, large);
        Object[] array = set.toArray();
        assertEquals(100, array.length, "Array length must match number of elements");
        for (int i = 0; i < 100; i++) {
            assertEquals(i, array[i], "Elements must be in natural ascending order");
        }
    }

    /* 10. Unmodifiable Underlying Set */
    @Test
    void toArrayWorksWithUnmodifiableNavigableSet() {
        NavigableSet<Integer> base = new TreeSet<>(Set.of(5, 10));
        NavigableSet<Integer> unmod = Collections.unmodifiableNavigableSet(base);
        injectNavSet(set, unmod);
        Object[] array = set.toArray();
        assertArrayEquals(new Object[] { 5, 10 }, array, "toArray must correctly read from an unmodifiable underlying set");
    }

    /* 11. Null Underlying Set */
    @Test
    void toArrayWithNullUnderlyingSetThrowsNPE() throws Exception {
        // Create a normal wrapper then set its delegate to null via reflection
        injectNavSet(set, null);
        assertThrows(NullPointerException.class, set::toArray, "Calling toArray when the delegate is null must throw NullPointerException");
    }

    /* 12. UnsupportedOperationException from delegate */
    @Test
    void toArrayPropagatesUnsupportedOperationException() {
        @SuppressWarnings("unchecked")
        NavigableSet<Integer> mock = mock(NavigableSet.class);
        when(mock.toArray()).thenThrow(new UnsupportedOperationException("not supported"));
        injectNavSet(set, mock);
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, set::toArray);
        assertEquals("not supported", ex.getMessage());
    }

    /* 13. ConcurrentModificationException during toArray */
    @Test
    void toArrayPropagatesConcurrentModificationException() throws Exception {
        // Use a real TreeSet but coordinate a concurrent modification.
        NavigableSet<Integer> concurrent = new TreeSet<>(Arrays.asList(1, 2, 3, 4, 5));
        injectNavSet(set, concurrent);
        CountDownLatch startIterating = new CountDownLatch(1);
        CountDownLatch modifyDone = new CountDownLatch(1);
        // Wrap the set's iterator to signal when iteration starts
        NavigableSet<Integer> spyingSet = new TreeSet<>(concurrent) {

            @Override
            public Iterator<Integer> iterator() {
                Iterator<Integer> it = super.iterator();
                return new Iterator<Integer>() {

                    @Override
                    public boolean hasNext() {
                        return it.hasNext();
                    }

                    @Override
                    public Integer next() {
                        // Signal that iteration has begun before returning the first element
                        startIterating.countDown();
                        try {
                            // Wait until the modifier thread has performed its change
                            modifyDone.await();
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                        }
                        return it.next();
                    }
                };
            }
        };
        injectNavSet(set, spyingSet);
        Thread modifier = new Thread(() -> {
            try {
                // Wait until iteration has started
                startIterating.await();
                // Modify the underlying set – this should cause CME in the iterator
                concurrent.add(99);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                modifyDone.countDown();
            }
        });
        modifier.start();
        // The toArray call should encounter the concurrent modification and throw CME
        assertThrows(ConcurrentModificationException.class, set::toArray, "Concurrent modification during toArray must result in CME");
        modifier.join();
    }

    /* 14. SecurityException from underlying set */
    @Test
    void toArrayPropagatesSecurityException() {
        @SuppressWarnings("unchecked")
        NavigableSet<Integer> mock = mock(NavigableSet.class);
        when(mock.toArray()).thenThrow(new SecurityException("access denied"));
        injectNavSet(set, mock);
        SecurityException ex = assertThrows(SecurityException.class, set::toArray);
        assertEquals("access denied", ex.getMessage());
    }

//     @Override
//     public int size() {
//         return navSet.size();
//     }

//     @Override
//     public boolean isEmpty() {
//         return navSet.isEmpty();
//     }

//     @Override
//     public boolean contains(Object o) {
//         return navSet.contains(o);
//     }

//     @Override
//     public Iterator<E> iterator() {
//         return navSet.iterator();
//     }

//     @Override
//     public NavigableSet<E> descendingSet() {
//         return new SealableNavigableSet<>(sealedSupplier, navSet.descendingSet());
//     }

//     @Override
//     public Iterator<E> descendingIterator() {
//         return navSet.descendingIterator();
//     }

//     @Override
//     public E lower(E e) {
//         return navSet.lower(e);
//     }

//     @Override
//     public E floor(E e) {
//         return navSet.floor(e);
//     }

//     @Override
//     public E ceiling(E e) {
//         return navSet.ceiling(e);
//     }

//     @Override
//     public E higher(E e) {
//         return navSet.higher(e);
//     }

//     @Override
//     public E pollFirst() {
//         ensureNotSealed();
//         return navSet.pollFirst();
//     }

//     @Override
//     public E pollLast() {
//         ensureNotSealed();
//         return navSet.pollLast();
//     }

//     @Override
//     public Comparator<? super E> comparator() {
//         return navSet.comparator();
//     }

//     @Override
//     public E first() {
//         return navSet.first();
//     }

//     @Override
//     public E last() {
//         return navSet.last();
//     }

//     @Override
//     public NavigableSet<E> subSet(E fromElement, boolean fromInclusive, E toElement, boolean toInclusive) {
//         return new SealableNavigableSet<>(sealedSupplier, navSet.subSet(fromElement, fromInclusive, toElement, toInclusive));
//     }

//     @Override
//     public NavigableSet<E> headSet(E toElement, boolean inclusive) {
//         return new SealableNavigableSet<>(sealedSupplier, navSet.headSet(toElement, inclusive));
//     }

//     @Override
//     public NavigableSet<E> tailSet(E fromElement, boolean inclusive) {
//         return new SealableNavigableSet<>(sealedSupplier, navSet.tailSet(fromElement, inclusive));
//     }

//     @Override
//     public SortedSet<E> subSet(E fromElement, E toElement) {
//         return subSet(fromElement, true, toElement, false);
//     }

//     @Override
//     public SortedSet<E> headSet(E toElement) {
//         return headSet(toElement, false);
//     }

//     @Override
//     public SortedSet<E> tailSet(E fromElement) {
//         return tailSet(fromElement, true);
//     }

//     @Override
//     public boolean add(E e) {
//         ensureNotSealed();
//         return navSet.add(e);
//     }

//     @Override
//     public boolean remove(Object o) {
//         ensureNotSealed();
//         return navSet.remove(o);
//     }

//     @Override
//     public boolean containsAll(Collection<?> c) {
//         return navSet.containsAll(c);
//     }

//     @Override
//     public boolean addAll(Collection<? extends E> c) {
//         ensureNotSealed();
//         return navSet.addAll(c);
//     }

//     @Override
//     public boolean retainAll(Collection<?> c) {
//         ensureNotSealed();
//         return navSet.retainAll(c);
//     }

//     @Override
//     public boolean removeAll(Collection<?> c) {
//         ensureNotSealed();
//         return navSet.removeAll(c);
//     }

//     @Override
//     public void clear() {
//         ensureNotSealed();
//         navSet.clear();
//     }

//     @Override
//     public Object[] toArray() {
//         // Delegating directly gives a snapshot; the underlying set implementations
//         // already return a new array each time.
//         return navSet.toArray();
//     }

//     @Override
//     @SuppressWarnings("unchecked")
//     public <T> T[] toArray(T[] a) {
//         return navSet.toArray(a);
//     }

//     @Override
//     public boolean equals(Object o) {
//         if (this == o)
//             return true;
//         if (o instanceof SealableNavigableSet) {
//             SealableNavigableSet<?> that = (SealableNavigableSet<?>) o;
//             return Objects.equals(this.navSet, that.navSet);
//         }
//         return navSet.equals(o);
//     }

    @Override
    public int hashCode() {
        return navSet.hashCode();
    }

    @Override
    public String toString() {
        return navSet.toString();
    }
}