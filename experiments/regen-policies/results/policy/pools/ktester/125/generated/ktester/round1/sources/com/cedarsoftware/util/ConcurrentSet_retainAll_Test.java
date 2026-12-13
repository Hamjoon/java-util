package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import java.util.ConcurrentModificationException;

@ExtendWith(MockitoExtension.class)
class ConcurrentSet_retainAll_Test {

    private ConcurrentSet<Integer> set;

    /**
     * A collection whose iterator throws {@link ConcurrentModificationException}
     * after the first element is returned.
     */
    private static class ConcurrentModificationCollection<E> implements Collection<E> {

        private final List<E> backing;

        ConcurrentModificationCollection(Collection<E> source) {
            this.backing = new ArrayList<>(source);
        }

        @Override
        public Iterator<E> iterator() {
            return new Iterator<E>() {

                private final Iterator<E> it = backing.iterator();

                private boolean first = true;

                @Override
                public boolean hasNext() {
                    return it.hasNext();
                }

                @Override
                public E next() {
                    if (!first) {
                        // Simulate concurrent modification after the first call
                        throw new ConcurrentModificationException("Simulated concurrent modification");
                    }
                    first = false;
                    return it.next();
                }

                @Override
                public void remove() {
                    it.remove();
                }
            };
        }

        /* The remaining Collection methods delegate to the backing list. */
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
     * A collection whose iterator's {@code next()} method always throws an {@link IllegalStateException}.
     */
    private static class ExceptionThrowingCollection<E> implements Collection<E> {

        private final List<E> backing;

        ExceptionThrowingCollection(Collection<E> source) {
            this.backing = new ArrayList<>(source);
        }

        @Override
        public Iterator<E> iterator() {
            return new Iterator<E>() {

                @Override
                public boolean hasNext() {
                    return true;
                }

                @Override
                public E next() {
                    throw new IllegalStateException("Iterator forced failure");
                }

                @Override
                public void remove() {
                    throw new IllegalStateException("Remove not supported");
                }
            };
        }

        /* Delegate remaining methods to the backing list */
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

    @BeforeEach
    void setupBeforeEach() {
        // Fresh set for each test (default Integer set)
        set = new ConcurrentSet<>();
        set.addAll(Arrays.asList(1, 2, 3, 4, 5));
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the set is cleared after each test to avoid cross‑test contamination
        if (set != null) {
            set.clear();
        }
    }

    private static Stream<Arguments> basicFunctionalityProvider() {
        return Stream.of(// subset case – should modify and return true
        Arguments.of(Arrays.asList("a", "b"), true, List.of("a", "b"), 2, "subset of original elements"), // identical case – no modification, false
        Arguments.of(Arrays.asList("a", "b", "c"), false, List.of("a", "b", "c"), 3, "identical collection"), // empty collection – clears set, true
        Arguments.of(Collections.emptyList(), true, Collections.emptyList(), 0, "empty collection clears set"), // no overlap – set becomes empty, true
        Arguments.of(Arrays.asList("x", "y"), true, Collections.emptyList(), 0, "no overlapping elements"), // duplicates – behave like subset case
        Arguments.of(Arrays.asList("a", "a", "b"), true, List.of("a", "b"), 2, "collection with duplicate entries"));
    }

    @Test
    void retainAll_RemovesElementsNotInCollection_ReturnsTrue() {
        // given
        Collection<Integer> toRetain = Arrays.asList(2, 3, 5);
        // when
        boolean changed = set.retainAll(toRetain);
        // then
        assertTrue(changed, "retainAll should return true when the set is modified");
        assertEquals(3, set.size(), "Set should contain exactly three elements after retainAll");
        assertTrue(set.containsAll(toRetain), "Set should contain the retained elements");
        assertFalse(set.contains(1), "Element 1 should have been removed");
        assertFalse(set.contains(4), "Element 4 should have been removed");
    }

    @Test
    void retainAll_NoChange_ReturnsFalse() {
        // given
        Collection<Integer> toRetain = Arrays.asList(1, 2, 3, 4, 5);
        // when
        boolean changed = set.retainAll(toRetain);
        // then
        assertFalse(changed, "retainAll should return false when the set is not modified");
        assertEquals(5, set.size(), "Set size should remain unchanged");
        assertTrue(set.containsAll(toRetain), "All original elements should still be present");
    }

