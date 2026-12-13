package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConcurrentList_subList_Test {

    /**
     * The list instance used in the tests.
     */
    private List<Integer> list;

    /**
     * Runs before each test method.
     */
    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh ConcurrentList for every test to avoid cross‑test interference.
        list = new ConcurrentList<>();
        list.addAll(Arrays.asList(1, 2, 3, 4, 5));
    }

    /**
     * Runs after each test method.
     */
    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC and ensure no lingering state.
        list = null;
    }

    /**
     * Supplies the index pairs defined in the JSON test case document.
     *
     * @return a stream of arguments: fromIndex, toIndex, description
     */
    private static Stream<Arguments> subListUnsupportedIndices() {
        return Stream.of(// Group: subList throws UnsupportedOperationException
        Arguments.of(0, 5, "normal range (0,5)"), Arguments.of(-1, 3, "negative fromIndex (-1,3)"), Arguments.of(4, 2, "fromIndex > toIndex (4,2)"), Arguments.of(0, Integer.MAX_VALUE, "excessively large toIndex (0,MAX_VALUE)"), // Group: subList throws UnsupportedOperationException - additional cases
        Arguments.of(0, 0, "empty range at start (0,0)"), Arguments.of(5, 5, "empty range at end (5,5)"), Arguments.of(5, 10, "toIndex exceeds size (5,10)"), Arguments.of(-5, -1, "both indices negative (-5,-1)"), Arguments.of(0, -5, "negative toIndex (0,-5)"), Arguments.of(Integer.MIN_VALUE, Integer.MIN_VALUE, "both indices Integer.MIN_VALUE"), Arguments.of(2147483646, 2147483647, "very large but valid bounds (2147483646,2147483647)"));
    }

    /**
     * The {@code subList(int, int)} operation is documented as unsupported for
     * {@link ConcurrentList}. This test verifies that an {@link UnsupportedOperationException}
     * is thrown for a normal range request.
     */
    @Test
    void testSubListThrowsUnsupportedOperationException() {
        assertThrows(UnsupportedOperationException.class, () -> list.subList(1, 4), "subList should throw UnsupportedOperationException");
    }

    /**
     * Even when the list is empty, {@code subList} must still throw the same exception.
     */
    @Test
    void testSubListOnEmptyListThrowsUnsupportedOperationException() {
        List<Integer> empty = new ConcurrentList<>();
        assertThrows(UnsupportedOperationException.class, () -> empty.subList(0, 0), "subList on an empty list should also throw UnsupportedOperationException");
    }

    /**
     * Verify that the exception message matches the one defined in the implementation.
     * This is optional but helps ensure the contract is clear.
     */
    @Test
    void testSubListExceptionMessage() {
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> list.subList(0, 2));
        assertEquals("subList not implemented for ConcurrentList", ex.getMessage(), "Exception message should be as defined in the source");
    }

    /**
     * Parameterized test that exercises a wide range of index combinations.
     * All cases are expected to throw {@link UnsupportedOperationException}
     * regardless of the validity of the indices because the method is deliberately
     * unsupported.
     *
     * @param fromIndex the start index supplied to {@code subList}
     * @param toIndex   the end index supplied to {@code subList}
     * @param description a short description of the scenario (used only for readability)
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("subListUnsupportedIndices")
    void testSubListUnsupportedIndices(int fromIndex, int toIndex, String description) {
        // The list is pre‑populated with five elements; however, the method should ignore
        // any range validation and immediately throw UnsupportedOperationException.
        assertThrows(UnsupportedOperationException.class, () -> list.subList(fromIndex, toIndex), () -> "Expected UnsupportedOperationException for subList(" + fromIndex + ", " + toIndex + "): " + description);
    }
}
