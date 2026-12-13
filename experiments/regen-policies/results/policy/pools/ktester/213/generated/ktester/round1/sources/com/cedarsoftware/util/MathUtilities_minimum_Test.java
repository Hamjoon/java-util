package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class MathUtilities_minimum_Test {

    /**
     * Supplies the arguments for {@link #minimum_long_parameterized(long[], Object, String)}.
     *
     * <p>
     * The data mirrors the JSON payload supplied in the task description.
     * Null handling is expressed by passing {@code null} as the array reference.
     * </p>
     */
    private static Stream<Arguments> minimumLongProvider() {
        return Stream.of(// --- group: minimum_long -------------------------------------------------
        Arguments.of(new long[] { 42L }, 42L, "Single element array should return the element itself."), Arguments.of(new long[] { 5L, 3L, 9L, 1L, 7L }, 1L, "Multiple elements with the minimum value at the end of the array."), Arguments.of(new long[] { 10L, -4L, 2L, -4L, 8L }, -4L, "Multiple elements with duplicate minimum values; should return the duplicate minimum."), Arguments.of(new long[] { 0L, 0L, 0L, 0L }, 0L, "All elements are equal; the method should return that common value."), Arguments.of(new long[] { Long.MAX_VALUE, -123456789L, 500L, Long.MIN_VALUE }, Long.MIN_VALUE, "Array contains Long.MAX_VALUE and Long.MIN_VALUE; the minimum should be Long.MIN_VALUE."), Arguments.of(new long[] { 100L, 200L, 300L, 400L, 500L }, 100L, "Minimum value is at the beginning of the array."), Arguments.of(new long[] {}, ArrayIndexOutOfBoundsException.class, "Empty array should cause an ArrayIndexOutOfBoundsException because the method accesses values[0] without checking length."), Arguments.of(new long[] { -1L, -2L, -3L, -4L, -5L, -6L, -7L, -8L, -9L, -10L }, -10L, "Large array of descending negative numbers; verifies loop processes many iterations correctly."), // --- group: minimum_long_additional ------------------------------------
        Arguments.of(new long[] { -5L, 10L }, -5L, "Two‑element array where the first element is the minimum."), Arguments.of(new long[] { 10L, -5L }, -5L, "Two‑element array where the second element is the minimum."), Arguments.of(new long[] { Long.MAX_VALUE }, Long.MAX_VALUE, "Single element array containing Long.MAX_VALUE."), Arguments.of(new long[] { Long.MIN_VALUE }, Long.MIN_VALUE, "Single element array containing Long.MIN_VALUE."), Arguments.of(new long[] { Long.MAX_VALUE, Long.MAX_VALUE, 123L }, 123L, "Array with duplicate Long.MAX_VALUE values; the minimum is a distinct smaller positive number."), Arguments.of(null, NullPointerException.class, "Passing a null reference as the var‑args array should throw NullPointerException."), Arguments.of(new long[] { 5000L, 3000L, 4000L, 2000L, 6000L }, 2000L, "Minimum value is located in the middle of a larger array."), Arguments.of(new long[] { 0L, -1L, 1L, -2L, 2L }, -2L, "Array mixing zero, positive and negative numbers; verifies correct handling of sign changes."), Arguments.of(new long[] { Long.MAX_VALUE, Long.MAX_VALUE - 1 }, Long.MAX_VALUE - 1, "Array containing Long.MAX_VALUE and the next lower long value; minimum should be the latter."), Arguments.of(new long[] { 3L, 1L, 4L, 1L, 5L, 9L, 2L, 6L, 5L, 3L, 5L }, 1L, "Larger array with several duplicate minima; ensures the algorithm correctly returns the smallest repeated value."));
    }

    @Test
    void minimumVarargs_basicScenarios() {
        // single element
        assertEquals(5L, MathUtilities.minimum(5L));
        // two elements
        assertEquals(-10L, MathUtilities.minimum(-10L, 0L));
        assertEquals(-10L, MathUtilities.minimum(0L, -10L));
        // three elements
        assertEquals(-1L, MathUtilities.minimum(-1L, 0L, 1L));
        assertEquals(-1L, MathUtilities.minimum(1L, -1L, 0L));
        // already sorted ascending
        assertEquals(0L, MathUtilities.minimum(0L, 1L, 2L, 3L));
        // already sorted descending
        assertEquals(0L, MathUtilities.minimum(3L, 2L, 1L, 0L));
    }

    @Test
    void minimumVarargs_negativeAndPositiveMix() {
        long result = MathUtilities.minimum(45L, -13L, 123213123L);
        assertEquals(-13L, result);
    }

    @Test
    void minimumVarargs_largeRange() {
        long result = MathUtilities.minimum(-100_000_000L, 0L, 100_000_000L);
        assertEquals(-100_000_000L, result);
    }

    @Test
    void minimumArray_inputArray() {
        long[] values = { 45L, -13L, 123_213_123L };
        assertEquals(-13L, MathUtilities.minimum(values));
    }

    @Test
    void minimumArray_singleElementArray() {
        long[] single = { 42L };
        assertEquals(42L, MathUtilities.minimum(single));
    }

    @Test
    void minimumArray_allNegative() {
        long[] negatives = { -5L, -10L, -3L, -8L };
        assertEquals(-10L, MathUtilities.minimum(negatives));
    }

    @Test
    void minimumArray_allPositive() {
        long[] positives = { 5L, 10L, 3L, 8L };
        assertEquals(3L, MathUtilities.minimum(positives));
    }

    @Test
    void minimumArray_mixedValues() {
        long[] mixed = { 0L, -1L, 1L, -2L, 2L };
        assertEquals(-2L, MathUtilities.minimum(mixed));
    }

    @Test
    void minimumArray_emptyArray_throwsException() {
        long[] empty = {};
        // The implementation accesses values[0] without a guard,
        // therefore an ArrayIndexOutOfBoundsException is expected.
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> MathUtilities.minimum(empty));
    }

    @Test
    void minimumVarargs_emptyVarargs_throwsException() {
        // Same behaviour as the empty‑array case.
        // Using an explicit empty long array avoids the overload ambiguity with BigInteger/BigDecimal var‑args.
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> MathUtilities.minimum(new long[0]));
    }

    /**
     * Executes all cases from the {@code minimum_long} and {@code minimum_long_additional}
     * groups.  Each {@link Arguments} entry contains:
     * <ul>
     *   <li>a {@code long[]} representing the var‑args array</li>
     *   <li>either a {@code Long} expected result or a {@link Class} of the expected exception</li>
     *   <li>a {@code String} description (used only for readability in the test report)</li>
     * </ul>
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("minimumLongProvider")
    void minimum_long_parameterized(long[] values, Object expected, String description) {
        if (expected instanceof Class) {
            // Expected an exception – verify that the exact type is thrown.
            @SuppressWarnings("unchecked")
            Class<? extends Throwable> exClass = (Class<? extends Throwable>) expected;
            assertThrows(exClass, () -> MathUtilities.minimum(values), () -> "Expected exception " + exClass.getSimpleName() + " for case: " + description);
        } else {
            // Expected a concrete long result.
            long expectedValue = ((Number) expected).longValue();
            long actual = MathUtilities.minimum(values);
            assertEquals(expectedValue, actual, () -> "Incorrect minimum for case: " + description);
        }
    }
}