    @Test
    void retainAll_EmptyCollection_ClearsSet() {
        // given
        Collection<Integer> empty = Collections.emptyList();
        // when
        boolean changed = set.retainAll(empty);
        // then
        assertTrue(changed, "retainAll should return true when the set becomes empty");
        assertTrue(set.isEmpty(), "Set should be empty after retaining an empty collection");
    }

    @Test
    void retainAll_CollectionWithNull_ElementHandledCorrectly() {
        // given
        // ConcurrentSet supports null via a sentinel, so we add a null element first
        set.add(null);
        Collection<Integer> toRetain = Arrays.asList(null, 2, 5);
        // when
        boolean changed = set.retainAll(toRetain);
        // then
        assertTrue(changed, "retainAll should report a change when elements are removed");
        assertEquals(3, set.size(), "Set should contain three elements after retainAll");
        assertTrue(set.contains(null), "Null element should be retained");
        assertTrue(set.contains(2), "Element 2 should be retained");
        assertTrue(set.contains(5), "Element 5 should be retained");
        assertFalse(set.contains(1), "Element 1 should have been removed");
        assertFalse(set.contains(3), "Element 3 should have been removed");
        assertFalse(set.contains(4), "Element 4 should have been removed");
    }

    @Test
    void retainAll_CollectionWithDuplicateElements_DuplicatesIgnored() {
        // given
        Collection<Integer> toRetain = Arrays.asList(2, 2, 3, 3, 5);
        // when
        boolean changed = set.retainAll(toRetain);
        // then
        assertTrue(changed, "retainAll should return true when the set is modified");
        assertEquals(3, set.size(), "Set should contain three distinct retained elements");
        assertTrue(set.containsAll(Arrays.asList(2, 3, 5)), "Set should contain the distinct retained elements");
    }

    @Test
    void retainAll_NullCollection_ThrowsNullPointerException() {
        // given
        Collection<Integer> nullCollection = null;
        // when / then
        assertThrows(NullPointerException.class, () -> set.retainAll(nullCollection), "retainAll should throw NPE when passed a null collection");
    }

    /**
     * Superset collection – extra element does not cause modification.
     */
    @Test
    void retainAll_SupersetCollection_NoChange_ReturnsFalse() {
        // set already contains "a","b","c" (using String set)
        ConcurrentSet<String> stringSet = new ConcurrentSet<>();
        stringSet.addAll(Arrays.asList("a", "b", "c"));
        Collection<String> superset = Arrays.asList("a", "b", "c", "d");
        boolean changed = stringSet.retainAll(superset);
        assertFalse(changed, "retainAll should return false when collection is a superset");
        assertEquals(3, stringSet.size(), "Set size should remain unchanged");
        assertTrue(stringSet.containsAll(Arrays.asList("a", "b", "c")));
    }

    /**
     * Empty set, non‑empty collection – should return false and keep the set empty.
     */
    @Test
    void retainAll_EmptySet_NonEmptyCollection_NoChange() {
        ConcurrentSet<String> emptySet = new ConcurrentSet<>();
        Collection<String> col = Arrays.asList("x", "y");
        boolean changed = emptySet.retainAll(col);
        assertFalse(changed, "retainAll should return false when empty set is unchanged");
        assertTrue(emptySet.isEmpty(), "Set should remain empty");
    }

    /**
     * Both set and collection empty – no modification, return false.
     */
    @Test
    void retainAll_EmptySet_EmptyCollection_NoChange() {
        ConcurrentSet<String> emptySet = new ConcurrentSet<>();
        Collection<String> emptyCol = Collections.emptyList();
        boolean changed = emptySet.retainAll(emptyCol);
        assertFalse(changed, "retainAll should return false when both set and collection are empty");
        assertTrue(emptySet.isEmpty(), "Set should remain empty");
    }

    /**
     * Set contains only null – collection also contains null, no change.
     */
    @Test
    void retainAll_SetContainsOnlyNull_CollectionContainsNull_NoChange() {
        ConcurrentSet<Object> nullSet = new ConcurrentSet<>();
        nullSet.add(null);
        Collection<Object> col = Collections.singletonList(null);
        boolean changed = nullSet.retainAll(col);
        assertFalse(changed, "retainAll should return false when null element is retained unchanged");
        assertEquals(1, nullSet.size());
        assertTrue(nullSet.contains(null));
    }

