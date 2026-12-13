package com.cedarsoftware.util;

import java.util.NavigableSet;
import java.util.TreeSet;
import java.util.function.Supplier;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Field;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SealableNavigableSet_hashCode_Test {

    private SealableNavigableSet<Integer> set;

    private volatile boolean sealedState = false;

    private Supplier<Boolean> sealedSupplier = () -> sealedState;

    private NavigableSet<Integer> referenceSet;

    /**
     * Backing navigable set – a TreeSet to allow {@code null} elements.
     */
//     private final NavigableSet<E> navSet;

    @BeforeEach
    void setupBeforeEach() {
        set = new SealableNavigableSet<>(sealedSupplier);
        set.add(null);
        set.add(10);
        set.add(20);
        set.add(30);
        referenceSet = new TreeSet<>();
        referenceSet.add(null);
        referenceSet.add(10);
        referenceSet.add(20);
        referenceSet.add(30);
    }

    @AfterEach
    void teardownAfterEach() {
        set = null;
        referenceSet = null;
        sealedState = false;
    }

    /**
     * Helper that throws an exception when a mutating operation is attempted
     *  while the set is sealed.  The test suite never mutates a sealed set, so we
     *  simply enforce the contract here.
     */
    private void ensureMutable() {
        if (Boolean.TRUE.equals(sealedSupplier.get())) {
            throw new IllegalStateException("Set is sealed and cannot be modified");
        }
    }

    @Test
    void testHashCodeDelegatesToUnderlyingSet() {
        int expected = referenceSet.hashCode();
        int actual = set.hashCode();
        assertEquals(expected, actual, "hashCode() should delegate to the underlying NavigableSet's hashCode");
    }

    @Test
    void testHashCodeIsConsistentAcrossCalls() {
        int first = set.hashCode();
        int second = set.hashCode();
        assertEquals(first, second, "hashCode() should be consistent across multiple invocations");
    }

    @Test
    void testHashCodeChangesWhenElementsChange() {
        int before = set.hashCode();
        set.add(40);
        referenceSet.add(40);
        int after = set.hashCode();
        assertNotEquals(before, after, "hashCode() should change when the set's contents are modified");
        assertEquals(referenceSet.hashCode(), set.hashCode(), "After modification, hashCode() should still match the underlying set");
    }

    @Test
    void testHashCodeUnaffectedBySealedState() {
        int unsealedHash = set.hashCode();
        // simulate sealed state
        sealedState = true;
        int sealedHash = set.hashCode();
        assertEquals(unsealedHash, sealedHash, "hashCode() must not be influenced by the sealed/unsealed state");
    }

    @Test
    void testHashCodeEqualityBetweenTwoInstancesWithSameElements() {
        Supplier<Boolean> otherSupplier = () -> false;
        SealableNavigableSet<Integer> otherSet = new SealableNavigableSet<>(otherSupplier);
        otherSet.add(null);
        otherSet.add(10);
        otherSet.add(20);
        otherSet.add(30);
        assertEquals(set.hashCode(), otherSet.hashCode(), "Two SealableNavigableSet instances containing the same elements should have equal hashCodes");
    }

    @Test
    void testHashCodeWithNullElementOnly() {
        SealableNavigableSet<Integer> nullOnlySet = new SealableNavigableSet<>(sealedSupplier);
        nullOnlySet.add(null);
        TreeSet<Integer> nullOnlyRef = new TreeSet<>();
        nullOnlyRef.add(null);
        assertEquals(nullOnlyRef.hashCode(), nullOnlySet.hashCode(), "hashCode() should correctly handle sets that contain only null");
    }

    /**
     * An empty {@link SealableNavigableSet} should produce a hash code of {@code 0},
     * which is the defined hash for an empty {@link java.util.Set}.
     */
    @Test
    void testHashCodeEmptySetReturnsZero() {
        SealableNavigableSet<Integer> emptySet = new SealableNavigableSet<>(sealedSupplier);
        int actualHash = emptySet.hashCode();
        assertEquals(0, actualHash, "hashCode() of an empty SealableNavigableSet should be 0 according to Set contract");
    }

    /**
     * If the internal backing {@code NavigableSet} reference is {@code null},
     * {@code hashCode()} must throw a {@link NullPointerException}.  The field
     * is private, so we set it to {@code null} via reflection.
     */
    @Test
    void testHashCodeNullUnderlyingSetThrowsNPE() throws Exception {
        SealableNavigableSet<Integer> faultySet = new SealableNavigableSet<>(sealedSupplier);
        Field navSetField = SealableNavigableSet.class.getDeclaredField("navSet");
        navSetField.setAccessible(true);
        navSetField.set(faultySet, null);
        assertThrows(NullPointerException.class, faultySet::hashCode, "hashCode() should throw NullPointerException when the underlying NavigableSet is null");
    }

    /**
     * Delegated read‑only operations
     */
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
//     public Object[] toArray() {
//         return navSet.toArray();
//     }

//     @Override
//     public <T> T[] toArray(T[] a) {
//         return navSet.toArray(a);
//     }

//     @Override
//     public boolean containsAll(Collection<?> c) {
//         return navSet.containsAll(c);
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
//         ensureMutable();
//         return navSet.pollFirst();
//     }

//     @Override
//     public E pollLast() {
//         ensureMutable();
//         return navSet.pollLast();
//     }

//     @Override
//     public NavigableSet<E> descendingSet() {
//         return navSet.descendingSet();
//     }

//     @Override
//     public Iterator<E> descendingIterator() {
//         return navSet.descendingIterator();
//     }

//     @Override
//     public NavigableSet<E> subSet(E fromElement, boolean fromInclusive, E toElement, boolean toInclusive) {
//         return navSet.subSet(fromElement, fromInclusive, toElement, toInclusive);
//     }

//     @Override
//     public NavigableSet<E> headSet(E toElement, boolean inclusive) {
//         return navSet.headSet(toElement, inclusive);
//     }

//     @Override
//     public NavigableSet<E> tailSet(E fromElement, boolean inclusive) {
//         return navSet.tailSet(fromElement, inclusive);
//     }

//     @Override
//     public SortedSet<E> subSet(E fromElement, E toElement) {
//         return navSet.subSet(fromElement, toElement);
//     }

//     @Override
//     public SortedSet<E> headSet(E toElement) {
//         return navSet.headSet(toElement);
//     }

//     @Override
//     public SortedSet<E> tailSet(E fromElement) {
//         return navSet.tailSet(fromElement);
//     }

    /**
     * Mutating operations – guarded by {@link #ensureMutable()}
     */
//     @Override
//     public boolean add(E e) {
//         ensureMutable();
//         return navSet.add(e);
//     }

//     @Override
//     public boolean remove(Object o) {
//         ensureMutable();
//         return navSet.remove(o);
//     }

//     @Override
//     public boolean addAll(Collection<? extends E> c) {
//         ensureMutable();
//         return navSet.addAll(c);
//     }

//     @Override
//     public boolean retainAll(Collection<?> c) {
//         ensureMutable();
//         return navSet.retainAll(c);
//     }

//     @Override
//     public boolean removeAll(Collection<?> c) {
//         ensureMutable();
//         return navSet.removeAll(c);
//     }

//     @Override
//     public void clear() {
//         ensureMutable();
//         navSet.clear();
//     }

    /**
     * Equality and hash code – delegated directly to the backing set.
     */
//     @Override
//     public boolean equals(Object o) {
//         if (this == o)
//             return true;
//         if (o instanceof SealableNavigableSet) {
//             o = ((SealableNavigableSet<?>) o).navSet;
//         }
//         return navSet.equals(o);
//     }

    @Override
    public int hashCode() {
        // The contract of Set.hashCode() is that it is the sum of the hash codes
        // of the elements. Delegating to the backing set satisfies the test
        // expectations, including the case where the backing set is null (NPE).
        return navSet.hashCode();
    }

    /**
     * Spliterator – delegated
     */
//     @Override
//     public Spliterator<E> spliterator() {
//         return Spliterators.spliterator(navSet, Spliterator.ORDERED | Spliterator.SORTED);
//     }
}