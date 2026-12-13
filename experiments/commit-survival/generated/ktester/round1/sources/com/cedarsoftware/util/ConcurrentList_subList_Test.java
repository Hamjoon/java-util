package com.cedarsoftware.util;

import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ConcurrentList_subList_Test {

    private List<Integer> list;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh ConcurrentList for each test
        list = new ConcurrentList<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse
        list = null;
    }

    private static Stream<Arguments> provideIndicesForGenericUnsupported() {
        return Stream.of(// equal start/end (empty sub‑list)
        arguments(0, 0), // typical valid range
        arguments(0, 5), // fromIndex > toIndex
        arguments(3, 2), // negative fromIndex
        arguments(-1, 2), // negative toIndex
        arguments(1, -3), // max int as toIndex
        arguments(0, Integer.MAX_VALUE));
    }

    private static Stream<Arguments> provideIndicesForNonEmptyList() {
        return Stream.of(// simple valid range on a non‑empty list
        arguments(0, 1), // empty sub‑list at the end (size == 5)
        arguments(5, 5), // both indices negative
        arguments(-5, -1), // near‑maximum int values
        arguments(Integer.MAX_VALUE - 1, Integer.MAX_VALUE), // fromIndex > toIndex beyond size
        arguments(5, 4), // both indices beyond size
        arguments(4, 5));
    }

    @Test
    void testSubListThrowsUnsupportedOperationException() {
        // Arrange
        list.addAll(Arrays.asList(1, 2, 3, 4, 5));
        // Act & Assert
        assertThrows(UnsupportedOperationException.class, () -> list.subList(1, 4), "subList should throw UnsupportedOperationException");
    }

    @Test
    void testSubListOnWrappedListThrowsUnsupportedOperationException() {
        // Arrange: wrap an existing mutable list
        List<Integer> backing = new ArrayList<>(Arrays.asList(10, 20, 30, 40));
        List<Integer> wrapped = new ConcurrentList<>(backing);
        // Act & Assert
        assertThrows(UnsupportedOperationException.class, () -> wrapped.subList(0, 2), "subList on a ConcurrentList created with a backing list should also throw");
    }

    @Test
    void testSubListWithInvalidIndicesStillThrowsUnsupportedOperationException() {
        // Arrange
        list.addAll(Arrays.asList(1, 2, 3));
        // Even though indices are out of bounds, the method should fail fast with the
        // same UnsupportedOperationException rather than an IndexOutOfBoundsException.
        assertThrows(UnsupportedOperationException.class, () -> list.subList(-1, 10), "subList with invalid indices should still throw UnsupportedOperationException");
    }

    /**
     * Group 1 – generic subList calls that must always throw.
     */
    @ParameterizedTest(name = "[{index}] subList({0}, {1}) → UnsupportedOperationException")
    @MethodSource("provideIndicesForGenericUnsupported")
    void testSubListAlwaysThrowsUnsupported(int fromIndex, int toIndex) {
        // No need to populate the list – the contract is independent of state.
        assertThrows(UnsupportedOperationException.class, () -> list.subList(fromIndex, toIndex), () -> String.format("subList(%d,%d) should throw UnsupportedOperationException", fromIndex, toIndex));
    }

    /**
     * Group 2 – subList calls on a *non‑empty* list; still must throw.
     */
    @ParameterizedTest(name = "[{index}] subList({0}, {1}) on non‑empty list → UnsupportedOperationException")
    @MethodSource("provideIndicesForNonEmptyList")
    void testSubListOnNonEmptyListThrowsUnsupported(int fromIndex, int toIndex) {
        // Populate the list with a few elements to simulate a realistic state.
        list.addAll(Arrays.asList(10, 20, 30, 40, 50));
        assertThrows(UnsupportedOperationException.class, () -> list.subList(fromIndex, toIndex), () -> String.format("subList(%d,%d) on a non‑empty list should throw UnsupportedOperationException", fromIndex, toIndex));
    }

    /**
     * Group 3 – verify the exception message matches the implementation.
     */
    @Test
    void testSubListExceptionMessage() {
        // Arrange: any list content is fine.
        list.addAll(Arrays.asList(1, 2, 3, 4));
        // Act
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> list.subList(2, 4), "subList should throw UnsupportedOperationException with a specific message");
        // Assert
        assertEquals("subList not implemented for ConcurrentList", ex.getMessage(), "Exception message should match the implementation detail");
    }
}