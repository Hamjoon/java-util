package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;

class CollectionUtilities_size_Test {

    /**
     * Simple collection that reports a fixed size without storing elements.
     */
    private static class CustomSizeCollection extends AbstractCollection<Object> {

        private final int fixedSize;

        CustomSizeCollection(int fixedSize) {
            this.fixedSize = fixedSize;
        }

        @Override
        public int size() {
            return fixedSize;
        }

        @Override
        public Iterator<Object> iterator() {
            return Collections.emptyIterator();
        }
    }

    /**
     * Collection whose {@code size()} throws {@link UnsupportedOperationException}.
     */
    private static class ThrowingSizeCollection extends AbstractCollection<Object> {

        @Override
        public int size() {
            throw new UnsupportedOperationException("size() is unsupported");
        }

        @Override
        public Iterator<Object> iterator() {
            return Collections.emptyIterator();
        }
    }

    private static class IllegalStateSizeCollection extends AbstractCollection<Object> {

        @Override
        public int size() {
            throw new IllegalStateException("deliberate IllegalStateException");
        }

        @Override
        public Iterator<Object> iterator() {
            return Collections.emptyIterator();
        }
    }

    private static class ConcurrentModificationSizeCollection extends AbstractCollection<Object> {

        @Override
        public int size() {
            throw new ConcurrentModificationException("simulated concurrent modification");
        }

        @Override
        public Iterator<Object> iterator() {
            return Collections.emptyIterator();
        }
    }

    private static class RuntimeSizeCollection extends AbstractCollection<Object> {

        @Override
        public int size() {
            throw new RuntimeException("generic runtime exception");
        }

        @Override
        public Iterator<Object> iterator() {
            return Collections.emptyIterator();
        }
    }

    private static class NullPointerSizeCollection extends AbstractCollection<Object> {

        @Override
        public int size() {
            throw new NullPointerException("unexpected NPE from size()");
        }

        @Override
        public Iterator<Object> iterator() {
            return Collections.emptyIterator();
        }
    }

    private static Stream<Arguments> normalSizeProvider() {
        return Stream.of(// null‑check branch
        Arguments.of(null, 0), // empty mutable collection
        Arguments.of(new ArrayList<>(), 0), // non‑empty list
        Arguments.of(Arrays.asList(1, 2, 3), 3), // Set implementation
        Arguments.of(new LinkedHashSet<>(Arrays.asList("a", "b")), 2), // custom collection returning a predefined positive size
        Arguments.of(new CustomSizeCollection(5), 5), // custom collection returning a negative size (edge case)
        Arguments.of(new CustomSizeCollection(-1), -1));
    }

    private static Stream<Arguments> additionalSizeProvider() {
        return Stream.of(// large collection (1000 copies)
        Arguments.of(Collections.nCopies(1000, "elem"), 1000), // collection containing only null elements
        Arguments.of(new ArrayList<>(Arrays.asList(null, null, null)), 3), // unmodifiable wrapper
        Arguments.of(Collections.unmodifiableCollection(new ArrayList<>(Arrays.asList(1, 2, 3))), 3), // synchronized wrapper
        Arguments.of(Collections.synchronizedCollection(new ArrayList<>(Arrays.asList("a", "b"))), 2), // subList view (size of the view, not the original list)
        Arguments.of(new ArrayList<>(Arrays.asList(1, 2, 3, 4, 5)).subList(1, 4), 3), // custom collection returning Integer.MAX_VALUE
        Arguments.of(new CustomSizeCollection(Integer.MAX_VALUE), Integer.MAX_VALUE));
    }

    private static Stream<Arguments> exceptionSizeProvider() {
        return Stream.of(Arguments.of(new ThrowingSizeCollection(), UnsupportedOperationException.class), Arguments.of(new IllegalStateSizeCollection(), IllegalStateException.class), Arguments.of(new ConcurrentModificationSizeCollection(), ConcurrentModificationException.class), Arguments.of(new RuntimeSizeCollection(), RuntimeException.class), Arguments.of(new NullPointerSizeCollection(), NullPointerException.class));
    }

    @Test
    @DisplayName("size(null) should return 0")
    void size_nullCollection_returnsZero() {
        // given
        List<Object> nullList = null;
        // when
        int result = CollectionUtilities.size(nullList);
        // then
        assertEquals(0, result, "Size of a null collection must be 0");
    }

    @Test
    @DisplayName("size(empty collection) should return 0")
    void size_emptyCollection_returnsZero() {
        // given
        List<String> emptyList = Collections.emptyList();
        // when
        int result = CollectionUtilities.size(emptyList);
        // then
        assertEquals(0, result, "Size of an empty collection must be 0");
    }

    @Test
    @DisplayName("size(non‑empty List) returns correct element count")
    void size_nonEmptyList_returnsCorrectSize() {
        // given
        List<Integer> numbers = new ArrayList<>();
        numbers.add(10);
        numbers.add(20);
        numbers.add(30);
        // when
        int result = CollectionUtilities.size(numbers);
        // then
        assertEquals(3, result, "Size should match number of elements added");
    }

    @Test
    @DisplayName("size(non‑empty Set) returns correct element count")
    void size_nonEmptySet_returnsCorrectSize() {
        // given
        Set<String> set = new LinkedHashSet<>();
        set.add("alpha");
        set.add("beta");
        set.add("gamma");
        set.add("delta");
        // when
        int result = CollectionUtilities.size(set);
        // then
        assertEquals(4, result, "Size should reflect all distinct elements");
    }

    @Test
    @DisplayName("size with duplicate elements in Set still returns distinct count")
    void size_setWithDuplicates_countsUniqueElements() {
        // given
        Set<String> set = new HashSet<>();
        set.add("x");
        set.add("y");
        // duplicate, ignored by Set
        set.add("x");
        // when
        int result = CollectionUtilities.size(set);
        // then
        assertEquals(2, result, "Set size must count unique elements only");
    }

    @Test
    @DisplayName("size does not modify the supplied collection")
    void size_doesNotMutateCollection() {
        // given
        List<String> original = new ArrayList<>();
        original.add("one");
        original.add("two");
        // defensive copy for later comparison
        List<String> copy = new ArrayList<>(original);
        // when
        CollectionUtilities.size(original);
        // then
        assertEquals(copy, original, "Calling size should not alter the collection contents");
    }

    /**
     * Group 1 – basic and custom collections that simply return an int size.
     */
    @ParameterizedTest(name = "size({0}) → {1}")
    @MethodSource("normalSizeProvider")
    void size_normalCases(Collection<?> col, int expected) {
        assertEquals(expected, CollectionUtilities.size(col), () -> "Expected size " + expected + " but got different value");
    }

    /**
     * Group 2 – additional collections that are larger, contain nulls,
     * are wrapped, or are views.
     */
    @ParameterizedTest(name = "size({0}) → {1}")
    @MethodSource("additionalSizeProvider")
    void size_additionalCases(Collection<?> col, int expected) {
        assertEquals(expected, CollectionUtilities.size(col), () -> "Expected size " + expected + " for collection " + col);
    }

    /**
     * Group 3 – collections whose {@code size()} method throws an exception.
     * The exception must propagate unchanged.
     */
    @ParameterizedTest(name = "size({0}) throws {1}")
    @MethodSource("exceptionSizeProvider")
    void size_exceptionCases(Collection<?> col, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> CollectionUtilities.size(col), () -> "Expected exception " + expectedException.getName() + " was not thrown");
    }
}
