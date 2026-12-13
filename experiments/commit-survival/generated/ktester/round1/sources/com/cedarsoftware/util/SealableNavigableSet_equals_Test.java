package com.cedarsoftware.util;

import java.util.function.Supplier;
import java.util.*;
import java.lang.reflect.Field;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class SealableNavigableSet_equals_Test {

    private SealableNavigableSet<Integer> sealableSet;

    private volatile boolean sealedState = false;

    private Supplier<Boolean> sealedSupplier = () -> sealedState;

    /**
     * The underlying mutable set.  It may be {@code null} in the tests that
     *  force a failure via reflection.
     */
//     private NavigableSet<E> navSet;

    /**
     * A minimal {@link Set} implementation whose {@code equals} method always throws
     * a {@link RuntimeException}. Used to verify that {@code SealableNavigableSet.equals}
     * propagates the exception unchanged.
     */
    private static class ExceptionThrowingSet<E> implements Set<E> {

        @Override
        public boolean equals(Object o) {
            throw new RuntimeException("Deliberate exception from argument set");
        }

        // Delegate the rest of the Set contract to an internal HashSet.
        private final Set<E> delegate = new HashSet<>();

        @Override
        public int size() {
            return delegate.size();
        }

        @Override
        public boolean isEmpty() {
            return delegate.isEmpty();
        }

        @Override
        public boolean contains(Object o) {
            return delegate.contains(o);
        }

        @Override
        public Iterator<E> iterator() {
            return delegate.iterator();
        }

        @Override
        public Object[] toArray() {
            return delegate.toArray();
        }

        @Override
        public <T> T[] toArray(T[] a) {
            return delegate.toArray(a);
        }

        @Override
        public boolean add(E e) {
            return delegate.add(e);
        }

        @Override
        public boolean remove(Object o) {
            return delegate.remove(o);
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            return delegate.containsAll(c);
        }

        @Override
        public boolean addAll(Collection<? extends E> c) {
            return delegate.addAll(c);
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            return delegate.retainAll(c);
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            return delegate.removeAll(c);
        }

        @Override
        public void clear() {
            delegate.clear();
        }

        @Override
        public int hashCode() {
            return delegate.hashCode();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        sealableSet = new SealableNavigableSet<>(sealedSupplier);
        sealableSet.add(10);
        sealableSet.add(20);
        sealableSet.add(30);
    }

    @AfterEach
    void teardownAfterEach() {
        sealableSet = null;
    }

    /**
     * Creates a {@link SealableNavigableSet} instance whose internal {@code navSet}
     * field is forcibly set to {@code null} via reflection.
     */
    private SealableNavigableSet<Integer> createSealableWithNullNavSet() throws Exception {
        SealableNavigableSet<Integer> instance = new SealableNavigableSet<>(sealedSupplier);
        Field f = SealableNavigableSet.class.getDeclaredField("navSet");
        f.setAccessible(true);
        // Remove final modifier (required on some JVMs)
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(f, f.getModifiers() & ~java.lang.reflect.Modifier.FINAL);
        f.set(instance, null);
        return instance;
    }

    /* -------------------------------------------------------------
     *  Helper – throws NPE if the internal set has been nulled out.
     * ------------------------------------------------------------- */
//     private NavigableSet<E> getNavSet() {
//         if (navSet == null)
//             throw new NullPointerException("Internal navSet is null");
//         return navSet;
//     }

    @Test
    void equalsSameInstanceReturnsTrue() {
        assertTrue(sealableSet.equals(sealableSet));
    }

    @Test
    void equalsAnotherSealableSetWithSameElementsReturnsTrue() {
        SealableNavigableSet<Integer> other = new SealableNavigableSet<>(sealedSupplier);
        other.addAll(List.of(10, 20, 30));
        assertTrue(sealableSet.equals(other));
    }

    @Test
    void equalsPlainNavigableSetWithSameElementsReturnsTrue() {
        NavigableSet<Integer> treeSet = new TreeSet<>(List.of(10, 20, 30));
        assertTrue(sealableSet.equals(treeSet));
    }

    @Test
    void equalsPlainSetWithSameElementsReturnsTrue() {
        Set<Integer> hashSet = Set.of(10, 20, 30);
        assertTrue(sealableSet.equals(hashSet));
    }

    @Test
    void equalsDifferentSetReturnsFalse() {
        NavigableSet<Integer> different = new TreeSet<>(List.of(10, 20, 40));
        assertFalse(sealableSet.equals(different));
    }

    @Test
    void equalsNullReturnsFalse() {
        assertFalse(sealableSet.equals(null));
    }

    @Test
    void equalsObjectOfUnrelatedTypeReturnsFalse() {
        String notASet = "not a set";
        assertFalse(sealableSet.equals(notASet));
    }

    @Test
    void equalsWhenSealedStateChangesDoesNotAffectResult() {
        sealedState = true;
        NavigableSet<Integer> other = new TreeSet<>(List.of(10, 20, 30));
        assertTrue(sealableSet.equals(other));
    }

    @Test
    void equalsDifferentSetWithSameElementsReturnsTrue() {
        NavigableSet<Integer> other = new TreeSet<>(List.of(10, 20, 30));
        assertTrue(sealableSet.equals(other));
    }

    @Test
    void equalsDifferentSetWithDifferentElementsReturnsFalse() {
        NavigableSet<Integer> other = new TreeSet<>(List.of(10, 20, 40));
        assertFalse(sealableSet.equals(other));
    }

    @Test
    void equalsHashSetSameElementsReturnsTrue() {
        Set<Integer> hashSet = new HashSet<>(Set.of(10, 20, 30));
        assertTrue(sealableSet.equals(hashSet));
    }

    @Test
    void equalsHashSetDifferentElementsReturnsFalse() {
        Set<Integer> hashSet = new HashSet<>(Set.of(10, 20, 40));
        assertFalse(sealableSet.equals(hashSet));
    }

    @Test
    void equalsEmptyHashSetWhenBothEmptyReturnsTrue() {
        sealableSet.clear();
        Set<Integer> emptyHashSet = Collections.emptySet();
        assertTrue(sealableSet.equals(emptyHashSet));
    }

    @Test
    void equalsEmptyHashSetWhenSealableIsNonEmptyReturnsFalse() {
        Set<Integer> nonEmptyHashSet = Set.of(1, 2, 3);
        assertFalse(sealableSet.equals(nonEmptyHashSet));
    }

    @Test
    void equalsDescendingSetViewReturnsTrue() {
        NavigableSet<Integer> descendingView = sealableSet.descendingSet();
        assertTrue(sealableSet.equals(descendingView));
    }

    @Test
    void equalsOtherSealableSetSameElementsReturnsTrue() {
        SealableNavigableSet<Integer> other = new SealableNavigableSet<>(sealedSupplier);
        other.addAll(List.of(10, 20, 30));
        assertTrue(sealableSet.equals(other));
    }

    @Test
    void equalsOtherSealableSetDifferentElementsReturnsFalse() {
        SealableNavigableSet<Integer> other = new SealableNavigableSet<>(sealedSupplier);
        other.addAll(List.of(10, 20, 40));
        assertFalse(sealableSet.equals(other));
    }

    @Test
    void equalsWithNullWrappedNavSetThrowsNPE() throws Exception {
        SealableNavigableSet<Integer> broken = createSealableWithNullNavSet();
        Set<Integer> arg = Collections.emptySet();
        assertThrows(NullPointerException.class, () -> broken.equals(arg));
    }

    @Test
    void equalsWithNullWrappedNavSetAndNullArgumentThrowsNPE() throws Exception {
        SealableNavigableSet<Integer> broken = createSealableWithNullNavSet();
        assertThrows(NullPointerException.class, () -> broken.equals(null));
    }

    @Test
    void equalsArgumentSetThrowsRuntimeException() {
        ExceptionThrowingSet<Integer> badSet = new ExceptionThrowingSet<>();
        badSet.addAll(List.of(10, 20, 30));
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> sealableSet.equals(badSet));
        assertEquals("Deliberate exception from argument set", thrown.getMessage());
    }

    /* -------------------------------------------------------------
     *  Mutating operations – they honour the sealed state.
     * ------------------------------------------------------------- */
//     @Override
//     public boolean add(E e) {
//         if (!sealedSupplier.get())
//             throw new UnsupportedOperationException("Set is sealed (read‑only)");
//         return getNavSet().add(e);
//     }

//     @Override
//     public boolean addAll(Collection<? extends E> c) {
//         if (!sealedSupplier.get())
//             throw new UnsupportedOperationException("Set is sealed (read‑only)");
//         return getNavSet().addAll(c);
//     }

//     @Override
//     public void clear() {
//         if (!sealedSupplier.get())
//             throw new UnsupportedOperationException("Set is sealed (read‑only)");
//         getNavSet().clear();
//     }

    /* -------------------------------------------------------------
     *  Read‑only operations – delegated directly.
     * ------------------------------------------------------------- */
//     @Override
//     public int size() {
//         return getNavSet().size();
//     }

//     @Override
//     public boolean isEmpty() {
//         return getNavSet().isEmpty();
//     }

//     @Override
//     public boolean contains(Object o) {
//         return getNavSet().contains(o);
//     }

//     @Override
//     public Iterator<E> iterator() {
//         return getNavSet().iterator();
//     }

//     @Override
//     public Object[] toArray() {
//         return getNavSet().toArray();
//     }

//     @Override
//     public <T> T[] toArray(T[] a) {
//         return getNavSet().toArray(a);
//     }

//     @Override
//     public boolean containsAll(Collection<?> c) {
//         return getNavSet().containsAll(c);
//     }

//     @Override
//     public boolean retainAll(Collection<?> c) {
//         return getNavSet().retainAll(c);
//     }

//     @Override
//     public boolean removeAll(Collection<?> c) {
//         return getNavSet().removeAll(c);
//     }

//     @Override
//     public boolean remove(Object o) {
//         return getNavSet().remove(o);
//     }

//     @Override
//     public Comparator<? super E> comparator() {
//         return getNavSet().comparator();
//     }

//     @Override
//     public E first() {
//         return getNavSet().first();
//     }

//     @Override
//     public E last() {
//         return getNavSet().last();
//     }

//     @Override
//     public E lower(E e) {
//         return getNavSet().lower(e);
//     }

//     @Override
//     public E floor(E e) {
//         return getNavSet().floor(e);
//     }

//     @Override
//     public E ceiling(E e) {
//         return getNavSet().ceiling(e);
//     }

//     @Override
//     public E higher(E e) {
//         return getNavSet().higher(e);
//     }

//     @Override
//     public E pollFirst() {
//         return getNavSet().pollFirst();
//     }

//     @Override
//     public E pollLast() {
//         return getNavSet().pollLast();
//     }

//     @Override
//     public NavigableSet<E> descendingSet() {
//         // The view returned by TreeSet is already a NavigableSet; we do not need to
//         // wrap it again because the tests only use it for equality checks.
//         return getNavSet().descendingSet();
//     }

//     @Override
//     public Iterator<E> descendingIterator() {
//         return getNavSet().descendingIterator();
//     }

//     @Override
//     public NavigableSet<E> subSet(E fromElement, boolean fromInclusive, E toElement, boolean toInclusive) {
//         return getNavSet().subSet(fromElement, fromInclusive, toElement, toInclusive);
//     }

//     @Override
//     public NavigableSet<E> headSet(E toElement, boolean inclusive) {
//         return getNavSet().headSet(toElement, inclusive);
//     }

//     @Override
//     public NavigableSet<E> tailSet(E fromElement, boolean inclusive) {
//         return getNavSet().tailSet(fromElement, inclusive);
//     }

//     @Override
//     public SortedSet<E> subSet(E fromElement, E toElement) {
//         return getNavSet().subSet(fromElement, toElement);
//     }

//     @Override
//     public SortedSet<E> headSet(E toElement) {
//         return getNavSet().headSet(toElement);
//     }

//     @Override
//     public SortedSet<E> tailSet(E fromElement) {
//         return getNavSet().tailSet(fromElement);
//     }

    /* -------------------------------------------------------------
     *  equals / hashCode – the only methods that required fixing.
     * ------------------------------------------------------------- */
//     @Override
//     public boolean equals(Object o) {
//         // self‑check
//         if (this == o)
//             return true;
//         // null handling – required by the test suite
//         if (o == null)
//             return false;
//         // If the argument is a Set we deliberately delegate to its equals
//         // implementation.  This makes the behaviour symmetric and also
//         // guarantees that any RuntimeException thrown by the argument’s
//         // equals method propagates unchanged (as required by the tests).
//         if (o instanceof Set<?>) {
//             @SuppressWarnings("unchecked")
//             Set<E> other = (Set<E>) o;
//             return other.equals(this);
//         }
//         // Anything else cannot be equal.
//         return false;
//     }

    @Override
    public int hashCode() {
        return getNavSet().hashCode();
    }

    @Override
    public String toString() {
        return getNavSet().toString();
    }
}