package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.ConcurrentModificationException;

@ExtendWith(MockitoExtension.class)
class ConcurrentSet_containsAll_Test {

    /**
     * Set used for integer‑based tests
     */
    private ConcurrentSet<Integer> intSet;

    /**
     * Set used for string‑based tests (including null handling)
     */
    private ConcurrentSet<String> stringSet;

    /**
     * A collection that pretends to be a normal {@link Collection} but whose iterator
     * throws {@link ConcurrentModificationException} on the second call to {@code next()}.
     */
    private static class ConcurrentModifyingCollection<E> implements Collection<E> {

        private final List<E> backing = new ArrayList<>();

        ConcurrentModifyingCollection(Collection<E> source) {
            backing.addAll(source);
        }

        @Override
        public Iterator<E> iterator() {
            return new Iterator<E>() {

                private int index = 0;

                @Override
                public boolean hasNext() {
                    return index < backing.size();
                }

                @Override
                public E next() {
                    if (index == 1) {
                        // simulate modification after first element
                        throw new ConcurrentModificationException("simulated");
                    }
                    return backing.get(index++);
                }
            };
        }

        // --- Boiler‑plate delegations (not used in the tests) -----------------
        @Override
        public int size() {
            return backing.size();
        }

        @Override
        public boolean isEmpty() {
            return backing.isEmpty();
        }

        @Override
        public boolean contains(Object o) {
            return backing.contains(o);
        }

        @Override
        public Object[] toArray() {
            return backing.toArray();
        }

        @Override
        public <T> T[] toArray(T[] a) {
            return backing.toArray(a);
        }

        @Override
        public boolean add(E e) {
            return backing.add(e);
        }

        @Override
        public boolean remove(Object o) {
            return backing.remove(o);
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            return backing.containsAll(c);
        }

        @Override
        public boolean addAll(Collection<? extends E> c) {
            return backing.addAll(c);
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            return backing.removeAll(c);
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            return backing.retainAll(c);
        }

        @Override
        public void clear() {
            backing.clear();
        }
    }

    /**
     * Iterator that throws a {@link RuntimeException} from {@code hasNext()}.
     */
    private static class FaultyHasNextCollection<E> implements Collection<E> {

        @Override
        public Iterator<E> iterator() {
            return new Iterator<E>() {

                @Override
                public boolean hasNext() {
                    throw new RuntimeException("hasNext failure");
                }

                @Override
                public E next() {
                    return null;
                }
            };
        }

        // Boiler‑plate stubs (not exercised)
        @Override
        public int size() {
            return 0;
        }

        @Override
        public boolean isEmpty() {
            return true;
        }

        @Override
        public boolean contains(Object o) {
            return false;
        }

        @Override
        public Object[] toArray() {
            return new Object[0];
        }

        @Override
        public <T> T[] toArray(T[] a) {
            return a;
        }

        @Override
        public boolean add(E e) {
            return false;
        }

        @Override
        public boolean remove(Object o) {
            return false;
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            return false;
        }

        @Override
        public boolean addAll(Collection<? extends E> c) {
            return false;
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            return false;
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            return false;
        }

        @Override
        public void clear() {
        }
    }

    /**
     * Iterator that throws a {@link RuntimeException} from {@code next()}.
     */
    private static class FaultyNextCollection<E> implements Collection<E> {

        @Override
        public Iterator<E> iterator() {
            return new Iterator<E>() {

                private boolean first = true;

                @Override
                public boolean hasNext() {
                    return true;
                }

                @Override
                public E next() {
                    if (first) {
                        first = false;
                        // first call succeeds
                        return null;
                    }
                    throw new RuntimeException("next failure");
                }
            };
        }

        // Boiler‑plate stubs (not exercised)
        @Override
        public int size() {
            return 0;
        }

        @Override
        public boolean isEmpty() {
            return true;
        }

        @Override
        public boolean contains(Object o) {
            return false;
        }

        @Override
        public Object[] toArray() {
            return new Object[0];
        }

