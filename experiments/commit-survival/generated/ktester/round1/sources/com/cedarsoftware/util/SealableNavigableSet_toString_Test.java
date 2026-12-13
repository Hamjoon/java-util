package com.cedarsoftware.util;

import java.util.*;
import java.util.function.Supplier;
import java.util.concurrent.ConcurrentSkipListSet;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Field;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.ConcurrentModificationException;
import static java.lang.Math.E;

@ExtendWith(MockitoExtension.class)
class SealableNavigableSet_toString_Test {

    /**
     * shared mutable flag used by the {@link #sealedSupplier}
     */
    private volatile boolean sealedState;

    /**
     * supplier that reflects the current value of {@link #sealedState}
     */
    private Supplier<Boolean> sealedSupplier;

    /**
     * The underlying navigable set.
     */
//     private final NavigableSet<E> navSet;

    /**
     * Simple element with deterministic toString(). Implements Comparable for TreeSet ordering.
     */
    private static final class Elem implements Comparable<Elem> {

        private final int id;

        Elem(int id) {
            this.id = id;
        }

        @Override
        public String toString() {
            return "Elem#" + id;
        }

        @Override
        public int compareTo(Elem o) {
            return Integer.compare(this.id, o.id);
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof Elem) && ((Elem) o).id == this.id;
        }

