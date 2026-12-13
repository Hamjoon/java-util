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
class ConcurrentSet_containsAll_Test {

    private ConcurrentSet<Integer> intSet;

    private ConcurrentSet<String> stringSet;

    /**
     * A collection whose iterator throws {@link IllegalStateException}
     * when {@code next()} is called.
     */
    private static class IteratorExceptionCollection<E> extends AbstractCollection<E> {

        @Override
        public Iterator<E> iterator() {
            return new Iterator<E>() {

                @Override
                public boolean hasNext() {
                    // pretend there is an element
                    return true;
                }

                @Override
                public E next() {
                    throw new IllegalStateException("iterator exception");
                }
            };
        }

        @Override
        public int size() {
            return 1;
        }
    }

    /**
     * A collection whose iterator throws {@link ConcurrentModificationException}
     * when {@code next()} is called.
     */
    private static class ConcurrentModificationExceptionCollection<E> extends AbstractCollection<E> {

        @Override
        public Iterator<E> iterator() {
            return new Iterator<E>() {

                @Override
                public boolean hasNext() {
                    return true;
                }

                @Override
                public E next() {
                    throw new ConcurrentModificationException("concurrent modification");
                }
            };
        }

        @Override
        public int size() {
            return 1;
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
        // Clear the sets in case a test leaves data behind (good practice)
        if (intSet != null) {
            intSet.clear();
        }
        if (stringSet != null) {
            stringSet.clear();
        }
    }

    /* --------------------------------------------------------------
     *  Parameterized normal‑behaviour tests (no exceptions)
     * -------------------------------------------------------------- */
    private static Stream<Arguments> normalCasesProvider() {
        return Stream.of(// Empty collection – vacuous truth
        Arguments.of(// set contents
        List.of(1, 2, 3), // query
        Collections.emptyList(), true, "Empty collection – should return true"), // All elements present
        Arguments.of(List.of("a", "b", "c"), List.of("a", "c"), true, "All elements present – should return true"), // Missing element
        Arguments.of(List.of("a", "b"), List.of("a", "x"), false, "Missing element – should return false"), // Null element present in both set and query
        Arguments.of(Arrays.asList("a", null, "b"), Arrays.asList(null, "a"), true, "Null present in both – should return true"), // Null element missing from set
        Arguments.of(Arrays.asList("x", "y"), Arrays.asList(null, "x"), false, "Null missing from set – should return false"), // Duplicate elements in query, all present
        Arguments.of(List.of(1, 2, 3), List.of(2, 2, 3), true, "Duplicate query elements – should return true"));
    }

    @Test
    void containsAll_AllElementsPresent_ReturnsTrue() {
        // given
        intSet.addAll(Arrays.asList(1, 2, 3, 4, 5));
        Collection<Integer> query = Arrays.asList(2, 4, 5);
        // when
        boolean result = intSet.containsAll(query);
        // then
        assertTrue(result, "containsAll should return true when every element of the collection is present");
        // ensure the set was not modified
        assertEquals(5, intSet.size(), "Set size must remain unchanged after containsAll");
    }

    @Test
    void containsAll_MissingElement_ReturnsFalse() {
        // given
        intSet.addAll(Arrays.asList(10, 20, 30));
        // 40 is not in the set
        Collection<Integer> query = Arrays.asList(10, 40);
        // when
        boolean result = intSet.containsAll(query);
        // then
        assertFalse(result, "containsAll should return false when at least one element is missing");
        assertEquals(3, intSet.size(), "Set size must remain unchanged after containsAll");
    }

    @Test
    void containsAll_EmptyCollection_ReturnsTrue() {
        // given
        intSet.addAll(Arrays.asList(7, 8, 9));
        Collection<Integer> empty = Collections.emptyList();
        // when
        boolean result = intSet.containsAll(empty);
        // then
        assertTrue(result, "containsAll should return true for an empty collection (vacuous truth)");
        assertEquals(3, intSet.size(), "Set size must remain unchanged after containsAll");
    }

    @Test
    void containsAll_CollectionWithNull_ElementPresent_ReturnsTrue() {
        // given
        stringSet.addAll(Arrays.asList("a", null, "b"));
        Collection<String> query = Arrays.asList(null, "a");
        // when
        boolean result = stringSet.containsAll(query);
        // then
        assertTrue(result, "containsAll should correctly handle null elements when they are present");
        assertEquals(3, stringSet.size(), "Set size must remain unchanged after containsAll");
    }

    @Test
    void containsAll_CollectionWithNull_ElementMissing_ReturnsFalse() {
        // given
        stringSet.addAll(Arrays.asList("x", "y"));
        Collection<String> query = Arrays.asList(null, "x");
        // when
        boolean result = stringSet.containsAll(query);
        // then
        assertFalse(result, "containsAll should return false when null is queried but not present");
        assertEquals(2, stringSet.size(), "Set size must remain unchanged after containsAll");
    }