        @Override
        public <T> T[] toArray(T[] a) {
            return a;
        }

        @Override
        public boolean add(E e) {
            return false;
        }

        @Override
        public boolean remove(Object o) {
            return false;
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            return false;
        }

        @Override
        public boolean addAll(Collection<? extends E> c) {
            return false;
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            return false;
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            return false;
        }

        @Override
        public void clear() {
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh instances for each test to guarantee isolation
        intSet = new ConcurrentSet<>();
        stringSet = new ConcurrentSet<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the sets in case a test leaves data behind
        if (intSet != null) {
            intSet.clear();
        }
        if (stringSet != null) {
            stringSet.clear();
        }
    }

    /* --------------------------------------------------------------------- *
     *  containsAll – basic positive case
     * --------------------------------------------------------------------- */
    @Test
    void shouldReturnTrueWhenAllElementsArePresent() {
        // given
        intSet.addAll(Arrays.asList(1, 2, 3, 4));
        // when
        boolean result = intSet.containsAll(Arrays.asList(2, 3, 4));
        // then
        assertTrue(result, "containsAll should return true when every element of the collection is present");
        // verify that the set itself was not modified
        assertEquals(4, intSet.size(), "Set size must remain unchanged after containsAll");
    }

    /* --------------------------------------------------------------------- *
     *  containsAll – missing element
     * --------------------------------------------------------------------- */
    @Test
    void shouldReturnFalseWhenAnyElementIsMissing() {
        // given
        intSet.addAll(Arrays.asList(10, 20, 30));
        // when
        boolean result = intSet.containsAll(Arrays.asList(10, 20, 40));
        // then
        assertFalse(result, "containsAll should return false when the collection contains an element not in the set");
        assertEquals(3, intSet.size(), "Set size must remain unchanged after containsAll");
    }

    /* --------------------------------------------------------------------- *
     *  containsAll – empty collection (per Set contract should be true)
     * --------------------------------------------------------------------- */
    @Test
    void shouldReturnTrueForEmptyCollection() {
        // given
        intSet.addAll(Arrays.asList(5, 6, 7));
        // when
        boolean result = intSet.containsAll(Collections.emptyList());
        // then
        assertTrue(result, "containsAll must return true for an empty collection");
        assertEquals(3, intSet.size(), "Set size must remain unchanged after containsAll");
    }

    /* --------------------------------------------------------------------- *
     *  containsAll – null element present in the set
     * --------------------------------------------------------------------- */
    @Test
    void shouldReturnTrueWhenNullIsPresentAndRequested() {
        // given
        stringSet.addAll(Arrays.asList("a", null, "b"));
        // when
        boolean result = stringSet.containsAll(Arrays.asList(null, "a"));
        // then
        assertTrue(result, "containsAll should return true when null is in the set and requested");
        assertEquals(3, stringSet.size(), "Set size must remain unchanged after containsAll");
    }

    /* --------------------------------------------------------------------- *
     *  containsAll – null element absent from the set
     * --------------------------------------------------------------------- */
    @Test
    void shouldReturnFalseWhenNullIsRequestedButNotPresent() {
        // given
        stringSet.addAll(Arrays.asList("x", "y"));
        // when
        boolean result = stringSet.containsAll(Collections.singletonList(null));
        // then
        assertFalse(result, "containsAll should return false when null is requested but not present");
        assertEquals(2, stringSet.size(), "Set size must remain unchanged after containsAll");
    }

    /* --------------------------------------------------------------------- *
     *  containsAll – collection with duplicate elements
     * --------------------------------------------------------------------- */
    @Test
    void shouldHandleDuplicateElementsInCollectionGracefully() {
        // given
        intSet.addAll(Arrays.asList(1, 2, 3));
        // when
        boolean result = intSet.containsAll(Arrays.asList(2, 2, 3));
        // then
        assertTrue(result, "containsAll should ignore duplicate entries in the supplied collection");
        assertEquals(3, intSet.size(), "Set size must remain unchanged after containsAll");
    }

