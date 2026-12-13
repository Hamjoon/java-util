package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.util.stream.Stream;
import java.util.ConcurrentModificationException;

class ConcurrentList_containsAll_Test {

    private ConcurrentList<Integer> list;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh list for each test to avoid cross‑test interference
        list = new ConcurrentList<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the list in case a test mutates it and an unexpected
        // reference is retained (not strictly required but keeps the pattern clear)
        list.clear();
    }

    private static Stream<Arguments> basicCases() {
        return Stream.of(// ConcurrentList is empty, argument collection is empty → true
        Arguments.of(Collections.emptyList(), Collections.emptyList(), true, "Empty list & empty collection should return true"), // ConcurrentList is empty, argument collection has an element → false
        Arguments.of(Collections.emptyList(), Collections.singletonList(1), false, "Empty list & non‑empty collection should return false"), // List holds [1,2,3], argument is a subset [2,3] → true
        Arguments.of(Arrays.asList(1, 2, 3), Arrays.asList(2, 3), true, "Subset collection should return true"), // List holds [1,2,3], argument contains a missing element [4] → false
        Arguments.of(Arrays.asList(1, 2, 3), Collections.singletonList(4), false, "Collection with element not present should return false"));
    }

    private static Stream<Arguments> nullAndEmptyEdgeCases() {
        return Stream.of(// List contains a null, argument collection contains only null → true
        Arguments.of(Arrays.asList(1, null, 3), Collections.singletonList(null), true, "List with null & collection [null] should return true"), // List contains a single null, argument collection is empty → true
        Arguments.of(Collections.singletonList(null), Collections.emptyList(), true, "List with null & empty collection should return true"), // List has no nulls, argument collection contains null → false
        Arguments.of(Arrays.asList(1, 2, 3), Collections.singletonList(null), false, "List without null & collection [null] should return false"));
    }

    @Test
    void containsAllReturnsTrueWhenAllElementsPresent() {
        // given
        list.addAll(Arrays.asList(1, 2, 3, 4, 5));
        // when
        boolean result = list.containsAll(Arrays.asList(2, 4));
        // then
        assertTrue(result, "containsAll should return true when the list contains every element of the collection");
    }

    @Test
    void containsAllReturnsFalseWhenAnyElementMissing() {
        // given
        list.addAll(Arrays.asList(10, 20, 30));
        // when
        boolean result = list.containsAll(Arrays.asList(20, 40));
        // then
        assertFalse(result, "containsAll should return false when at least one element of the collection is missing");
    }

    @Test
    void containsAllWithEmptyCollectionAlwaysTrue() {
        // given
        list.addAll(Arrays.asList(5, 6, 7));
        // when
        boolean result = list.containsAll(Collections.emptyList());
        // then
        assertTrue(result, "containsAll should return true for an empty collection regardless of list contents");
    }

    @Test
    void containsAllOnEmptyListReturnsTrueOnlyForEmptyCollection() {
        // given: list is empty (created in @BeforeEach)
        // when & then
        assertTrue(list.containsAll(Collections.emptyList()), "An empty list should report true for containsAll with an empty collection");
        assertFalse(list.containsAll(Arrays.asList(1)), "An empty list should report false for containsAll with a non‑empty collection");
    }

    @Test
    void containsAllHandlesNullElementsIfUnderlyingListAllowsThem() {
        // given
        list.addAll(Arrays.asList(1, null, 3));
        // when
        boolean result = list.containsAll(Arrays.asList(null, 3));
        // then
        assertTrue(result, "containsAll should correctly handle null elements present in the list");
    }

    @Test
    void containsAllThrowsNullPointerExceptionWhenArgumentIsNull() {
        // given
        list.addAll(Arrays.asList(1, 2, 3));
        // when / then
        assertThrows(NullPointerException.class, () -> list.containsAll(null), "containsAll should throw NullPointerException when the supplied collection is null");
    }

    /* --------------------------------------------------------------
     *  Parameterized tests for the "Basic Cases" group
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{3}")
    @MethodSource("basicCases")
    void containsAllBasicCases(List<Integer> initialElements, Collection<?> c, boolean expected, String description) {
        // given
        list.addAll(initialElements);
        // when
        boolean result = list.containsAll(c);
        // then
        assertEquals(expected, result, description);
    }

    /* --------------------------------------------------------------
     *  Parameterized tests for the "Null and Empty Edge Cases" group
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{3}")
    @MethodSource("nullAndEmptyEdgeCases")
    void containsAllNullAndEmptyEdgeCases(List<Integer> initialElements, Collection<?> c, boolean expected, String description) {
        // given
        list.addAll(initialElements);
        // when
        boolean result = list.containsAll(c);
        // then
        assertEquals(expected, result, description);
    }

    /* --------------------------------------------------------------
     *  Tests for iterator‑exception propagation
     * -------------------------------------------------------------- */
    @Test
    void containsAllPropagatesRuntimeExceptionFromArgumentCollection() {
        // given a collection whose iterator throws RuntimeException
        @SuppressWarnings("unchecked")
        Collection<Integer> badCollection = Mockito.mock(Collection.class);
        @SuppressWarnings("unchecked")
        Iterator<Integer> badIterator = Mockito.mock(Iterator.class);
        Mockito.when(badCollection.iterator()).thenReturn(badIterator);
        Mockito.when(badIterator.hasNext()).thenThrow(new RuntimeException("Iterator failure"));
        // when / then
        RuntimeException ex = assertThrows(RuntimeException.class, () -> list.containsAll(badCollection), "containsAll should propagate RuntimeException thrown by the argument collection");
        assertEquals("Iterator failure", ex.getMessage());
    }

    @Test
    void containsAllPropagatesConcurrentModificationExceptionFromArgumentCollection() {
        // given a collection whose iterator throws ConcurrentModificationException
        @SuppressWarnings("unchecked")
        Collection<Integer> badCollection = Mockito.mock(Collection.class);
        @SuppressWarnings("unchecked")
        Iterator<Integer> badIterator = Mockito.mock(Iterator.class);
        Mockito.when(badCollection.iterator()).thenReturn(badIterator);
        Mockito.when(badIterator.hasNext()).thenThrow(new ConcurrentModificationException("CMOD"));
        // when / then
        ConcurrentModificationException ex = assertThrows(ConcurrentModificationException.class, () -> list.containsAll(badCollection), "containsAll should propagate ConcurrentModificationException thrown by the argument collection");
        assertEquals("CMOD", ex.getMessage());
    }
}
