package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CollectionUtilities_hasContent_Test {

    /**
     * A collection that pretends to be non‑empty by always returning {@code false}
     * from {@link #isEmpty()}, even though it contains no elements.
     */
    private static class AlwaysNonEmptyCollection<E> extends AbstractCollection<E> {

        @Override
        public Iterator<E> iterator() {
            // Empty iterator – the collection truly has no elements
            return Collections.emptyIterator();
        }

        @Override
        public int size() {
            return 0;
        }

        @Override
        public boolean isEmpty() {
            // Deliberately lie to the caller
            return false;
        }
    }

    /**
     * A collection whose {@link #isEmpty()} method throws a supplied throwable.
     * Used to verify that {@code CollectionUtilities.hasContent} does not swallow
     * exceptions from the collection implementation.
     */
    private static class ThrowingIsEmptyCollection<E> extends AbstractCollection<E> {

        /**
         * The throwable that {@link #isEmpty()} will re‑throw.
         */
        private final Throwable toThrow;

        ThrowingIsEmptyCollection(Throwable toThrow) {
            this.toThrow = toThrow;
        }

        @Override
        public Iterator<E> iterator() {
            return Collections.emptyIterator();
        }

        @Override
        public int size() {
            return 0;
        }

        @Override
        public boolean isEmpty() {
            // Propagate the configured exception (could be an Error as well)
            if (toThrow instanceof Error) {
                throw (Error) toThrow;
            }
            // toThrow is guaranteed to be a RuntimeException (or subclass) for the test cases
            throw (RuntimeException) toThrow;
        }
    }

    static Stream<Arguments> emptyCollectionProvider() {
        return Stream.of(Arguments.of("new ArrayList<>()", new ArrayList<>()), Arguments.of("Collections.emptySet()", Collections.emptySet()), Arguments.of("new LinkedHashSet<>()", new LinkedHashSet<>()), Arguments.of("Collections.synchronizedList(new ArrayList<>())", Collections.synchronizedList(new ArrayList<>())), Arguments.of("Collections.unmodifiableList(new ArrayList<>())", Collections.unmodifiableList(new ArrayList<>())));
    }

    static Stream<Arguments> nonEmptyCollectionProvider() {
        return Stream.of(Arguments.of("Arrays.asList(1, 2, 3)", Arrays.asList(1, 2, 3)), Arguments.of("new HashSet<>(Arrays.asList(\"a\", \"b\"))", new HashSet<>(Arrays.asList("a", "b"))), Arguments.of("new ArrayList<>(Collections.singletonList(null))", new ArrayList<>(Collections.singletonList(null))), Arguments.of("Collections.synchronizedList(Arrays.asList(1, 2, 3))", Collections.synchronizedList(Arrays.asList(1, 2, 3))), Arguments.of("Collections.unmodifiableList(Arrays.asList(\"x\", \"y\"))", Collections.unmodifiableList(Arrays.asList("x", "y"))), Arguments.of("new ArrayList<>(Collections.nCopies(10000, \"elem\"))", new ArrayList<>(Collections.nCopies(10000, "elem"))), Arguments.of("Arrays.asList(null, null, null)", Arrays.asList(null, null, null)));
    }

    static Stream<Arguments> exceptionThrowingCollectionProvider() {
        return Stream.of(Arguments.of("ThrowingIsEmptyCollection with IllegalStateException", new ThrowingIsEmptyCollection<>(new IllegalStateException("isEmpty failure")), IllegalStateException.class), Arguments.of("ThrowingIsEmptyCollection with UnsupportedOperationException", new ThrowingIsEmptyCollection<>(new UnsupportedOperationException("operation not supported")), UnsupportedOperationException.class), Arguments.of("ThrowingIsEmptyCollection with AssertionError", new ThrowingIsEmptyCollection<>(new AssertionError("assertion error")), AssertionError.class));
    }

    @Test
    void hasContent_NullCollection_ReturnsFalse() {
        // GIVEN
        List<String> nullList = null;
        // WHEN
        boolean result = CollectionUtilities.hasContent(nullList);
        // THEN
        assertFalse(result, "hasContent should return false for a null collection");
    }

    @Test
    void hasContent_EmptyCollection_ReturnsFalse() {
        // GIVEN
        List<Integer> emptyList = Collections.emptyList();
        // WHEN
        boolean result = CollectionUtilities.hasContent(emptyList);
        // THEN
        assertFalse(result, "hasContent should return false for an empty collection");
    }

    @Test
    void hasContent_NonEmptyArrayList_ReturnsTrue() {
        // GIVEN
        List<String> list = new ArrayList<>();
        list.add("element");
        // WHEN
        boolean result = CollectionUtilities.hasContent(list);
        // THEN
        assertTrue(result, "hasContent should return true when the collection contains elements");
    }

    @Test
    void hasContent_NonEmptySet_ReturnsTrue() {
        // GIVEN
        Set<Integer> set = new LinkedHashSet<>();
        set.add(42);
        // WHEN
        boolean result = CollectionUtilities.hasContent(set);
        // THEN
        assertTrue(result, "hasContent should return true for a non‑empty set");
    }

    // ---------- empty collections ----------
    @ParameterizedTest(name = "[{index}] Empty collection: {0}")
    @MethodSource("emptyCollectionProvider")
    void hasContent_EmptyCollections_ReturnsFalse(String description, Collection<?> col) {
        assertFalse(CollectionUtilities.hasContent(col), "Expected false for empty collection: " + description);
    }

    // ---------- non‑empty collections ----------
    @ParameterizedTest(name = "[{index}] Non‑empty collection: {0}")
    @MethodSource("nonEmptyCollectionProvider")
    void hasContent_NonEmptyCollections_ReturnsTrue(String description, Collection<?> col) {
        assertTrue(CollectionUtilities.hasContent(col), "Expected true for non‑empty collection: " + description);
    }

    // ---------- custom collection that overrides isEmpty ----------
    @Test
    void hasContent_CustomCollection_OverridesIsEmpty_ReturnsTrue() {
        // GIVEN
        Collection<String> alwaysNonEmpty = new AlwaysNonEmptyCollection<>();
        // WHEN
        boolean result = CollectionUtilities.hasContent(alwaysNonEmpty);
        // THEN
        assertTrue(result, "A collection that overrides isEmpty() to return false should be considered non‑empty");
    }

    // ---------- collections whose isEmpty() throws exceptions ----------
    @ParameterizedTest(name = "[{index}] Exception throwing collection: {0}")
    @MethodSource("exceptionThrowingCollectionProvider")
    void hasContent_ExceptionThrowingCollection_PropagatesException(String description, Collection<?> col, Class<? extends Throwable> expected) {
        assertThrows(expected, () -> CollectionUtilities.hasContent(col), "Expected " + expected.getSimpleName() + " to be propagated for " + description);
    }
}
