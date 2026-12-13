package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConcurrentList_subList_Test {

    /**
     * Supplies all argument combinations extracted from the provided JSON.
     *
     * @return a stream of {@link Arguments} containing fromIndex, toIndex and a description.
     */
    private static Stream<Arguments> subListUnsupportedArguments() {
        return Stream.of(// ----- Group: subList throws UnsupportedOperationException for any arguments -----
        Arguments.of(0, 0, "Empty range (0,0) on a non‑empty list"), Arguments.of(0, 5, "Typical valid range (0,5)"), Arguments.of(-1, 3, "Negative fromIndex (-1,3)"), Arguments.of(3, -1, "Negative toIndex (3,-1)"), Arguments.of(5, 3, "fromIndex > toIndex (5,3)"), Arguments.of(Integer.MAX_VALUE, Integer.MAX_VALUE, "Both indices at Integer.MAX_VALUE"), // ----- Group: subList throws UnsupportedOperationException for various argument edge cases -----
        Arguments.of(2, 2, "Empty sub‑range not at start (2,2)"), Arguments.of(0, Integer.MAX_VALUE, "Extremely large toIndex (0,Integer.MAX_VALUE)"), Arguments.of(Integer.MAX_VALUE - 1, Integer.MAX_VALUE, "Near‑max indices (MAX_VALUE‑1,MAX_VALUE)"), Arguments.of(Integer.MIN_VALUE, Integer.MIN_VALUE, "Both indices at Integer.MIN_VALUE"), Arguments.of(Integer.MIN_VALUE, 0, "Negative fromIndex with zero toIndex"), Arguments.of(0, Integer.MIN_VALUE, "Zero fromIndex with negative toIndex"), Arguments.of(5, 5, "Empty range at size boundary (5,5)"), Arguments.of(5, 6, "fromIndex == size, toIndex one beyond size (5,6)"), Arguments.of(3, 3, "Empty range in middle (3,3)"), Arguments.of(2, 4, "Typical valid sub‑range (2,4)"), Arguments.of(-5, -10, "Both negative, fromIndex > toIndex (-5,-10)"), Arguments.of(10, 8, "Both beyond typical size, fromIndex > toIndex (10,8)"), Arguments.of(-1, -1, "Empty range with both indices negative (-1,-1)"), // ----- Group: subList throws UnsupportedOperationException for additional argument combos -----
        Arguments.of(Integer.MAX_VALUE - 1, Integer.MAX_VALUE - 1, "Both indices equal near Integer.MAX_VALUE"), Arguments.of(Integer.MIN_VALUE + 1, Integer.MIN_VALUE + 1, "Both indices equal near Integer.MIN_VALUE"), Arguments.of(0, 1, "Small positive range (0,1)"), Arguments.of(1, 0, "fromIndex greater than toIndex with small values (1,0)"), Arguments.of(-2, -1, "Both negative with fromIndex < toIndex (-2,-1)"), Arguments.of(Integer.MIN_VALUE, Integer.MAX_VALUE, "Extreme opposite bounds (MIN_VALUE,MAX_VALUE)"), Arguments.of(Integer.MAX_VALUE, 0, "fromIndex at MAX_VALUE, toIndex zero"));
    }

    /**
     * Verifies that {@code subList(int, int)} on a freshly created
     * {@link ConcurrentList} (stand‑alone mode) throws
     * {@link UnsupportedOperationException}.
     */
    @Test
    void subListThrowsUnsupportedOperationException_Standalone() {
        List<Integer> list = new ConcurrentList<>();
        list.addAll(Arrays.asList(10, 20, 30, 40, 50));
        assertThrows(UnsupportedOperationException.class, () -> list.subList(1, 3), "subList should throw UnsupportedOperationException for ConcurrentList");
    }

    /**
     * Verifies that {@code subList(int, int)} on a {@code ConcurrentList}
     * that wraps an existing list also throws {@link UnsupportedOperationException}.
     */
    @Test
    void subListThrowsUnsupportedOperationException_Wrapper() {
        List<Integer> backing = new ArrayList<>(Arrays.asList(1, 2, 3, 4, 5));
        List<Integer> list = new ConcurrentList<>(backing);
        assertThrows(UnsupportedOperationException.class, () -> list.subList(0, 2), "subList should throw UnsupportedOperationException even when ConcurrentList wraps another list");
    }

    /**
     * Additional sanity check: the exception is thrown regardless of the
     * indices supplied (including edge cases such as equal indices or
     * indices beyond the current size). The method should still throw the
     * same exception type without inspecting the arguments.
     */
    @Test
    void subListThrowsForVariousRanges() {
        List<Integer> list = new ConcurrentList<>();
        list.addAll(Arrays.asList(1, 2, 3));
        // equal indices – would normally return an empty list
        assertThrows(UnsupportedOperationException.class, () -> list.subList(1, 1));
        // fromIndex greater than toIndex – illegal range in a normal list
        assertThrows(UnsupportedOperationException.class, () -> list.subList(3, 2));
        // toIndex beyond current size – would normally cause IndexOutOfBoundsException
        assertThrows(UnsupportedOperationException.class, () -> list.subList(0, 10));
    }

    /**
     * Parameterized test that runs through the exhaustive matrix of
     * argument combinations supplied in the JSON specification.
     *
     * @param fromIndex   the start index passed to {@code subList}
     * @param toIndex     the end index passed to {@code subList}
     * @param description textual description of the scenario (used as display name)
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("subListUnsupportedArguments")
    void subListAlwaysThrowsUnsupportedOperationException(int fromIndex, int toIndex, String description) {
        // Populate the list with a reasonable number of elements so that
        // any “normal” range would be valid if the method were implemented.
        List<Integer> list = new ConcurrentList<>();
        list.addAll(Arrays.asList(0, 1, 2, 3, 4, 5, 6, 7, 8, 9));
        // The contract of ConcurrentList is to always throw UnsupportedOperationException,
        // regardless of the arguments, therefore we simply assert that.
        assertThrows(UnsupportedOperationException.class, () -> list.subList(fromIndex, toIndex), () -> "Expected UnsupportedOperationException for subList(" + fromIndex + ", " + toIndex + "): " + description);
    }
}
