package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Constructor;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class CollectionUtilities_isEmpty_Test {

    private List<String> emptyList;

    private List<String> nonEmptyList;

    private Set<Integer> emptySet;

    private Set<Integer> nonEmptySet;

    /**
     * Helper collection that throws a predefined {@link RuntimeException}
     * from its {@code isEmpty()} implementation.
     */
    private static class ExceptionThrowingCollection<E> extends AbstractCollection<E> {

        private final RuntimeException toThrow;

        ExceptionThrowingCollection(Class<? extends RuntimeException> exClass) {
            try {
                Constructor<? extends RuntimeException> ctor = exClass.getDeclaredConstructor();
                ctor.setAccessible(true);
                this.toThrow = ctor.newInstance();
            } catch (Exception e) {
                throw new RuntimeException("Failed to instantiate exception", e);
            }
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
            throw toThrow;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        emptyList = new ArrayList<>();
        nonEmptyList = new ArrayList<>(Arrays.asList("a", "b"));
        emptySet = new HashSet<>();
        nonEmptySet = new HashSet<>(Arrays.asList(1, 2, 3));
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC by clearing references
        emptyList = null;
        nonEmptyList = null;
        emptySet = null;
        nonEmptySet = null;
    }

    /**
     * Supplies a mixture of empty / non‑empty collections, including
     * immutable, unmodifiable, sub‑list views and concurrent collections.
     */
    private static Stream<Arguments> normalCases() {
        return Stream.of(// Branch coverage group
        Arguments.of(null, true, "null reference"), Arguments.of(new ArrayList<>(), true, "empty ArrayList"), Arguments.of(new LinkedHashSet<>(), true, "empty LinkedHashSet"), Arguments.of(Arrays.asList(1, 2, 3), false, "non‑empty list via Arrays.asList"), Arguments.of(new HashSet<>(Collections.singleton("item")), false, "non‑empty HashSet"), // Additional cases group
        Arguments.of(Collections.emptyList(), true, "Collections.emptyList()"), Arguments.of(Collections.emptySet(), true, "Collections.emptySet()"), Arguments.of(Collections.unmodifiableList(new ArrayList<>()), true, "unmodifiable empty ArrayList"), Arguments.of(Collections.unmodifiableList(Arrays.asList("a")), false, "unmodifiable non‑empty list"), Arguments.of(Arrays.asList((Object) null), false, "list containing a single null element"), Arguments.of(new ArrayList<>(Arrays.asList(1, 2, 3)).subList(0, 0), true, "subList with zero elements"), Arguments.of(new ArrayList<>(Arrays.asList(1, 2, 3)).subList(0, 1), false, "subList with one element"), Arguments.of(new CopyOnWriteArrayList<>(), true, "empty CopyOnWriteArrayList"), Arguments.of(new CopyOnWriteArrayList<>(Arrays.asList("x")), false, "non‑empty CopyOnWriteArrayList"));
    }

    /**
     * Supplies collections whose {@code isEmpty()} method throws
     * various unchecked exceptions.
     */
    private static Stream<Arguments> exceptionCases() {
        return Stream.of(Arguments.of(new ExceptionThrowingCollection<>(UnsupportedOperationException.class), UnsupportedOperationException.class, "UnsupportedOperationException from isEmpty()"), Arguments.of(new ExceptionThrowingCollection<>(RuntimeException.class), RuntimeException.class, "RuntimeException from isEmpty()"), Arguments.of(new ExceptionThrowingCollection<>(IllegalStateException.class), IllegalStateException.class, "IllegalStateException from isEmpty()"), Arguments.of(new ExceptionThrowingCollection<>(NullPointerException.class), NullPointerException.class, "NullPointerException from isEmpty()"));
    }

    @Test
    void isEmpty_NullCollection_ReturnsTrue() {
        assertTrue(CollectionUtilities.isEmpty(null), "A null collection should be considered empty");
    }

    @Test
    void isEmpty_EmptyList_ReturnsTrue() {
        assertTrue(CollectionUtilities.isEmpty(emptyList));
    }

    @Test
    void isEmpty_NonEmptyList_ReturnsFalse() {
        assertFalse(CollectionUtilities.isEmpty(nonEmptyList));
    }

    @Test
    void isEmpty_EmptySet_ReturnsTrue() {
        assertTrue(CollectionUtilities.isEmpty(emptySet));
    }

    @Test
    void isEmpty_NonEmptySet_ReturnsFalse() {
        assertFalse(CollectionUtilities.isEmpty(nonEmptySet));
    }

    @Test
    void isEmpty_EmptyCollectionImplementation_ReturnsTrue() {
        Collection<String> col = Collections.emptyList();
        assertTrue(CollectionUtilities.isEmpty(col));
    }

    @Test
    void isEmpty_UnmodifiableEmptyCollection_ReturnsTrue() {
        Collection<Integer> col = Collections.unmodifiableCollection(new ArrayList<>());
        assertTrue(CollectionUtilities.isEmpty(col));
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("normalCases")
    void isEmpty_VariousCollections_ReturnsExpected(Collection<?> col, boolean expected, String description) {
        assertEquals(expected, CollectionUtilities.isEmpty(col), () -> "Failed for case: " + description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("exceptionCases")
    void isEmpty_ExceptionPropagation_ThrowsExpected(Collection<?> col, Class<? extends RuntimeException> expectedException, String description) {
        // The utility method should not catch the exception; it must propagate.
        assertThrows(expectedException, () -> CollectionUtilities.isEmpty(col), () -> "Expected exception not thrown for case: " + description);
    }
}