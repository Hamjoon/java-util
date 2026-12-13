package com.cedarsoftware.util;

import java.util.Arrays;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ArrayUtilities_getArraySubset_Test {

    private static Stream<Arguments> validSubsetProvider() {
        return Stream.of(
                // Normal middle subset
                Arguments.of(new Integer[] { 1, 2, 3, 4, 5 }, 1, 4,
                        new Integer[] { 2, 3, 4 },
                        "Extract a normal middle subset from a non‑empty array."),
                // Whole‑array copy
                Arguments.of(new String[] { "a", "b", "c" }, 0, 3,
                        new String[] { "a", "b", "c" },
                        "Subset that spans the whole array should return an identical copy."),
                // First element only
                Arguments.of(new Integer[] { 10, 20, 30, 40 }, 0, 1,
                        new Integer[] { 10 },
                        "Subset containing only the first element."),
                // Last element only
                Arguments.of(new String[] { "x", "y", "z" }, 2, 3,
                        new String[] { "z" },
                        "Subset containing only the last element."),
                // Subset that includes leading nulls
                Arguments.of(new Boolean[] { true, false, true }, 1, 3,
                        new Boolean[] { false, true },
                        "Subset from the second element to the end."),
                // Empty subset when start == end (non‑empty source)
                Arguments.of(new Integer[] { null, 1, null, 2 }, 0, 2,
                        new Integer[] { null, 1 },
                        "Array contains nulls; subset includes a leading null."),
                // Single‑element array, full range
                Arguments.of(new Integer[] { 9, 8, 7 }, 0, 0,
                        new Integer[] {},
                        "Zero‑length subset from a non‑empty array returns an empty array."),
                // Empty subset at the end of the array
                Arguments.of(new String[] { "only" }, 0, 1,
                        new String[] { "only" },
                        "Subset that includes the sole element of a single‑element array."),
                // Start and end equal to array length should yield an empty array
                Arguments.of(new Integer[] { 5, 6, 7 }, 3, 3,
                        new Integer[] {},
                        "Start and end equal to array length should yield an empty array.")
        );
    }

    private static Stream<Arguments> emptySubsetProvider() {
        return Stream.of(
                Arguments.of(new Integer[] { 10, 20, 30 }, 2, 2,
                        "When start equals end, the result is an empty array."),
                Arguments.of(new Integer[] {}, 0, 0,
                        "Subset of an empty source array should also be empty."),
                Arguments.of(new Integer[] { 1, 2, 3 }, 2, 2,
                        "Empty subset when start equals end at the last valid index.")
        );
    }

    private static Stream<Arguments> exceptionProvider() {
        return Stream.of(
                // Negative start index
                Arguments.of(new Integer[] { 1, 2, 3 }, -1, 2,
                        ArrayIndexOutOfBoundsException.class,
                        "Negative start index must cause ArrayIndexOutOfBoundsException."),
                // End index greater than length
                Arguments.of(new Integer[] { 1, 2, 3 }, 1, 5,
                        ArrayIndexOutOfBoundsException.class,
                        "End index larger than array length must cause ArrayIndexOutOfBoundsException."),
                // Start greater than end (both within bounds)
                Arguments.of(new Integer[] { 1, 2, 3 }, 2, 1,
                        IllegalArgumentException.class,
                        "Start greater than end should trigger IllegalArgumentException."),
                // Null source array
                Arguments.of(null, 0, 1,
                        NullPointerException.class,
                        "Passing a null array must result in NullPointerException."),
                // Start index equal to length+1
                Arguments.of(new Integer[] { 1, 2, 3 }, 4, 4,
                        ArrayIndexOutOfBoundsException.class,
                        "Start index equal to length+1 (greater than array length) should throw AIOOB."),
                // Negative end index
                Arguments.of(new Integer[] { 1, 2, 3 }, 0, -1,
                        ArrayIndexOutOfBoundsException.class,
                        "Negative end index must cause ArrayIndexOutOfBoundsException."),
                // Empty array, start > 0
                Arguments.of(new Integer[] {}, 1, 1,
                        ArrayIndexOutOfBoundsException.class,
                        "Empty source array with start index greater than length should throw AIOOB."),
                // Empty array, end > 0
                Arguments.of(new Integer[] {}, 0, 1,
                        ArrayIndexOutOfBoundsException.class,
                        "Empty source array with end index greater than length should throw AIOOB."),
                // Start == length, end < length (IllegalArgumentException)
                Arguments.of(new Integer[] { 1, 2, 3 }, 3, 2,
                        IllegalArgumentException.class,
                        "Start index equal to array length while end index is smaller triggers IllegalArgumentException.")
        );
    }

    /**
     * Creates a new array containing elements from the specified range of the source array.
     *
     * @param array the source array from which to extract elements
     * @param start the initial index of the range, inclusive
     * @param end   the final index of the range, exclusive
     * @param <T>   the component type of the array
     * @return a new array containing the specified range from the original array
     * @throws ArrayIndexOutOfBoundsException if {@code start} or {@code end} are out of bounds
     * @throws IllegalArgumentException        if {@code start} is greater than {@code end}
     * @throws NullPointerException            if the input array is {@code null}
     */
    public static <T> T[] getArraySubset(T[] array, int start, int end) {
        if (array == null) {
            throw new NullPointerException("Source array is null");
        }
        int length = array.length;
        if (start < 0) {
            throw new ArrayIndexOutOfBoundsException("Start index (" + start + ") is negative");
        }
        if (end < 0) {
            throw new ArrayIndexOutOfBoundsException("End index (" + end + ") is negative");
        }
        if (start > length) {
            throw new ArrayIndexOutOfBoundsException("Start index (" + start + ") is greater than array length (" + length + ")");
        }
        if (end > length) {
            throw new ArrayIndexOutOfBoundsException("End index (" + end + ") is greater than array length (" + length + ")");
        }
        if (start > end) {
            throw new IllegalArgumentException("Start index (" + start + ") is greater than end index (" + end + ")");
        }
        return Arrays.copyOfRange(array, start, end);
    }

    @Test
    void subsetMiddleOfArray() {
        Integer[] source = { 1, 2, 3, 4, 5 };
        Integer[] expected = { 2, 3, 4 };
        Integer[] actual = ArrayUtilities.getArraySubset(source, 1, 4);
        assertArrayEquals(expected, actual, "Subset from index 1 to 4 should be {2,3,4}");
    }

    @Test
    void subsetFromStart() {
        String[] source = { "a", "b", "c", "d" };
        String[] expected = { "a", "b" };
        String[] actual = ArrayUtilities.getArraySubset(source, 0, 2);
        assertArrayEquals(expected, actual);
    }

    @Test
    void subsetToEnd() {
        Character[] source = { 'x', 'y', 'z' };
        Character[] expected = { 'y', 'z' };
        Character[] actual = ArrayUtilities.getArraySubset(source, 1, 3);
        assertArrayEquals(expected, actual);
    }

    @Test
    void subsetWholeArray() {
        Long[] source = { 10L, 20L, 30L };
        Long[] actual = ArrayUtilities.getArraySubset(source, 0, source.length);
        assertArrayEquals(source, actual);
        // Ensure a new array instance is created (copy, not the same reference)
        assertNotSame(source, actual);
    }

    @Test
    void emptySubsetWhenStartEqualsEnd() {
        Double[] source = { 1.1, 2.2, 3.3 };
        Double[] actual = ArrayUtilities.getArraySubset(source, 2, 2);
        assertEquals(0, actual.length);
    }

    @Test
    void nullArrayThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> ArrayUtilities.getArraySubset(null, 0, 1));
    }

    @Test
    void startGreaterThanEndThrowsIllegalArgumentException() {
        Integer[] source = { 1, 2, 3 };
        assertThrows(IllegalArgumentException.class, () -> ArrayUtilities.getArraySubset(source, 2, 1));
    }

    @Test
    void startNegativeThrowsArrayIndexOutOfBoundsException() {
        String[] source = { "a", "b" };
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> ArrayUtilities.getArraySubset(source, -1, 1));
    }

    @Test
    void endGreaterThanLengthThrowsArrayIndexOutOfBoundsException() {
        Character[] source = { 'p', 'q' };
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> ArrayUtilities.getArraySubset(source, 0, 3));
    }

    /* --------------------------------------------------------------
     *  Valid subsets (including whole‑array copies)
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("validSubsetProvider")
    <T> void shouldReturnCorrectSubset(T[] source, int start, int end, T[] expected, String description) {
        T[] actual = ArrayUtilities.getArraySubset(source, start, end);
        assertArrayEquals(expected, actual, "Subset does not match expected values");
        // When the range equals the whole array, a new array instance must be created.
        if (start == 0 && end == source.length) {
            assertNotSame(source, actual, "Result should be a copy, not the original reference");
        }
    }

    /* --------------------------------------------------------------
     *  Edge cases that return an empty array
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("emptySubsetProvider")
    <T> void shouldReturnEmptyArrayWhenStartEqualsEnd(T[] source, int start, int end, String description) {
        T[] actual = ArrayUtilities.getArraySubset(source, start, end);
        assertEquals(0, actual.length, description);
    }

    /* --------------------------------------------------------------
     *  Exception cases – illegal arguments
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("exceptionProvider")
    <T> void shouldThrowExpectedException(T[] source, int start, int end,
                                          Class<? extends Throwable> expectedException,
                                          String description) {
        assertThrows(expectedException, () -> ArrayUtilities.getArraySubset(source, start, end), description);
    }
}