    @Test
    void containsAll_DuplicateElementsInQuery_IgnoredInLogic_ReturnsTrueIfAllUniquePresent() {
        // given
        intSet.addAll(Arrays.asList(1, 2, 3));
        // duplicates in the collection
        Collection<Integer> query = Arrays.asList(2, 2, 3);
        // when
        boolean result = intSet.containsAll(query);
        // then
        assertTrue(result, "containsAll should treat duplicates in the argument collection correctly");
        assertEquals(3, intSet.size(), "Set size must remain unchanged after containsAll");
    }

    @Test
    void containsAll_QueryIsSameInstanceAsSet_ReturnsTrue() {
        // given
        Set<Integer> backingSet = new HashSet<>(Arrays.asList(5, 6, 7));
        ConcurrentSet<Integer> set = new ConcurrentSet<>(backingSet);
        // when
        boolean result = set.containsAll(backingSet);
        // then
        assertTrue(result, "containsAll should return true when the argument collection is the same as the set's contents");
        assertEquals(3, set.size(), "Set size must remain unchanged after containsAll");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("normalCasesProvider")
    void containsAll_NormalBehaviour(List<?> setElements, Collection<?> query, boolean expected, String description) {
        // Arrange: populate the appropriate set instance based on element type
        if (!setElements.isEmpty() && setElements.get(0) instanceof Integer) {
            @SuppressWarnings("unchecked")
            Collection<Integer> ints = (Collection<Integer>) setElements;
            intSet.addAll(ints);
            boolean result = intSet.containsAll(query);
            assertEquals(expected, result, description);
            assertEquals(ints.size(), intSet.size(), "Set size must remain unchanged after containsAll");
        } else {
            @SuppressWarnings("unchecked")
            Collection<String> strs = (Collection<String>) setElements;
            stringSet.addAll(strs);
            boolean result = stringSet.containsAll(query);
            assertEquals(expected, result, description);
            assertEquals(strs.size(), stringSet.size(), "Set size must remain unchanged after containsAll");
        }
    }

    /* --------------------------------------------------------------
     *  Null argument collection – should throw NullPointerException
     * -------------------------------------------------------------- */
    @Test
    void containsAll_NullCollection_ThrowsNPE() {
        // given
        intSet.addAll(Arrays.asList(1, 2, 3));
        // when / then
        assertThrows(NullPointerException.class, () -> intSet.containsAll(null), "Passing a null collection must throw NullPointerException");
        assertEquals(3, intSet.size(), "Set size must remain unchanged after exception");
    }

    /* --------------------------------------------------------------
     *  Iterator that throws IllegalStateException during iteration
     * -------------------------------------------------------------- */
    @Test
    void containsAll_IteratorThrowsIllegalStateException_Propagates() {
        // given
        intSet.addAll(Arrays.asList(1, 2, 3));
        Collection<Integer> badCollection = new IteratorExceptionCollection<>();
        // when / then
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> intSet.containsAll(badCollection), "Iterator throwing IllegalStateException must be propagated");
        assertEquals("iterator exception", ex.getMessage());
        assertEquals(3, intSet.size(), "Set size must remain unchanged after exception");
    }

    /* --------------------------------------------------------------
     *  Iterator that throws ConcurrentModificationException
     * -------------------------------------------------------------- */
    @Test
    void containsAll_IteratorThrowsConcurrentModificationException_Propagates() {
        // given
        intSet.addAll(Arrays.asList(1, 2, 3));
        Collection<Integer> badCollection = new ConcurrentModificationExceptionCollection<>();
        // when / then
        assertThrows(ConcurrentModificationException.class, () -> intSet.containsAll(badCollection), "ConcurrentModificationException must be propagated");
        assertEquals(3, intSet.size(), "Set size must remain unchanged after exception");
    }

    /* --------------------------------------------------------------
     *  ClassCastException when element types are incompatible
     * -------------------------------------------------------------- */
    @Test
    void containsAll_ClassCastException_Propagates() {
        // given
        intSet.addAll(Arrays.asList(1, 2, 3));
        Collection<String> wrongType = Arrays.asList("stringElement");
        // when / then
        assertThrows(ClassCastException.class, () -> intSet.containsAll(wrongType), "Supplying a collection with incompatible element types must throw ClassCastException");
        assertEquals(3, intSet.size(), "Set size must remain unchanged after exception");
    }

    /* --------------------------------------------------------------
     *  Additional scenario: set is empty but query is non‑empty
     * -------------------------------------------------------------- */
    @Test
    void containsAll_EmptySet_NonEmptyQuery_ReturnsFalse() {
        // given
        // intSet is empty
        Collection<Integer> query = Arrays.asList(5, 6);
        // when
        boolean result = intSet.containsAll(query);
        // then
        assertFalse(result, "Empty set cannot contain any elements – should return false");
        assertEquals(0, intSet.size(), "Set size must remain unchanged after containsAll");
    }
}