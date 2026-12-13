package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CollectionUtilities_isEmpty_Test {

    /**
     * Helper collection that throws a predefined exception when {@code isEmpty()} is called.
     *
     * @param <T> element type (unused, as the collection is always empty)
     */
    private static class ThrowingCollection<T> extends AbstractCollection<T> {

        /**
         * The exception (or error) that should be thrown by {@link #isEmpty()}.
         */
        private final Throwable exceptionToThrow;

        ThrowingCollection(Throwable exceptionToThrow) {
            this.exceptionToThrow = exceptionToThrow;
        }

        @Override
        public Iterator<T> iterator() {
            return Collections.emptyIterator();
        }

        @Override
        public int size() {
            return 0;
        }

        @Override
        public boolean isEmpty() {
            // The original contract of Collection.isEmpty() does not allow checked exceptions.
            // All supplied exceptions are unchecked (RuntimeException or Error), so we re‑throw them
            // appropriately. If a checked exception somehow slips through, wrap it in a RuntimeException.
            if (exceptionToThrow instanceof RuntimeException) {
                throw (RuntimeException) exceptionToThrow;
            } else if (exceptionToThrow instanceof Error) {
                throw (Error) exceptionToThrow;
            } else {
                throw new RuntimeException(exceptionToThrow);
            }
        }
    }

    /**
     * Supplies a wide range of collections (including null) together with the
     * expected result of {@link CollectionUtilities#isEmpty(Collection)}.
     */
    static Stream<Arguments> provideCollectionsForIsEmpty() {
        return Stream.of(// null reference
        Arguments.of(null, true, "null collection should be considered empty"), // Empty concrete collections
        Arguments.of(new ArrayList<>(), true, "empty ArrayList"), Arguments.of(new LinkedHashSet<>(), true, "empty LinkedHashSet"), Arguments.of(new LinkedList<>(), true, "empty LinkedList"), Arguments.of(new HashSet<>(), true, "empty HashSet"), Arguments.of(new TreeSet<>(), true, "empty TreeSet"), Arguments.of(new Vector<>(), true, "empty Vector"), Arguments.of(Collections.emptyList(), true, "Collections.emptyList()"), Arguments.of(Collections.emptySet(), true, "Collections.emptySet()"), Arguments.of(Collections.emptyNavigableSet(), true, "Collections.emptyNavigableSet()"), Arguments.of(Collections.emptySortedSet(), true, "Collections.emptySortedSet()"), Arguments.of(Collections.synchronizedList(new ArrayList<>()), true, "empty synchronized List wrapper"), Arguments.of(Collections.unmodifiableSet(new HashSet<>()), true, "empty unmodifiable Set wrapper"), // Non‑empty collections
        Arguments.of(Arrays.asList(1, 2, 3), false, "non‑empty List (ArrayList) with elements"), Arguments.of(new HashSet<>(Arrays.asList("a", "b")), false, "non‑empty HashSet with elements"), Arguments.of(Arrays.asList((Object) null), false, "List containing a single null element is non‑empty"), Arguments.of(new ArrayList<>(Arrays.asList(1, null, 3)), false, "List with mixed null and non‑null elements is non‑empty"), Arguments.of(new ConcurrentLinkedQueue<>(), true, "empty ConcurrentLinkedQueue (concurrent collection)"), // View / sub‑list that is empty
        Arguments.of(new ArrayList<>(Arrays.asList(1, 2, 3)).subList(0, 0), true, "empty subList view of a non‑empty List"), // Custom collection that overrides isEmpty() to return false despite size 0
        Arguments.of(new AbstractCollection<Object>() {

            @Override
            public Iterator<Object> iterator() {
                return Collections.emptyIterator();
            }

            @Override
            public int size() {
                return 0;
            }

            @Override
            public boolean isEmpty() {
                // Deliberately lie about emptiness
                return false;
            }
        }, false, "custom collection overrides isEmpty() to false"));
    }

    /**
     * Supplies collections whose {@code isEmpty()} method throws a specific exception.
     */
    static Stream<Arguments> provideThrowingCollections() {
        return Stream.of(Arguments.of(new ThrowingCollection<>(new NullPointerException("isEmpty NPE")), NullPointerException.class, "isEmpty propagates NullPointerException"), Arguments.of(new ThrowingCollection<>(new IllegalStateException("illegal state")), IllegalStateException.class, "isEmpty propagates IllegalStateException"), Arguments.of(new ThrowingCollection<>(new UnsupportedOperationException("unsupported")), UnsupportedOperationException.class, "isEmpty propagates UnsupportedOperationException"), Arguments.of(new ThrowingCollection<>(new RuntimeException("generic runtime")), RuntimeException.class, "isEmpty propagates RuntimeException"), Arguments.of(new ThrowingCollection<>(new AssertionError("serious error")), AssertionError.class, "isEmpty propagates Error (AssertionError)"));
    }

    @Test
    @DisplayName("isEmpty returns true when collection is null")
    void givenNullCollection_whenIsEmpty_thenTrue() {
        // given
        List<String> nullList = null;
        // when
        boolean result = CollectionUtilities.isEmpty(nullList);
        // then
        assertTrue(result, "Expected isEmpty(null) to return true");
    }

    @Test
    @DisplayName("isEmpty returns true for an empty List")
    void givenEmptyList_whenIsEmpty_thenTrue() {
        // given
        List<Integer> emptyList = Collections.emptyList();
        // when
        boolean result = CollectionUtilities.isEmpty(emptyList);
        // then
        assertTrue(result, "Expected isEmpty(empty List) to return true");
    }

    @Test
    @DisplayName("isEmpty returns true for an empty Set")
    void givenEmptySet_whenIsEmpty_thenTrue() {
        // given
        Set<String> emptySet = Collections.emptySet();
        // when
        boolean result = CollectionUtilities.isEmpty(emptySet);
        // then
        assertTrue(result, "Expected isEmpty(empty Set) to return true");
    }

    @Test
    @DisplayName("isEmpty returns false for a non‑empty List")
    void givenNonEmptyList_whenIsEmpty_thenFalse() {
        // given
        List<String> list = new ArrayList<>();
        list.add("element");
        // when
        boolean result = CollectionUtilities.isEmpty(list);
        // then
        assertFalse(result, "Expected isEmpty(non‑empty List) to return false");
    }

    @Test
    @DisplayName("isEmpty returns false for a non‑empty Set")
    void givenNonEmptySet_whenIsEmpty_thenFalse() {
        // given
        Set<Integer> set = new HashSet<>();
        set.add(42);
        // when
        boolean result = CollectionUtilities.isEmpty(set);
        // then
        assertFalse(result, "Expected isEmpty(non‑empty Set) to return false");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideCollectionsForIsEmpty")
    @DisplayName("isEmpty returns expected boolean for various collection types")
    void givenCollection_whenIsEmpty_thenExpectedResult(Collection<?> col, boolean expected, String description) {
        // when
        boolean result = CollectionUtilities.isEmpty(col);
        // then
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideThrowingCollections")
    @DisplayName("isEmpty propagates exceptions thrown by collection.isEmpty()")
    void givenThrowingCollection_whenIsEmpty_thenExceptionPropagated(Collection<?> col, Class<? extends Throwable> expectedException, String description) {
        // then
        assertThrows(expectedException, () -> CollectionUtilities.isEmpty(col), description);
    }
}
