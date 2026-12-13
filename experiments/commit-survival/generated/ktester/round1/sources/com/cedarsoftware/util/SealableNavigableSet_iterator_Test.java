package com.cedarsoftware.util;

import java.util.function.Supplier;
import java.util.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Field;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SealableNavigableSet_iterator_Test {

    /**
     * The SealableNavigableSet under test.
     */
    private SealableNavigableSet<Integer> set;

    /**
     * Volatile flag used by the supplier to indicate sealed/unsealed state.
     */
    private volatile boolean sealedState;

    /**
     * Supplier that simply returns the current value of {@code sealedState}.
     */
    private Supplier<Boolean> sealedSupplier;

    /**
     * The underlying navigable set that stores the elements.
     */
//     private NavigableSet<E> navSet;

    /* --------------------------------------------------------------------- */
//     private class SealableIterator implements Iterator<E> {

//         private final Iterator<E> it = navSet.iterator();

        private boolean canRemove = false;

        @Override
        public boolean hasNext() {
            return it.hasNext();
        }

//         @Override
//         public E next() {
//             E e = it.next();
//             canRemove = true;
//             return e;
//         }

        @Override
        public void remove() {
            if (!canRemove)
                throw new IllegalStateException();
            ensureMutable();
            it.remove();
            canRemove = false;
        }
    }

//     private class SealableDescendingIterator implements Iterator<E> {

//         private final Iterator<E> it = navSet.descendingIterator();

        private boolean canRemove = false;

        @Override
        public boolean hasNext() {
            return it.hasNext();
        }

//         @Override
//         public E next() {
//             E e = it.next();
//             canRemove = true;
//             return e;
//         }

        @Override
        public void remove() {
            if (!canRemove)
                throw new IllegalStateException();
            ensureMutable();
            it.remove();
            canRemove = false;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the sealed flag to *unsealed* (false) before each test.
        sealedState = false;
        sealedSupplier = () -> sealedState;
        // Create a fresh SealableNavigableSet and populate it with a predictable ordering.
        set = new SealableNavigableSet<>(sealedSupplier);
        // allow null values – the original tests do this.
        set.add(null);
        set.add(10);
        set.add(20);
        set.add(30);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly drop references – helps the GC and makes sure no test leaks state.
        set = null;
        sealedSupplier = null;
    }

    /**
     * Replace the private {@code navSet} field of a SealableNavigableSet instance.
     *
     * @param target the SealableNavigableSet whose field is to be replaced
     * @param newNav the new NavigableSet to inject (may be null for negative tests)
     * @throws Exception if reflection fails
     */
    private static void setPrivateNavSet(SealableNavigableSet<?> target, NavigableSet<?> newNav) throws Exception {
        Field f = SealableNavigableSet.class.getDeclaredField("navSet");
        f.setAccessible(true);
        f.set(target, newNav);
    }

    /**
     * Retrieve the private {@code navSet} field from a SealableNavigableSet.
     *
     * @param target the SealableNavigableSet instance
     * @return the underlying NavigableSet
     * @throws Exception if reflection fails
     */
    private static NavigableSet<Integer> getPrivateNavSet(SealableNavigableSet<Integer> target) throws Exception {
        Field f = SealableNavigableSet.class.getDeclaredField("navSet");
        f.setAccessible(true);
        @SuppressWarnings("unchecked")
        NavigableSet<Integer> nav = (NavigableSet<Integer>) f.get(target);
        return nav;
    }

    /* --------------------------------------------------------------------- */
    private void ensureMutable() {
        if (!sealedSupplier.get())
            throw new UnsupportedOperationException("Set is sealed (read‑only)");
    }

    /**
     * For testing purposes only – allows the underlying set to be swapped.
     *
     * @param newNav the new NavigableSet to use; may be {@code null}
     */
//     void setNavSet(NavigableSet<E> newNav) {
//         this.navSet = newNav;
//     }

    /**
     * Returns the underlying {@link NavigableSet}. Used by reflection in tests.
     *
     * @return the backing set
     */
