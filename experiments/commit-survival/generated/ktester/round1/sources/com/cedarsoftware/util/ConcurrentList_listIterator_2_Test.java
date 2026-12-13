package com.cedarsoftware.util;

import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConcurrentList_listIterator_2_Test {

    /**
     * Provides all index values defined in the specification together with a flag
     * indicating whether the list should be pre‑populated with three elements.
     *
     * <p>Cases where the index is {@code 1}, {@code 3} or {@code 4} require a
     * non‑empty list (size == 3) to reflect the original test description.
     * All other indices are exercised on an empty list.</p>
     *
     * @return a stream of arguments: {@code index}, {@code prepopulate}
     */
    private static Stream<Arguments> listIteratorArguments() {
        return Stream.of(// Empty‑list scenarios
        Arguments.of(0, false, "listIterator(0) on empty list"), Arguments.of(-1, false, "listIterator(-1) on empty list"), Arguments.of(5, false, "listIterator(5) on empty list"), Arguments.of(Integer.MAX_VALUE, false, "listIterator(Integer.MAX_VALUE) on empty list"), Arguments.of(Integer.MIN_VALUE, false, "listIterator(Integer.MIN_VALUE) on empty list"), Arguments.of(-2, false, "listIterator(-2) on empty list"), // Populated‑list scenarios (list size == 3)
        Arguments.of(1, true, "listIterator(1) on list of size 3"), Arguments.of(3, true, "listIterator(3) on list of size 3"), Arguments.of(4, true, "listIterator(4) on list of size 3"));
    }

    /**
     * Verify that invoking {@code listIterator(int)} on a {@link ConcurrentList}
     * always throws {@link UnsupportedOperationException}, regardless of the
     * supplied index (including negative and out‑of‑range values).
     *
     * @param index        the index supplied to {@code listIterator}
     * @param prepopulate  whether the list should be filled with three elements before the call
     * @param description  a readable description used as the test name
     */
    @ParameterizedTest(name = "{2}")
    @MethodSource("listIteratorArguments")
    void testListIteratorIndexThrowsUnsupportedOperationException(int index, boolean prepopulate, String description) {
        // Arrange
        ConcurrentList<Integer> list = new ConcurrentList<>();
        if (prepopulate) {
            // Populate the list with three distinct elements.
            list.add(10);
            list.add(20);
            list.add(30);
            assertEquals(3, list.size(), "Precondition failed: list should contain exactly three elements");
        }
        // Act & Assert
        UnsupportedOperationException thrown = assertThrows(UnsupportedOperationException.class, () -> list.listIterator(index), description + " should throw UnsupportedOperationException");
        // Optional: verify the exception message is not null (implementation‑specific)
        assertNotNull(thrown.getMessage(), "Exception message should not be null");
    }
}