    /**
     * Set contains only null – empty collection clears the set.
     */
    @Test
    void retainAll_SetContainsOnlyNull_EmptyCollection_ClearsSet() {
        ConcurrentSet<Object> nullSet = new ConcurrentSet<>();
        nullSet.add(null);
        Collection<Object> empty = Collections.emptyList();
        boolean changed = nullSet.retainAll(empty);
        assertTrue(changed, "retainAll should return true when empty collection clears the set");
        assertTrue(nullSet.isEmpty(), "Set should be empty after retainAll");
    }

    /**
     * Mixed null and non‑null elements – retain only null and "a".
     */
    @Test
    void retainAll_MixedNullAndNonNull_RetainsCorrectElements() {
        ConcurrentSet<String> mixedSet = new ConcurrentSet<>();
        mixedSet.addAll(Arrays.asList("a", "b"));
        mixedSet.add(null);
        Collection<Object> col = Arrays.asList(null, "a");
        boolean changed = mixedSet.retainAll(col);
        assertTrue(changed, "retainAll should return true when elements are removed");
        assertEquals(2, mixedSet.size(), "Set size should be 2 after retainAll");
        assertTrue(mixedSet.contains(null));
        assertTrue(mixedSet.contains("a"));
        assertFalse(mixedSet.contains("b"));
    }

    /**
     * Type mismatch – set holds Strings, collection provides Integers, expect ClassCastException.
     */
    @Test
    void retainAll_TypeMismatch_ThrowsClassCastException() {
        ConcurrentSet<String> stringSet = new ConcurrentSet<>();
        stringSet.addAll(Arrays.asList("a", "b", "c"));
        Collection<Integer> intCol = Arrays.asList(1, 2);
        assertThrows(ClassCastException.class, () -> stringSet.retainAll(intCol), "retainAll should throw ClassCastException when collection element types do not match");
    }

    /**
     * Duplicate nulls in collection – no change to a set that already contains null.
     */
    @Test
    void retainAll_DuplicateNulls_NoChange() {
        ConcurrentSet<Object> nullSet = new ConcurrentSet<>();
        nullSet.add(null);
        Collection<Object> dupNulls = Arrays.asList(null, null);
        boolean changed = nullSet.retainAll(dupNulls);
        assertFalse(changed, "retainAll should return false when duplicate nulls cause no modification");
        assertEquals(1, nullSet.size());
        assertTrue(nullSet.contains(null));
    }

    /**
     * Collection that throws ConcurrentModificationException during iteration.
     */
    @Test
    void retainAll_CollectionConcurrentModification_ThrowsConcurrentModificationException() {
        ConcurrentSet<Integer> localSet = new ConcurrentSet<>();
        localSet.addAll(Arrays.asList(1, 2, 3));
        Collection<Integer> badCol = new ConcurrentModificationCollection<>(Arrays.asList(1, 2, 3));
        assertThrows(ConcurrentModificationException.class, () -> localSet.retainAll(badCol), "retainAll should propagate ConcurrentModificationException from the supplied collection");
    }

    /**
     * Collection whose iterator throws a RuntimeException (IllegalStateException).
     */
    @Test
    void retainAll_CollectionIteratorThrowsRuntimeException_PropagatesException() {
        ConcurrentSet<Integer> localSet = new ConcurrentSet<>();
        localSet.addAll(Arrays.asList(1, 2, 3));
        Collection<Integer> exceptionCol = new ExceptionThrowingCollection<>(Arrays.asList(1, 2, 3));
        assertThrows(IllegalStateException.class, () -> localSet.retainAll(exceptionCol), "retainAll should propagate runtime exceptions thrown by the collection iterator");
    }

    @ParameterizedTest(name = "retainAll basic: {4}")
    @MethodSource("basicFunctionalityProvider")
    void retainAll_BasicFunctionality_Tests(List<String> col, boolean expectedChanged, List<String> expectedElements, int expectedSize, String description) {
        // Setup a String‑typed set with elements a,b,c
        ConcurrentSet<String> stringSet = new ConcurrentSet<>();
        stringSet.addAll(Arrays.asList("a", "b", "c"));
        boolean changed = stringSet.retainAll(col);
        assertEquals(expectedChanged, changed, "Unexpected change flag for case: " + description);
        assertEquals(expectedSize, stringSet.size(), "Unexpected size for case: " + description);
        assertTrue(stringSet.containsAll(expectedElements), "Set does not contain expected elements for case: " + description);
    }
}