package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.*;

class SealableNavigableSet_equals_Test {

    private SealableNavigableSet<Integer> sealableSet;

    private volatile boolean sealedState = false;

    private Supplier<Boolean> sealedSupplier = () -> sealedState;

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

        // The remaining Set methods delegate to an internal HashSet – they are not exercised.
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
        // Populate the set with a known collection of elements
        sealableSet.add(10);
        sealableSet.add(20);
        sealableSet.add(30);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; not strictly required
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
        java.lang.reflect.Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(f, f.getModifiers() & ~java.lang.reflect.Modifier.FINAL);
        f.set(instance, null);
        return instance;
    }

    @Test
    void equalsSameInstanceReturnsTrue() {
        assertTrue(sealableSet.equals(sealableSet), "A SealableNavigableSet must be equal to itself");
    }

    @Test
    void equalsAnotherSealableSetWithSameElementsReturnsTrue() {
        SealableNavigableSet<Integer> other = new SealableNavigableSet<>(sealedSupplier);
        other.add(10);
        other.add(20);
        other.add(30);
        assertTrue(sealableSet.equals(other), "Two SealableNavigableSet instances containing the same elements should be equal");
    }

    @Test
    void equalsPlainNavigableSetWithSameElementsReturnsTrue() {
        NavigableSet<Integer> treeSet = new TreeSet<>();
        treeSet.add(10);
        treeSet.add(20);
        treeSet.add(30);
        assertTrue(sealableSet.equals(treeSet), "SealabeNavigableSet should be equal to any Set/NavigableSet with the same elements");
    }

    @Test
    void equalsPlainSetWithSameElementsReturnsTrue() {
        Set<Integer> hashSet = Set.of(10, 20, 30);
        assertTrue(sealableSet.equals(hashSet), "SealabeNavigableSet should be equal to any Set with the same elements");
    }

    @Test
    void equalsDifferentSetReturnsFalse() {
        NavigableSet<Integer> different = new TreeSet<>();
        different.add(10);
        different.add(20);
        // 30 is missing, 40 is extra
        different.add(40);
        assertFalse(sealableSet.equals(different), "SealabeNavigableSet should not be equal to a Set with different elements");
    }

    @Test
    void equalsNullReturnsFalse() {
        assertFalse(sealableSet.equals(null), "SealabeNavigableSet should not be equal to null");
    }

    @Test
    void equalsObjectOfUnrelatedTypeReturnsFalse() {
        String notASet = "not a set";
        assertFalse(sealableSet.equals(notASet), "SealabeNavigableSet should not be equal to an object of an unrelated type");
    }

    @Test
    void equalsWhenSealedStateChangesDoesNotAffectResult() {
        // Change sealed state before calling equals – the implementation should ignore it
        sealedState = true;
        NavigableSet<Integer> other = new TreeSet<>();
        other.add(10);
        other.add(20);
        other.add(30);
        assertTrue(sealableSet.equals(other), "Sealed state should not influence the result of equals()");
    }

    @Test
    void equalsDifferentSetWithSameElementsReturnsTrue() {
        // This mirrors the JSON case "differentSetWithSameElements"
        NavigableSet<Integer> other = new TreeSet<>();
        other.addAll(List.of(10, 20, 30));
        assertTrue(sealableSet.equals(other), "Different NavigableSet instance with identical elements must be equal");
    }

    @Test
    void equalsDifferentSetWithDifferentElementsReturnsFalse() {
        // Mirrors "differentSetWithDifferentElements"
        NavigableSet<Integer> other = new TreeSet<>();
        other.addAll(List.of(10, 20, 40));
        assertFalse(sealableSet.equals(other), "Different NavigableSet instance with different elements must not be equal");
    }

    @Test
    void equalsHashSetSameElementsReturnsTrue() {
        // Mirrors "hashSetSameElements"
        Set<Integer> hashSet = new HashSet<>(Set.of(10, 20, 30));
        assertTrue(sealableSet.equals(hashSet), "HashSet with same elements should be equal");
    }

    @Test
    void equalsHashSetDifferentElementsReturnsFalse() {
        // Mirrors "hashSetDifferentElements"
        Set<Integer> hashSet = new HashSet<>(Set.of(10, 20, 40));
        assertFalse(sealableSet.equals(hashSet), "HashSet with different elements should not be equal");
    }

    @Test
    void equalsEmptyHashSetWhenBothEmptyReturnsTrue() {
        // Mirrors "emptyHashSet" case
        // make the SealableNavigableSet empty
        sealableSet.clear();
        Set<Integer> emptyHashSet = Collections.emptySet();
        assertTrue(sealableSet.equals(emptyHashSet), "Two empty sets must be equal");
    }

    @Test
    void equalsEmptyHashSetWhenSealableIsNonEmptyReturnsFalse() {
        // Mirrors "nonEmptyHashSet" case
        Set<Integer> nonEmptyHashSet = Set.of(1, 2, 3);
        assertFalse(sealableSet.equals(nonEmptyHashSet), "Empty SealableNavigableSet vs non‑empty Set must not be equal");
    }

    @Test
    void equalsDescendingSetViewReturnsTrue() {
        // Mirrors "descendingSetView" case
        NavigableSet<Integer> descendingView = sealableSet.descendingSet();
        assertTrue(sealableSet.equals(descendingView), "Descending view of the same underlying set must be equal");
    }

    @Test
    void equalsOtherSealableSetSameElementsReturnsTrue() {
        // Mirrors "otherSealableSetSameElements"
        SealableNavigableSet<Integer> other = new SealableNavigableSet<>(sealedSupplier);
        other.addAll(List.of(10, 20, 30));
        assertTrue(sealableSet.equals(other), "Other SealableNavigableSet with same elements must be equal");
    }

    @Test
    void equalsOtherSealableSetDifferentElementsReturnsFalse() {
        // Mirrors "otherSealableSetDifferentElements"
        SealableNavigableSet<Integer> other = new SealableNavigableSet<>(sealedSupplier);
        other.addAll(List.of(10, 20, 40));
        assertFalse(sealableSet.equals(other), "Other SealableNavigableSet with different elements must not be equal");
    }

    @Test
    void equalsWithNullWrappedNavSetThrowsNPE() throws Exception {
        // Mirrors "null wrapped set" – any argument should cause NPE
        SealableNavigableSet<Integer> broken = createSealableWithNullNavSet();
        // Using a simple argument (e.g., an empty set)
        Set<Integer> arg = Collections.emptySet();
        assertThrows(NullPointerException.class, () -> broken.equals(arg), "Calling equals when the internal navSet is null must throw NPE");
    }

    @Test
    void equalsWithNullWrappedNavSetAndNullArgumentThrowsNPE() throws Exception {
        SealableNavigableSet<Integer> broken = createSealableWithNullNavSet();
        assertThrows(NullPointerException.class, () -> broken.equals(null), "Calling equals(null) when navSet is null must throw NPE");
    }

    @Test
    void equalsArgumentSetThrowsRuntimeException() {
        // Mirrors "argument set throws exception"
        ExceptionThrowingSet<Integer> badSet = new ExceptionThrowingSet<>();
        // Populate the bad set just to be realistic (not required for the exception)
        badSet.add(10);
        badSet.add(20);
        badSet.add(30);
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> sealableSet.equals(badSet), "Exception from argument set's equals should propagate");
        assertEquals("Deliberate exception from argument set", thrown.getMessage());
    }
}
