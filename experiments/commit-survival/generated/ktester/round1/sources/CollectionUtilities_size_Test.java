package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CollectionUtilities_size_Test {

    /**
     * Simple custom collection that always reports size() == 42 regardless of its contents.
     */
    private static class MyCustomCollection<E> extends AbstractCollection<E> {

        private final Collection<E> delegate;

        MyCustomCollection(Collection<E> delegate) {
            this.delegate = delegate;
        }

        @Override
        public Iterator<E> iterator() {
            return delegate.iterator();
        }

        @Override
        public int size() {
            // Fixed size to verify that CollectionUtilities.size forwards the call.
            return 42;
        }
    }

    /**
     * Collection whose size() method throws {@link UnsupportedOperationException}.
     */
    private static class UnsupportedOperationCollection<E> extends AbstractCollection<E> {

        @Override
        public Iterator<E> iterator() {
            return Collections.emptyIterator();
        }

        @Override
        public int size() {
            throw new UnsupportedOperationException("size not supported");
        }
    }

    /**
     * Collection whose size() method throws a generic {@link RuntimeException}.
     */
    private static class RuntimeExceptionCollection<E> extends AbstractCollection<E> {

        @Override
        public Iterator<E> iterator() {
            return Collections.emptyIterator();
        }

        @Override
        public int size() {
            throw new RuntimeException("runtime exception from size()");
        }
    }

    /**
     * Collection whose size() method throws {@link IllegalArgumentException}.
     */
    private static class IllegalArgumentExceptionCollection<E> extends AbstractCollection<E> {

        @Override
        public Iterator<E> iterator() {
            return Collections.emptyIterator();
        }

        @Override
        public int size() {
            throw new IllegalArgumentException("illegal argument in size()");
        }
    }

    static Stream<Arguments> branchCoverageCases() {
        return Stream.of(Arguments.of("null collection → 0", null, 0), Arguments.of("empty ArrayList → 0", new ArrayList<>(), 0), Arguments.of("Collections.emptyList() → 0", Collections.emptyList(), 0), Arguments.of("single element list → 1", Arrays.asList("a"), 1), Arguments.of("multiple elements list → 3", Arrays.asList("a", "b", "c"), 3), Arguments.of("HashSet with duplicates → 3", new HashSet<>(Arrays.asList(1, 2, 2, 3)), 3), Arguments.of("LinkedHashSet with two elements → 2", new LinkedHashSet<>(Arrays.asList("x", "y")), 2), Arguments.of("unmodifiable collection of 4 ints → 4", Collections.unmodifiableCollection(Arrays.asList(1, 2, 3, 4)), 4));
    }

    static Stream<Arguments> additionalImplementationCases() {
        return Stream.of(Arguments.of("Vector with 5 elements → 5", new Vector<>(Arrays.asList(1, 2, 3, 4, 5)), 5), Arguments.of("LinkedList with 1000 identical elements → 1000", new LinkedList<>(Collections.nCopies(1000, "elem")), 1000), Arguments.of("Singleton collection → 1", Collections.singleton("only"), 1), Arguments.of("List containing two nulls → 2", Arrays.asList(null, null), 2), Arguments.of("Synchronized List wrapper → 3", Collections.synchronizedList(new ArrayList<>(Arrays.asList(1, 2, 3))), 3), Arguments.of("ConcurrentSkipListSet with 3 ints → 3", new ConcurrentSkipListSet<>(Arrays.asList(5, 1, 3)), 3), Arguments.of("Custom collection returning fixed size 42 → 42", new MyCustomCollection<>(Arrays.asList(10, 20, 30)), 42));
    }

    static Stream<Arguments> exceptionCases() {
        return Stream.of(Arguments.of("UnsupportedOperationCollection throws UnsupportedOperationException", new UnsupportedOperationCollection<>(), UnsupportedOperationException.class), Arguments.of("RuntimeExceptionCollection throws RuntimeException", new RuntimeExceptionCollection<>(), RuntimeException.class), Arguments.of("IllegalArgumentExceptionCollection throws IllegalArgumentException", new IllegalArgumentExceptionCollection<>(), IllegalArgumentException.class));
    }

    @Test
    @DisplayName("size(null) should return 0")
    void size_nullCollection_returnsZero() {
        // given
        Collection<?> collection = null;
        // when
        int result = CollectionUtilities.size(collection);
        // then
        assertEquals(0, result, "Expected size to be 0 for a null collection");
    }

    @Test
    @DisplayName("size(empty collection) should return 0")
    void size_emptyCollection_returnsZero() {
        // given
        Collection<String> emptyList = new ArrayList<>();
        Collection<Integer> emptySet = new HashSet<>();
        // when
        int listResult = CollectionUtilities.size(emptyList);
        int setResult = CollectionUtilities.size(emptySet);
        // then
        assertAll(() -> assertEquals(0, listResult, "Expected size 0 for empty List"), () -> assertEquals(0, setResult, "Expected size 0 for empty Set"));
    }

    @Test
    @DisplayName("size(non‑empty collection) should return actual size")
    void size_nonEmptyCollection_returnsCorrectSize() {
        // given
        List<String> arrayList = new ArrayList<>(Arrays.asList("a", "b", "c"));
        Set<Integer> linkedHashSet = new LinkedHashSet<>(Arrays.asList(1, 2, 3, 4));
        Collection<Double> singleton = Collections.singleton(3.14);
        // when
        int listSize = CollectionUtilities.size(arrayList);
        int setSize = CollectionUtilities.size(linkedHashSet);
        int singletonSize = CollectionUtilities.size(singleton);
        // then
        assertAll(() -> assertEquals(3, listSize, "ArrayList size should be 3"), () -> assertEquals(4, setSize, "LinkedHashSet size should be 4"), () -> assertEquals(1, singletonSize, "Singleton collection size should be 1"));
    }

    @Test
    @DisplayName("size(collection with null elements) should count null elements")
    void size_collectionContainingNullElements_countsThem() {
        // given
        List<String> listWithNulls = new ArrayList<>(Arrays.asList("x", null, "y", null));
        // when
        int result = CollectionUtilities.size(listWithNulls);
        // then
        assertEquals(4, result, "Size should reflect total elements, including nulls");
    }

    // ---------- Group 1: branch coverage and typical scenarios ----------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("branchCoverageCases")
    void size_branchCoverage(String description, Collection<?> collection, int expected) {
        int actual = CollectionUtilities.size(collection);
        assertEquals(expected, actual, description);
    }

    // ---------- Group 2: additional implementations and edge cases ----------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("additionalImplementationCases")
    void size_additionalImplementations(String description, Collection<?> collection, int expected) {
        int actual = CollectionUtilities.size(collection);
        assertEquals(expected, actual, description);
    }

    // ---------- Group 3: exception scenarios ----------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("exceptionCases")
    void size_exceptionPropagation(String description, Collection<?> collection, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> CollectionUtilities.size(collection), description);
    }
}