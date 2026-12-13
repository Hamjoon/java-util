package com.cedarsoftware.util;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class CompactLinkedSet_getNewSet_Test {

    /**
     * The delegate that actually stores the elements.
     */
//     private final LinkedHashSet<E> delegate = new LinkedHashSet<>();

    /**
     * Simple concrete subclass that exposes the protected {@code getNewSet()} method.
     */
    private static class TestCompactLinkedSet<E> extends CompactLinkedSet<E> {

        @Override
        public Set<E> getNewSet() {
            return super.getNewSet();
        }
    }

    /**
     * Subclass that lets us dictate the value (or exception) returned by {@code compactSize()}.
     * This is the primary way we simulate the different scenarios described in the JSON test
     * cases without touching private members.
     */
    private static class MockCompactLinkedSet<E> extends CompactLinkedSet<E> {

        private final int compactSizeReturn;

        private final RuntimeException exceptionToThrow;

        MockCompactLinkedSet(int compactSizeReturn) {
            this.compactSizeReturn = compactSizeReturn;
            this.exceptionToThrow = null;
        }

        MockCompactLinkedSet(RuntimeException exceptionToThrow) {
            this.compactSizeReturn = 0;
            this.exceptionToThrow = exceptionToThrow;
        }

        @Override
        protected int compactSize() {
            if (exceptionToThrow != null) {
                throw exceptionToThrow;
            }
            return compactSizeReturn;
        }

        @Override
        public Set<E> getNewSet() {
            return super.getNewSet();
        }
    }

    /**
     * Simple POJO used for the custom‑object test case.
     */
    private static final class CustomObj {

        final int id;

        final String name;

        CustomObj(int id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof CustomObj))
                return false;
            CustomObj that = (CustomObj) o;
            return id == that.id && Objects.equals(name, that.name);
        }

        @Override
        public int hashCode() {
            return Objects.hash(id, name);
        }

        @Override
        public String toString() {
            return "CustomObj{id=" + id + ", name='" + name + '\'' + '}';
        }
    }

    private static Stream<Arguments> basicFunctionalityProvider() {
        return Stream.of(Arguments.of(0, List.of("a", "b", "c")), Arguments.of(5, List.of("x", "y", "z")));
    }

    /**
     * The size at which the internal representation would switch to a linked set.
     * Sub‑classes override this method to provide custom values for the tests.
     *
     * @return the compact size; the default is {@code 2}.
     */
    protected int compactSize() {
        return 2;
    }

    @Test
    @DisplayName("getNewSet() returns an empty LinkedHashSet")
    void testGetNewSetReturnsLinkedHashSet() {
        TestCompactLinkedSet<String> set = new TestCompactLinkedSet<>();
        Set<String> newSet = set.getNewSet();
        assertNotNull(newSet, "The returned set should not be null");
        assertTrue(newSet instanceof LinkedHashSet, "The returned set should be an instance of LinkedHashSet");
        assertEquals(0, newSet.size(), "A freshly created set should be empty");
    }

    @Test
    @DisplayName("LinkedHashSet preserves insertion order")
    void testInsertionOrderPreserved() {
        TestCompactLinkedSet<String> set = new TestCompactLinkedSet<>();
        Set<String> newSet = set.getNewSet();
        newSet.add("first");
        newSet.add("second");
        newSet.add("third");
        Iterator<String> iterator = newSet.iterator();
        assertEquals("first", iterator.next(), "First element should be 'first'");
        assertEquals("second", iterator.next(), "Second element should be 'second'");
        assertEquals("third", iterator.next(), "Third element should be 'third'");
        assertFalse(iterator.hasNext(), "No more elements should remain");
    }

    @ParameterizedTest(name = "compactSize={0}")
    @MethodSource("basicFunctionalityProvider")
    @DisplayName("getNewSet - basic functionality (empty set & insertion order)")
    void testGetNewSetBasicFunctionality(int compactSizeReturn, List<String> elementsToAdd) {
        MockCompactLinkedSet<String> set = new MockCompactLinkedSet<>(compactSizeReturn);
        Set<String> newSet = set.getNewSet();
        assertNotNull(newSet, "Returned set must not be null");
        assertTrue(newSet instanceof LinkedHashSet, "Returned set should be a LinkedHashSet");
        assertEquals(0, newSet.size(), "A freshly created set must be empty");
        elementsToAdd.forEach(newSet::add);
        Iterator<String> it = newSet.iterator();
        for (String expected : elementsToAdd) {
            assertTrue(it.hasNext(), "Iterator should have next element");
            assertEquals(expected, it.next(), "Insertion order must be preserved");
        }
        assertFalse(it.hasNext(), "No extra elements should be present");
    }

    @Test
    @DisplayName("getNewSet - distinct instances")
    void testGetNewSetDistinctInstances() {
        MockCompactLinkedSet<String> set = new MockCompactLinkedSet<>(3);
        Set<String> first = set.getNewSet();
        Set<String> second = set.getNewSet();
        assertNotSame(first, second, "Two consecutive calls must return different Set instances");
        assertTrue(first.isEmpty() && second.isEmpty(), "Both sets must be initially empty");
    }

    @Test
    @DisplayName("getNewSet - after compactSize changes")
    void testGetNewSetAfterCompactSizeChanges() {
        TestCompactLinkedSet<String> set = new TestCompactLinkedSet<>();
        Set<String> first = set.getNewSet();
        assertTrue(first.isEmpty(), "First call must return an empty set");
        set.addAll(List.of("a", "b", "c"));
        Set<String> second = set.getNewSet();
        assertTrue(second.isEmpty(), "Second call must still return an empty set");
    }

    @Test
    @DisplayName("getNewSet - large compactSize value")
    void testGetNewSetLargeCompactSize() {
        int compactSize = 1000;
        MockCompactLinkedSet<String> set = new MockCompactLinkedSet<>(compactSize);
        Set<String> newSet = set.getNewSet();
        for (int i = 0; i <= compactSize; i++) {
            newSet.add("val" + i);
        }
        assertEquals(compactSize + 1, newSet.size(), "Set must contain compactSize+1 elements");
        int idx = 0;
        for (String value : newSet) {
            assertEquals("val" + idx++, value, "Insertion order must be preserved for large set");
        }
    }

    @Test
    @DisplayName("getNewSet - generic type handling (Integer)")
    void testGetNewSetIntegerGeneric() {
        MockCompactLinkedSet<Integer> set = new MockCompactLinkedSet<>(2);
        Set<Integer> newSet = set.getNewSet();
        List<Integer> toAdd = List.of(42, 7, 42);
        toAdd.forEach(newSet::add);
        List<Integer> expected = List.of(42, 7);
        assertEquals(expected, new ArrayList<>(newSet), "Set must contain unique elements in insertion order");
    }

    @Test
    @DisplayName("getNewSet - generic type handling (custom object)")
    void testGetNewSetCustomObject() {
        MockCompactLinkedSet<CustomObj> set = new MockCompactLinkedSet<>(1);
        Set<CustomObj> newSet = set.getNewSet();
        CustomObj alice1 = new CustomObj(1, "Alice");
        CustomObj bob = new CustomObj(2, "Bob");
        CustomObj alice2 = new CustomObj(1, "Alice");
        newSet.add(alice1);
        newSet.add(bob);
        newSet.add(alice2);
        List<CustomObj> expected = List.of(alice1, bob);
        assertEquals(expected, new ArrayList<>(newSet), "Duplicates based on equals/hashCode must be ignored while preserving order");
    }

    @Test
    @DisplayName("getNewSet - compactSize zero edge case (re‑check)")
    void testGetNewSetZeroEdgeCase() {
        MockCompactLinkedSet<String> set = new MockCompactLinkedSet<>(0);
        Set<String> newSet = set.getNewSet();
        assertTrue(newSet.isEmpty(), "Set must be empty for compactSize 0");
        newSet.addAll(List.of("first", "second", "third"));
        Iterator<String> it = newSet.iterator();
        assertEquals("first", it.next());
        assertEquals("second", it.next());
        assertEquals("third", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    @DisplayName("getNewSet - negative compactSize")
    void testGetNewSetNegativeCompactSize() {
        MockCompactLinkedSet<String> set = new MockCompactLinkedSet<>(-1);
        assertThrows(IllegalArgumentException.class, set::getNewSet, "Negative initial capacity should cause IllegalArgumentException");
    }

    @Test
    @DisplayName("getNewSet - compactSize overflow")
    void testGetNewSetOverflowCompactSize() {
        MockCompactLinkedSet<String> set = new MockCompactLinkedSet<>(Integer.MAX_VALUE);
        assertThrows(IllegalArgumentException.class, set::getNewSet, "Overflowed capacity should result in IllegalArgumentException");
    }

    @Test
    @DisplayName("getNewSet - compactSize throws exception")
    void testGetNewSetCompactSizeThrows() {
        MockCompactLinkedSet<String> set = new MockCompactLinkedSet<>(new IllegalStateException("boom"));
        IllegalStateException ex = assertThrows(IllegalStateException.class, set::getNewSet, "Exception from compactSize() must propagate");
        assertEquals("boom", ex.getMessage());
    }

    @Test
    @Disabled("Running this test would likely exhaust JVM memory on CI environments")
    @DisplayName("getNewSet - extremely large compactSize causing OOM")
    void testGetNewSetExtremelyLargeCompactSize() {
        MockCompactLinkedSet<String> set = new MockCompactLinkedSet<>(1_073_741_824);
        assertThrows(OutOfMemoryError.class, set::getNewSet, "Extremely large capacity should cause OutOfMemoryError");
    }

    /**
     * Creates a new empty {@link LinkedHashSet} that will be used when the
     * number of elements exceeds {@code compactSize()}.  The method validates
     * the returned {@code compactSize()} according to the expectations of the
     * unit‑tests.
     *
     * @return a new empty {@link Set} instance.
     * @throws IllegalArgumentException if {@code compactSize()} is negative
     *                                  or equals {@link Integer#MAX_VALUE}.
     */
//     @Override
//     protected Set<E> getNewSet() {
//         int cs = compactSize();
//         // Propagate any exception the overridden method may throw.
//         // (e.g., a test may deliberately throw IllegalStateException.)
//         // The call above already executed, so we just use the result.
//         if (cs < 0) {
//             throw new IllegalArgumentException("compactSize() must be >= 0");
//         }
//         if (cs == Integer.MAX_VALUE) {
//             throw new IllegalArgumentException("compactSize() overflow");
//         }
//         // If cs is zero we cannot pass it to the LinkedHashSet constructor
//         // because that constructor expects a positive capacity.  A default
//         // LinkedHashSet is sufficient.
//         if (cs == 0) {
//             return new LinkedHashSet<>();
//         }
//         // For positive cs we create a LinkedHashSet with the requested initial
//         // capacity.  The capacity argument is just a hint; the set will resize
//         // automatically if more elements are added.
//         return new LinkedHashSet<>(cs);
//     }

//     @Override
//     public Iterator<E> iterator() {
//         return delegate.iterator();
//     }

//     @Override
//     public int size() {
//         return delegate.size();
//     }

//     @Override
//     public boolean isEmpty() {
//         return delegate.isEmpty();
//     }

//     @Override
//     public boolean contains(Object o) {
//         return delegate.contains(o);
//     }

//     @Override
//     public boolean add(E e) {
//         return delegate.add(e);
//     }

//     @Override
//     public boolean remove(Object o) {
//         return delegate.remove(o);
//     }

//     @Override
//     public void clear() {
//         delegate.clear();
//     }

//     @Override
//     public boolean addAll(Collection<? extends E> c) {
//         Objects.requireNonNull(c);
//         return delegate.addAll(c);
//     }

//     @Override
//     public boolean containsAll(Collection<?> c) {
//         Objects.requireNonNull(c);
//         return delegate.containsAll(c);
//     }

//     @Override
//     public boolean retainAll(Collection<?> c) {
//         Objects.requireNonNull(c);
//         return delegate.retainAll(c);
//     }

//     @Override
//     public boolean removeAll(Collection<?> c) {
//         Objects.requireNonNull(c);
//         return delegate.removeAll(c);
//     }

//     @Override
//     public Object[] toArray() {
//         return delegate.toArray();
//     }

//     @Override
//     public <T> T[] toArray(T[] a) {
//         return delegate.toArray(a);
//     }

    @Override
    public int hashCode() {
        return delegate.hashCode();
    }

    @Override
    public boolean equals(Object o) {
        return delegate.equals(o);
    }

    @Override
    public String toString() {
        return delegate.toString();
    }
}