    /* --------------------------------------------------------------------- *
     *  containsAll – collection with unrelated type (should be false)
     * --------------------------------------------------------------------- */
    @Test
    void shouldReturnFalseWhenCollectionContainsIncompatibleTypes() {
        // given
        intSet.addAll(Arrays.asList(1, 2, 3));
        // when
        boolean result = intSet.containsAll(Arrays.asList("1", "2"));
        // then
        assertFalse(result, "containsAll should return false when collection contains elements of a different type");
        assertEquals(3, intSet.size(), "Set size must remain unchanged after containsAll");
    }

    /**
     * Passing a null collection must raise NPE (enhanced‑for loop dereferences it).
     */
    @Test
    void shouldThrowNullPointerExceptionWhenCollectionIsNull() {
        intSet.addAll(Arrays.asList(1, 2, 3));
        assertThrows(NullPointerException.class, () -> intSet.containsAll(null));
        assertEquals(3, intSet.size(), "Set must stay unchanged after NPE");
    }

    /**
     * The set itself can be used as the collection – should return true.
     */
    @Test
    void shouldReturnTrueWhenCollectionIsTheSameInstanceAsSet() {
        intSet.addAll(Arrays.asList(7, 8, 9));
        // self‑reference
        boolean result = intSet.containsAll(intSet);
        assertTrue(result, "containsAll should be true when the collection is the set itself");
        assertEquals(3, intSet.size());
    }

    /**
     * Superset collection (extra element) must cause false.
     */
    @Test
    void shouldReturnFalseWhenCollectionIsASuperset() {
        stringSet.addAll(Arrays.asList("a", "b"));
        boolean result = stringSet.containsAll(Arrays.asList("a", "b", "extra"));
        assertFalse(result, "Superset collection contains an element not present in the set");
        assertEquals(2, stringSet.size());
    }

    /**
     * Different runtime type but same textual value – should be false.
     */
    @Test
    void shouldReturnFalseWhenElementEqualsByValueButDifferentType() {
        stringSet.addAll(Arrays.asList("a"));
        // StringBuilder with same characters is not equal to a String
        boolean result = stringSet.containsAll(Collections.singletonList(new StringBuilder("a")));
        assertFalse(result);
        assertEquals(1, stringSet.size());
    }

    /**
     * Any non‑empty collection against an empty set must return false.
     */
    @Test
    void shouldReturnFalseWhenSetIsEmptyAndCollectionIsNot() {
        // intSet is freshly created and empty
        boolean result = intSet.containsAll(Collections.singletonList(42));
        assertFalse(result);
        assertEquals(0, intSet.size());
    }

    /**
     * Collection that throws ConcurrentModificationException during iteration.
     */
    @Test
    void shouldPropagateConcurrentModificationExceptionFromIterator() {
        intSet.addAll(Arrays.asList(1, 2, 3));
        Collection<Integer> bad = new ConcurrentModifyingCollection<>(intSet);
        assertThrows(ConcurrentModificationException.class, () -> intSet.containsAll(bad));
        assertEquals(3, intSet.size());
    }

    /**
     * Collection whose iterator throws RuntimeException from hasNext().
     */
    @Test
    void shouldPropagateRuntimeExceptionFromHasNext() {
        intSet.addAll(Arrays.asList(1));
        Collection<Integer> faulty = new FaultyHasNextCollection<>();
        assertThrows(RuntimeException.class, () -> intSet.containsAll(faulty));
        assertEquals(1, intSet.size());
    }

    /**
     * Collection whose iterator throws RuntimeException from next().
     */
    @Test
    void shouldPropagateRuntimeExceptionFromNext() {
        intSet.addAll(Arrays.asList(1));
        Collection<Integer> faulty = new FaultyNextCollection<>();
        assertThrows(RuntimeException.class, () -> intSet.containsAll(faulty));
        assertEquals(1, intSet.size());
    }
}