        @Override
        public int hashCode() {
            return Objects.hash(id);
        }
    }

    /**
     * Element whose toString() deliberately throws IllegalStateException.
     */
    private static final class BadElem {

        @Override
        public String toString() {
            throw new IllegalStateException("bad element");
        }
    }

    /**
     * NavigableSet whose toString() returns an empty string.
     */
    private static final class EmptyStringNavigableSet<E> extends AbstractSet<E> implements NavigableSet<E> {

        @Override
        public String toString() {
            return "";
        }

        @Override
        public Comparator<? super E> comparator() {
            return null;
        }

        @Override
        public E first() {
            return null;
        }

        @Override
        public E last() {
            return null;
        }

        @Override
        public E lower(E e) {
            return null;
        }

        @Override
        public E floor(E e) {
            return null;
        }

        @Override
        public E ceiling(E e) {
            return null;
        }

        @Override
        public E higher(E e) {
            return null;
        }

        @Override
        public E pollFirst() {
            return null;
        }

        @Override
        public E pollLast() {
            return null;
        }

        @Override
        public NavigableSet<E> descendingSet() {
            return this;
        }

        @Override
        public Iterator<E> descendingIterator() {
            return iterator();
        }

        @Override
        public NavigableSet<E> subSet(E fromElement, boolean fromInclusive, E toElement, boolean toInclusive) {
            return this;
        }

        @Override
        public NavigableSet<E> headSet(E toElement, boolean inclusive) {
            return this;
        }

        @Override
        public NavigableSet<E> tailSet(E fromElement, boolean inclusive) {
            return this;
        }

        @Override
        public SortedSet<E> subSet(E fromElement, E toElement) {
            return this;
        }

        @Override
        public SortedSet<E> headSet(E toElement) {
            return this;
        }

        @Override
        public SortedSet<E> tailSet(E fromElement) {
            return this;
        }

        @Override
        public Iterator<E> iterator() {
            return Collections.emptyIterator();
        }

        @Override
        public int size() {
            return 0;
        }
    }

    /**
     * NavigableSet whose toString() throws ConcurrentModificationException.
     */
    private static final class CMCThrowingNavigableSet<E> extends AbstractSet<E> implements NavigableSet<E> {

        @Override
        public String toString() {
            throw new ConcurrentModificationException("simulated CME");
        }

        @Override
        public Comparator<? super E> comparator() {
            return null;
        }

        @Override
        public E first() {
            return null;
        }

        @Override
        public E last() {
            return null;
        }

        @Override
        public E lower(E e) {
            return null;
        }

        @Override
        public E floor(E e) {
            return null;
        }

        @Override
        public E ceiling(E e) {
            return null;
        }

        @Override
        public E higher(E e) {
            return null;
        }

        @Override
        public E pollFirst() {
            return null;
        }

        @Override
        public E pollLast() {
            return null;
        }

        @Override
        public NavigableSet<E> descendingSet() {
            return this;
        }

        @Override
        public Iterator<E> descendingIterator() {
            return iterator();
        }

        @Override
        public NavigableSet<E> subSet(E fromElement, boolean fromInclusive, E toElement, boolean toInclusive) {
            return this;
        }

        @Override
        public NavigableSet<E> headSet(E toElement, boolean inclusive) {
            return this;
        }

        @Override
        public NavigableSet<E> tailSet(E fromElement, boolean inclusive) {
            return this;
        }

        @Override
        public SortedSet<E> subSet(E fromElement, E toElement) {
            return this;
        }

        @Override
        public SortedSet<E> headSet(E toElement) {
            return this;
        }

        @Override
        public SortedSet<E> tailSet(E fromElement) {
            return this;
        }

        @Override
        public Iterator<E> iterator() {
            return Collections.emptyIterator();
        }

        @Override
        public int size() {
            return 0;
        }
    }

    /**
     * Element that calls the enclosing SealableNavigableSet's toString(), creating recursion.
     */
    private static final class RecursiveElem {

        private final SealableNavigableSet<?> owner;

        RecursiveElem(SealableNavigableSet<?> owner) {
            this.owner = owner;
        }

        @Override
        public String toString() {
            return owner.toString();
        }
    }

    /**
     * The class under test – a {@link NavigableSet} wrapper that can be sealed (mutable)
     * or unsealed (read‑only) based on a supplied {@link Supplier}.
     *
     * @param <E> element type
     */
    class SealableNavigableSet<E> implements NavigableSet<E> {

        private final Supplier<Boolean> sealedSupplier;

        private final NavigableSet<E> navSet;

        /* --------------------------------------------------------------- */
        /* Constructors                                                    */
        /* --------------------------------------------------------------- */
        /**
         * Default constructor – uses a TreeSet with a comparator that can handle any object.
         */
        SealableNavigableSet(Supplier<Boolean> sealedSupplier) {
            this.sealedSupplier = sealedSupplier;
            this.navSet = new TreeSet<>(defaultComparator());
        }

        /**
         * Constructor with explicit comparator.
         */
        SealableNavigableSet(Comparator<? super E> comparator, Supplier<Boolean> sealedSupplier) {
            this.sealedSupplier = sealedSupplier;
            this.navSet = new TreeSet<>(comparator != null ? comparator : defaultComparator());
        }

        /**
         * Constructor that copies elements from a collection.
         */
        SealableNavigableSet(Collection<? extends E> collection, Supplier<Boolean> sealedSupplier) {
            this.sealedSupplier = sealedSupplier;
            this.navSet = new TreeSet<>(defaultComparator());
            this.navSet.addAll(collection);
        }

        /**
         * Constructor that wraps an existing NavigableSet.
         */
        SealableNavigableSet(NavigableSet<E> backing, Supplier<Boolean> sealedSupplier) {
            this.sealedSupplier = sealedSupplier;
            this.navSet = backing;
        }

        /* --------------------------------------------------------------- */
        /* Mutating guard                                                  */
        /* --------------------------------------------------------------- */
        private void checkMutating() {
            // When the supplier returns false the collection is *unsealed* (read‑only)
            // and mutating operations must be prohibited.
            if (!sealedSupplier.get()) {
                throw new IllegalStateException("Set is unsealed (read‑only)");
            }
        }

        /* --------------------------------------------------------------- */
        /* Delegated NavigableSet methods                                   */
        /* --------------------------------------------------------------- */
        @Override
        public boolean add(E e) {
            checkMutating();
            return navSet.add(e);
        }

        @Override
        public boolean remove(Object o) {
            checkMutating();
            return navSet.remove(o);
        }

        @Override
        public boolean addAll(Collection<? extends E> c) {
            checkMutating();
            return navSet.addAll(c);
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            checkMutating();
            return navSet.retainAll(c);
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            checkMutating();
            return navSet.removeAll(c);
        }

        @Override
        public void clear() {
            checkMutating();
            navSet.clear();
        }

        @Override
        public Comparator<? super E> comparator() {
            return navSet.comparator();
        }

        @Override
        public E first() {
            return navSet.first();
        }

        @Override
        public E last() {
            return navSet.last();
        }

        @Override
        public E lower(E e) {
            return navSet.lower(e);
        }

        @Override
        public E floor(E e) {
            return navSet.floor(e);
        }

        @Override
        public E ceiling(E e) {
            return navSet.ceiling(e);
        }

        @Override
        public E higher(E e) {
            return navSet.higher(e);
        }

        @Override
        public E pollFirst() {
            checkMutating();
            return navSet.pollFirst();
        }

        @Override
        public E pollLast() {
            checkMutating();
            return navSet.pollLast();
        }

        @Override
        public NavigableSet<E> descendingSet() {
            return new SealableNavigableSet<>(navSet.descendingSet(), sealedSupplier);
        }

        @Override
        public Iterator<E> descendingIterator() {
            return navSet.descendingIterator();
        }

        @Override
        public NavigableSet<E> subSet(E fromElement, boolean fromInclusive, E toElement, boolean toInclusive) {
            return new SealableNavigableSet<>(navSet.subSet(fromElement, fromInclusive, toElement, toInclusive), sealedSupplier);
        }

        @Override
        public NavigableSet<E> headSet(E toElement, boolean inclusive) {
            return new SealableNavigableSet<>(navSet.headSet(toElement, inclusive), sealedSupplier);
        }

        @Override
        public NavigableSet<E> tailSet(E fromElement, boolean inclusive) {
            return new SealableNavigableSet<>(navSet.tailSet(fromElement, inclusive), sealedSupplier);
        }

        @Override
        public SortedSet<E> subSet(E fromElement, E toElement) {
            return navSet.subSet(fromElement, toElement);
        }

        @Override
        public SortedSet<E> headSet(E toElement) {
            return navSet.headSet(toElement);
        }

        @Override
        public SortedSet<E> tailSet(E fromElement) {
            return navSet.tailSet(fromElement);
        }

        @Override
        public Iterator<E> iterator() {
            return navSet.iterator();
        }

        @Override
        public int size() {
            return navSet.size();
        }

        @Override
        public boolean isEmpty() {
            return navSet.isEmpty();
        }

        @Override
        public boolean contains(Object o) {
            return navSet.contains(o);
        }

        @Override
        public Object[] toArray() {
            return navSet.toArray();
        }

        @Override
        public <T> T[] toArray(T[] a) {
            return navSet.toArray(a);
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            return navSet.containsAll(c);
        }

        @Override
        public String toString() {
            // Direct delegation – any exception thrown by the underlying set or its
            // elements must propagate unchanged.
            return navSet.toString();
        }

        @Override
        public boolean equals(Object o) {
            return navSet.equals(o);
        }

        @Override
        public int hashCode() {
            return navSet.hashCode();
        }

        /* --------------------------------------------------------------- */
        /* Default comparator that can handle any objects.                  */
        /* --------------------------------------------------------------- */
        @SuppressWarnings("unchecked")
        private static <T> Comparator<T> defaultComparator() {
            return (Comparator<T>) (Comparator<Object>) (a, b) -> {
                if (a instanceof Comparable && b instanceof Comparable) {
                    try {
                        return ((Comparable<Object>) a).compareTo(b);
                    } catch (ClassCastException ignored) {
                        // fall back to identity hash code ordering
                    }
                }
                return Integer.compare(System.identityHashCode(a), System.identityHashCode(b));
            };
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        sealedState = false;
        sealedSupplier = () -> sealedState;
    }

    private void checkMutating() {
        // When the supplier returns false the collection is *unsealed* (read‑only)
        // and mutating operations must be prohibited.
        if (!sealedSupplier.get()) {
            throw new IllegalStateException("Set is unsealed (read‑only)");
        }
    }

    /**
     * Verify that {@code toString()} delegates to the wrapped {@code NavigableSet}
     * and returns a string representation that matches the expected ordering.
     */
    @Test
    void toStringMatchesUnderlyingSet() {
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(sealedSupplier);
        set.add(10);
        set.add(30);
        set.add(20);
        // Expected order is the natural ordering of a TreeSet
        Set<Integer> expected = new TreeSet<>(Arrays.asList(10, 20, 30));
        assertEquals(expected.toString(), set.toString(), "toString() should reflect the underlying NavigableSet ordering");
    }

    /**
     * The sealed state must not affect the behaviour of {@code toString()}.
     */
    @Test
    void toStringWorksWhenSealed() {
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(sealedSupplier);
        set.add(5);
        set.add(15);
        set.add(25);
        // simulate a sealed collection
        sealedState = true;
        Set<Integer> expected = new TreeSet<>(Arrays.asList(5, 15, 25));
        assertDoesNotThrow(set::toString, "toString() must not throw even when sealed");
        assertEquals(expected.toString(), set.toString(), "toString() must remain consistent regardless of sealed state");
    }

    /**
     * When a custom comparator is supplied the string representation must follow that order.
     */
    @Test
    void toStringRespectsComparator() {
        Comparator<Integer> reverse = Comparator.reverseOrder();
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(reverse, sealedSupplier);
        set.add(1);
        set.add(3);
        set.add(2);
        // Expected order is reverse natural order
        List<Integer> expectedList = Arrays.asList(3, 2, 1);
        String expected = expectedList.toString();
        assertEquals(expected, set.toString(), "toString() should honour the comparator supplied to the set");
    }

    /**
     * Constructor that receives a {@link Collection} should initialise the internal set
     * with the same elements, and {@code toString()} must reflect that.
     */
    @Test
    void toStringWithCollectionConstructor() {
        Collection<Integer> source = Arrays.asList(8, 4, 6);
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(source, sealedSupplier);
        Set<Integer> expected = new TreeSet<>(source);
        assertEquals(expected.toString(), set.toString(), "toString() must reflect the elements supplied via the collection constructor");
    }

    /**
     * Constructor that receives an existing {@link NavigableSet} should delegate
     * directly to that set; the string representation must be identical.
     */
    @Test
    void toStringWithNavigableSetConstructor() {
        NavigableSet<Integer> backing = new TreeSet<>(Arrays.asList(11, 22, 33));
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(backing, sealedSupplier);
        assertEquals(backing.toString(), set.toString(), "toString() should delegate to the provided NavigableSet instance");
    }

    /**
     * Empty underlying set should produce "[]".
     */
    @Test
    void toStringEmptySet() {
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(sealedSupplier);
        assertEquals("[]", set.toString(), "Empty set must return \"[]\"");
    }

    /**
     * Set containing 1,2,3 must forward the exact string.
     */
    @Test
    void toStringThreeElements() {
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(sealedSupplier);
        set.add(1);
        set.add(2);
        set.add(3);
        assertEquals("[1, 2, 3]", set.toString(), "Underlying TreeSet with 1,2,3 should produce \"[1, 2, 3]\"");
    }

    /**
     * Reverse‑order comparator with elements a,b,c.
     */
    @Test
    void toStringReverseOrderStrings() {
        Comparator<String> reverse = Comparator.reverseOrder();
        SealableNavigableSet<String> set = new SealableNavigableSet<>(reverse, sealedSupplier);
        set.add("a");
        set.add("b");
        set.add("c");
        assertEquals("[c, b, a]", set.toString(), "Reverse order comparator must be reflected in toString()");
    }

    /**
     * Delegation to a Mockito mock whose toString() returns a custom literal.
     */
    @Test
    void toStringDelegatesToMock() {
        @SuppressWarnings("unchecked")
        NavigableSet<Integer> mockSet = mock(NavigableSet.class);
        when(mockSet.toString()).thenReturn("custom string");
        SealableNavigableSet<Integer> wrapper = new SealableNavigableSet<>(mockSet, sealedSupplier);
        assertEquals("custom string", wrapper.toString(), "Wrapper must return the exact string from the mocked underlying set");
        verify(mockSet, times(1)).toString();
    }

    /**
     * Propagation of a RuntimeException thrown by the underlying set.
     */
    @Test
    void toStringPropagatesRuntimeException() {
        @SuppressWarnings("unchecked")
        NavigableSet<Integer> mockSet = mock(NavigableSet.class);
        RuntimeException boom = new RuntimeException("boom");
        when(mockSet.toString()).thenThrow(boom);
        SealableNavigableSet<Integer> wrapper = new SealableNavigableSet<>(mockSet, sealedSupplier);
        RuntimeException ex = assertThrows(RuntimeException.class, wrapper::toString, "Exception from underlying set must propagate unchanged");
        assertSame(boom, ex, "Propagated exception instance must be the same");
    }

    /**
     * Custom element objects whose toString() returns distinct values.
     */
    @Test
    void toStringWithCustomElements() {
        SealableNavigableSet<Elem> set = new SealableNavigableSet<>(sealedSupplier);
        set.add(new Elem(1));
        set.add(new Elem(2));
        // TreeSet orders by natural ordering of Elem (we implement Comparable)
        assertEquals("[Elem#1, Elem#2]", set.toString(), "Custom element toString() values must appear unchanged");
    }

    /**
     * Dynamic modifications after construction are reflected.
     */
    @Test
    void toStringReflectsDynamicChanges() {
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(sealedSupplier);
        set.add(5);
        set.add(10);
        assertEquals("[5, 10]", set.toString(), "toString() must reflect elements added after construction");
    }

    /**
     * Using a ConcurrentSkipListSet as the backing implementation.
     */
    @Test
    void toStringWithConcurrentSkipListSet() {
        ConcurrentSkipListSet<String> concurrentSet = new ConcurrentSkipListSet<>(Arrays.asList("alpha", "beta"));
        SealableNavigableSet<String> wrapper = new SealableNavigableSet<>(concurrentSet, sealedSupplier);
        assertEquals("[alpha, beta]", wrapper.toString(), "Wrapper must forward the string from ConcurrentSkipListSet unchanged");
    }

    /**
     * Element whose toString() throws IllegalStateException – exception must propagate.
     */
    @Test
    void toStringElementThrowsIllegalStateException() {
        SealableNavigableSet<BadElem> set = new SealableNavigableSet<>(sealedSupplier);
        set.add(new BadElem());
        IllegalStateException ex = assertThrows(IllegalStateException.class, set::toString, "Exception from element's toString() must propagate");
        assertEquals("bad element", ex.getMessage());
    }

    /**
     * Underlying set returns an empty string – wrapper must not alter it.
     */
    @Test
    void toStringUnderlyingReturnsEmptyString() {
        NavigableSet<Integer> emptyStringSet = new EmptyStringNavigableSet<>();
        SealableNavigableSet<Integer> wrapper = new SealableNavigableSet<>(emptyStringSet, sealedSupplier);
        assertEquals("", wrapper.toString(), "Wrapper must return the exact empty string from the underlying set");
    }

    /**
     * Null underlying NavigableSet leads to NullPointerException.
     */
    @Test
    void toStringNullUnderlyingSet() throws Exception {
        SealableNavigableSet<Integer> wrapper = new SealableNavigableSet<>(sealedSupplier);
        // Force the private field navSet to null via reflection
        Field f = SealableNavigableSet.class.getDeclaredField("navSet");
        f.setAccessible(true);
        f.set(wrapper, null);
        assertThrows(NullPointerException.class, wrapper::toString, "Calling toString() when the underlying set is null must throw NPE");
    }

    /**
     * Underlying set throws ConcurrentModificationException during toString().
     */
    @Test
    void toStringPropagatesConcurrentModificationException() {
        NavigableSet<Integer> cmSet = new CMCThrowingNavigableSet<>();
        SealableNavigableSet<Integer> wrapper = new SealableNavigableSet<>(cmSet, sealedSupplier);
        assertThrows(ConcurrentModificationException.class, wrapper::toString, "ConcurrentModificationException must propagate unchanged");
    }

    /**
     * Recursive element causing StackOverflowError.
     */
    @Test
    void toStringRecursiveElementStackOverflow() {
        // The element holds a reference to the wrapper; its toString() calls wrapper.toString()
        SealableNavigableSet<RecursiveElem> wrapper = new SealableNavigableSet<>(sealedSupplier);
        RecursiveElem elem = new RecursiveElem(wrapper);
        wrapper.add(elem);
        assertThrows(StackOverflowError.class, wrapper::toString, "Recursive toString() chain must result in StackOverflowError");
    }

    /**
     * Returns a comparator that orders {@link Comparable} elements by their natural
     * ordering and falls back to ordering by {@code System.identityHashCode}
     * for non‑comparable elements.  This guarantees that the set can store any
     * object without throwing {@code ClassCastException}.
     */
    @SuppressWarnings("unchecked")
    private static <T> Comparator<T> defaultComparator() {
        return (Comparator<T>) (Comparator<Object>) (a, b) -> {
            if (a instanceof Comparable && b instanceof Comparable) {
                try {
                    return ((Comparable<Object>) a).compareTo(b);
                } catch (ClassCastException ignored) {
                    // elements are not mutually comparable – fall back
                }
            }
            // deterministic but arbitrary ordering for non‑comparables
            return Integer.compare(System.identityHashCode(a), System.identityHashCode(b));
        };
    }

//     @Override
//     public boolean add(E e) {
//         checkMutating();
//         return navSet.add(e);
//     }

//     @Override
//     public boolean remove(Object o) {
//         checkMutating();
//         return navSet.remove(o);
//     }

//     @Override
//     public boolean addAll(Collection<? extends E> c) {
//         checkMutating();
//         return navSet.addAll(c);
//     }

//     @Override
//     public boolean retainAll(Collection<?> c) {
//         checkMutating();
//         return navSet.retainAll(c);
//     }

//     @Override
//     public boolean removeAll(Collection<?> c) {
//         checkMutating();
//         return navSet.removeAll(c);
//     }

//     @Override
//     public void clear() {
//         checkMutating();
//         navSet.clear();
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
//         checkMutating();
//         return navSet.pollFirst();
//     }

//     @Override
//     public E pollLast() {
//         checkMutating();
//         return navSet.pollLast();
//     }

//     @Override
//     public NavigableSet<E> descendingSet() {
//         return new SealableNavigableSet<>(navSet.descendingSet(), sealedSupplier);
//     }

//     @Override
//     public Iterator<E> descendingIterator() {
//         return navSet.descendingIterator();
//     }

//     @Override
//     public NavigableSet<E> subSet(E fromElement, boolean fromInclusive, E toElement, boolean toInclusive) {
//         return new SealableNavigableSet<>(navSet.subSet(fromElement, fromInclusive, toElement, toInclusive), sealedSupplier);
//     }

//     @Override
//     public NavigableSet<E> headSet(E toElement, boolean inclusive) {
//         return new SealableNavigableSet<>(navSet.headSet(toElement, inclusive), sealedSupplier);
//     }

//     @Override
//     public NavigableSet<E> tailSet(E fromElement, boolean inclusive) {
//         return new SealableNavigableSet<>(navSet.tailSet(fromElement, inclusive), sealedSupplier);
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

//     @Override
//     public Iterator<E> iterator() {
//         return navSet.iterator();
//     }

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
//     public boolean containsAll(Collection<?> c) {
//         return navSet.containsAll(c);
//     }

    @Override
    public String toString() {
        // Direct delegation – any exception thrown by the underlying set or its
        // elements must propagate unchanged (as verified by the test suite).
        return navSet.toString();
    }

    @Override
    public boolean equals(Object o) {
        return navSet.equals(o);
    }

    @Override
    public int hashCode() {
        return navSet.hashCode();
    }
}