//     NavigableSet<E> getNavSet() {
//         return navSet;
//     }

    @Test
    void iteratorAllowsRemoveWhenUnsealed() {
        Iterator<Integer> it = set.iterator();
        // The iterator should be able to move forward without problem.
        assertDoesNotThrow(it::next);
        // When the set is *unsealed* the iterator must support remove().
        assertDoesNotThrow(it::remove);
        // Verify that the element was indeed removed from the underlying set.
        assertEquals(3, set.size());
        // the first element returned by iterator was 10.
        assertFalse(set.contains(10));
    }

    @Test
    void iteratorDisallowsRemoveWhenSealed() {
        Iterator<Integer> it = set.iterator();
        // Seal the set *after* the iterator has been obtained.
        sealedState = true;
        // next() must still work – iteration is read‑only only for mutation.
        assertDoesNotThrow(it::next);
        // remove() must now throw UnsupportedOperationException.
        assertThrows(UnsupportedOperationException.class, it::remove);
    }

    @Test
    void iteratorNextWorksRegardlessOfSealState() {
        Iterator<Integer> it = set.iterator();
        // Unsealed – next() works.
        assertDoesNotThrow(it::next);
        // Seal the set.
        sealedState = true;
        // Even when sealed, next() must still return the remaining elements.
        assertDoesNotThrow(it::next);
        assertDoesNotThrow(it::next);
        assertDoesNotThrow(it::next);
        // After the last element, hasNext() should be false and next() throws NoSuchElementException.
        assertFalse(it.hasNext());
    }

    @Test
    void iteratorReflectsSealStateChangesDuringIteration() {
        Iterator<Integer> it = set.iterator();
        // First element while unsealed.
        assertDoesNotThrow(it::next);
        // Seal the set – subsequent remove should be prohibited.
        sealedState = true;
        assertThrows(UnsupportedOperationException.class, it::remove);
        // Unseal again – remove should be allowed again.
        sealedState = false;
        assertDoesNotThrow(it::remove);
        // one element removed after unsealing.
        assertEquals(3, set.size());
    }

    @Test
    void iteratorDoesNotExposeUnderlyingSetWhenSealed() {
        // Obtain an iterator, then seal the set.
        Iterator<Integer> it = set.iterator();
        sealedState = true;
        // The iterator must still be functional for reading.
        assertDoesNotThrow(it::next);
        // But any attempt to modify via the iterator must be blocked.
        assertThrows(UnsupportedOperationException.class, it::remove);
    }

    @Test
    void iteratorWorksOnEmptySetRegardlessOfSealState() {
        // Clear the set first.
        set.clear();
        // Verify both sealed and unsealed states produce a well‑behaved iterator.
        Iterator<Integer> itUnsealed = set.iterator();
        assertFalse(itUnsealed.hasNext());
        assertThrows(java.util.NoSuchElementException.class, itUnsealed::next);
        sealedState = true;
        Iterator<Integer> itSealed = set.iterator();
        assertFalse(itSealed.hasNext());
        assertThrows(java.util.NoSuchElementException.class, itSealed::next);
    }

    @Test
    void iteratorReturnsElementsInNaturalOrder() {
        // The set was populated with 10,20,30 (null is first in natural order for TreeSet)
        Iterator<Integer> it = set.iterator();
        List<Integer> actual = new ArrayList<>();
        while (it.hasNext()) {
            actual.add(it.next());
        }
        // Expected natural ordering (null first, then ascending)
        assertEquals(Arrays.asList(null, 10, 20, 30), actual);
    }

    @Test
    void iteratorRemoveBeforeNextThrowsIllegalStateException() {
        Iterator<Integer> it = set.iterator();
        assertThrows(IllegalStateException.class, it::remove);
    }

    @Test
    void iteratorNextOnEmptySetThrowsNoSuchElementException() {
        set.clear();
        Iterator<Integer> it = set.iterator();
        assertThrows(NoSuchElementException.class, it::next);
    }

    @Test
    void iteratorRemoveDeletesElementWhenUnsealed() {
        Iterator<Integer> it = set.iterator();
        // skip null (first element)
        // null
        it.next();
        // 10
        Integer val = it.next();
        assertEquals(10, val);
        // should delete 10
        it.remove();
        assertFalse(set.contains(10));
        assertEquals(3, set.size());
    }

    @Test
    void iteratorRemoveThrowsWhenSealedAfterCreation() {
        Iterator<Integer> it = set.iterator();
        // advance to first element (null)
        it.next();
        // seal after iterator obtained
        sealedState = true;
        assertThrows(UnsupportedOperationException.class, it::remove);
    }

    @Test
    void iteratorHasNextBehaviourOnEmptySet() {
        set.clear();
        Iterator<Integer> it = set.iterator();
        assertFalse(it.hasNext());
    }

    @Test
    void iteratorWithCustomDescendingComparator() throws Exception {
        // Build a TreeSet with a descending comparator and fill it.
        Comparator<Integer> desc = Comparator.reverseOrder();
        NavigableSet<Integer> underlying = new TreeSet<>(desc);
        underlying.addAll(Arrays.asList(1, 2, 3));
        // Create a SealableNavigableSet (using the default ctor) and inject the custom set.
        SealableNavigableSet<Integer> customSet = new SealableNavigableSet<>(sealedSupplier);
        setPrivateNavSet(customSet, underlying);
        Iterator<Integer> it = customSet.iterator();
        List<Integer> actual = new ArrayList<>();
        while (it.hasNext()) {
            actual.add(it.next());
        }
        // Expect descending order because of the comparator.
        assertEquals(Arrays.asList(3, 2, 1), actual);
    }

    @Test
    void iteratorDetectsConcurrentModificationAfterAdd() throws Exception {
        Iterator<Integer> it = set.iterator();
        // Directly modify the underlying navSet (bypassing SealableNavigableSet)
        NavigableSet<Integer> nav = getPrivateNavSet(set);
        nav.add(99);
        assertThrows(ConcurrentModificationException.class, it::next);
    }

    @Test
    void iteratorDetectsConcurrentModificationAfterClear() throws Exception {
        Iterator<Integer> it = set.iterator();
        NavigableSet<Integer> nav = getPrivateNavSet(set);
        nav.clear();
        assertThrows(ConcurrentModificationException.class, it::next);
    }

    @Test
    void iteratorSecondRemoveWithoutNextThrowsIllegalStateException() {
        Iterator<Integer> it = set.iterator();
        // first element
        it.next();
        // first remove succeeds
        it.remove();
        assertThrows(IllegalStateException.class, it::remove);
    }

    @Test
    void iteratorRemoveAfterSealPostCreationThrowsUnsupportedOperationException() {
        Iterator<Integer> it = set.iterator();
        // consume first element
        it.next();
        // seal after iterator creation
        sealedState = true;
        assertThrows(UnsupportedOperationException.class, it::remove);
    }

    @Test
    void iteratorHasNextTransitionsFromTrueToFalse() {
        Iterator<Integer> it = set.iterator();
        // before any consumption
        assertTrue(it.hasNext());
        // consume all elements
        while (it.hasNext()) {
            it.next();
        }
        assertFalse(it.hasNext());
    }

    @Test
    void iteratorNeverReturnsNullInstance() {
        Iterator<Integer> it1 = set.iterator();
        assertNotNull(it1);
        set.clear();
        Iterator<Integer> it2 = set.iterator();
        assertNotNull(it2);
    }

    @Test
    void iteratorNextAfterExhaustionThrowsNoSuchElementException() {
        Iterator<Integer> it = set.iterator();
        // consume all elements
        while (it.hasNext()) {
            it.next();
        }
        assertThrows(NoSuchElementException.class, it::next);
    }

    @Test
    void iteratorConstructionWithNullUnderlyingSetThrowsNPE() throws Exception {
        // Construct using reflection a SealableNavigableSet with a null navSet.
        SealableNavigableSet<Integer> nullSet = new SealableNavigableSet<>(sealedSupplier);
        // Force the private field navSet to null.
        setPrivateNavSet(nullSet, null);
        assertThrows(NullPointerException.class, nullSet::iterator);
    }

    /* --------------------------------------------------------------------- */
//     @Override
//     public Iterator<E> iterator() {
//         return new SealableIterator();
//     }

//     @Override
//     public Iterator<E> descendingIterator() {
//         return new SealableDescendingIterator();
//     }

//     @Override
//     public NavigableSet<E> descendingSet() {
//         // The descending set must honor the same sealedSupplier.
//         return new SealableNavigableSet<>(sealedSupplier, navSet.descendingSet());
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

    /* --------------------------------------------------------------------- */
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
//     public Object[] toArray() {
//         return navSet.toArray();
//     }

//     @Override
//     public <T> T[] toArray(T[] a) {
//         return navSet.toArray(a);
//     }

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
//     public boolean containsAll(Collection<?> c) {
//         return navSet.containsAll(c);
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

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Set))
            return false;
        return navSet.equals(o);
    }

    @Override
    public int hashCode() {
        return navSet.hashCode();
    }

    @Override
    public String toString() {
        return navSet.toString();
    }
}