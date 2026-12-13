package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class MathUtilities_maximum_Test {

    static Stream<Arguments> provideNormalOperationSingleElement() {
        return Stream.of(Arguments.of(new long[] { 5L }, 5L));
    }

    static Stream<Arguments> provideNormalOperationIncreasingSequence() {
        return Stream.of(Arguments.of(new long[] { 1L, 2L, 3L, 4L }, 4L));
    }

    static Stream<Arguments> provideNormalOperationDecreasingSequence() {
        return Stream.of(Arguments.of(new long[] { 10L, 5L, 2L }, 10L));
    }

    static Stream<Arguments> provideNormalOperationMixedPosNeg() {
        return Stream.of(Arguments.of(new long[] { -5L, 0L, -10L, 3L }, 3L));
    }

    static Stream<Arguments> provideNormalOperationAllEqual() {
        return Stream.of(Arguments.of(new long[] { 7L, 7L, 7L }, 7L));
    }

    static Stream<Arguments> provideNormalOperationIncludesLongMin() {
        return Stream.of(Arguments.of(new long[] { Long.MIN_VALUE, -100L, -1L }, -1L));
    }

    static Stream<Arguments> provideNormalOperationIncludesLongMax() {
        return Stream.of(Arguments.of(new long[] { 123L, 456L, Long.MAX_VALUE, -999L }, Long.MAX_VALUE));
    }

    static Stream<Arguments> provideEdgeCaseEmptyArray() {
        return Stream.of(Arguments.of(new long[] {}, ArrayIndexOutOfBoundsException.class));
    }

    static Stream<Arguments> provideEdgeCaseNullArgument() {
        return Stream.of(Arguments.of((long[]) null, NullPointerException.class));
    }

    static Stream<Arguments> provideAllNegativeValues() {
        return Stream.of(Arguments.of(new long[] { -10L, -20L, -3L, -100L }, -3L));
    }

    static Stream<Arguments> provideAllZeros() {
        return Stream.of(Arguments.of(new long[] { 0L, 0L, 0L }, 0L));
    }

    static Stream<Arguments> provideDuplicateMaximumValues() {
        return Stream.of(Arguments.of(new long[] { 5L, 9L, 9L, 2L }, 9L));
    }

    static Stream<Arguments> provideMaximumAtMiddle() {
        return Stream.of(Arguments.of(new long[] { 1L, 100L, 2L, 3L }, 100L));
    }

    static Stream<Arguments> provideSingleElementLongMin() {
        return Stream.of(Arguments.of(new long[] { Long.MIN_VALUE }, Long.MIN_VALUE));
    }

    static Stream<Arguments> provideSingleElementLongMax() {
        return Stream.of(Arguments.of(new long[] { Long.MAX_VALUE }, Long.MAX_VALUE));
    }

    static Stream<Arguments> provideMixedExtremes() {
        return Stream.of(Arguments.of(new long[] { Long.MIN_VALUE, -1L, 0L, 1L, Long.MAX_VALUE }, Long.MAX_VALUE));
    }

    static Stream<Arguments> provideIntExtremes() {
        return Stream.of(Arguments.of(new long[] { 2147483647L, -2147483648L, 0L }, 2147483647L));
    }

    static Stream<Arguments> provideLargeRandomArray() {
        return Stream.of(Arguments.of(new long[] { 3L, -5L, 12L, 7L, 0L, -2L, 45L, 23L, 45L, 9L, -30L, 100L, 99L, 101L, 50L, -100L, 101L, 2L, 60L, 101L }, 101L));
    }

    @Test
    void maximum_returnsLargestValue_inTypicalArray() {
        // given
        long[] values = { 5L, 3L, 9L, -2L, 7L };
        // when
        long result = MathUtilities.maximum(values);
        // then
        assertEquals(9L, result, "Maximum should be the largest element");
    }

    @Test
    void maximum_returnsOnlyElement_whenArrayHasSingleItem() {
        // given
        long[] values = { 42L };
        // when
        long result = MathUtilities.maximum(values);
        // then
        assertEquals(42L, result);
    }

    @Test
    void maximum_handlesAllNegativeValues() {
        // given
        long[] values = { -10L, -3L, -50L, -1L };
        // when
        long result = MathUtilities.maximum(values);
        // then
        assertEquals(-1L, result);
    }

    @Test
    void maximum_correctlyProcessesLongMinAndMax() {
        // given
        long[] values = { Long.MIN_VALUE, 0L, Long.MAX_VALUE, -123456789L };
        // when
        long result = MathUtilities.maximum(values);
        // then
        assertEquals(Long.MAX_VALUE, result);
    }

    @Test
    void maximum_throwsArrayIndexOutOfBoundsException_whenArrayIsEmpty() {
        // given
        long[] empty = {};
        // when / then
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> MathUtilities.maximum(empty));
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "values={0} → expected={1}")
    @MethodSource("provideNormalOperationSingleElement")
    void maximum_normalOperationSingleElement(long[] values, long expected) {
        assertEquals(expected, MathUtilities.maximum(values));
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "values={0} → expected={1}")
    @MethodSource("provideNormalOperationIncreasingSequence")
    void maximum_normalOperationIncreasingSequence(long[] values, long expected) {
        assertEquals(expected, MathUtilities.maximum(values));
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "values={0} → expected={1}")
    @MethodSource("provideNormalOperationDecreasingSequence")
    void maximum_normalOperationDecreasingSequence(long[] values, long expected) {
        assertEquals(expected, MathUtilities.maximum(values));
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "values={0} → expected={1}")
    @MethodSource("provideNormalOperationMixedPosNeg")
    void maximum_normalOperationMixedPosNeg(long[] values, long expected) {
        assertEquals(expected, MathUtilities.maximum(values));
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "values={0} → expected={1}")
    @MethodSource("provideNormalOperationAllEqual")
    void maximum_normalOperationAllEqual(long[] values, long expected) {
        assertEquals(expected, MathUtilities.maximum(values));
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "values={0} → expected={1}")
    @MethodSource("provideNormalOperationIncludesLongMin")
    void maximum_normalOperationIncludesLongMin(long[] values, long expected) {
        assertEquals(expected, MathUtilities.maximum(values));
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "values={0} → expected={1}")
    @MethodSource("provideNormalOperationIncludesLongMax")
    void maximum_normalOperationIncludesLongMax(long[] values, long expected) {
        assertEquals(expected, MathUtilities.maximum(values));
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "values={0} → throws {1}")
    @MethodSource("provideEdgeCaseEmptyArray")
    void maximum_edgeCaseEmptyArray(long[] values, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> MathUtilities.maximum(values));
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "null argument → throws {1}")
    @MethodSource("provideEdgeCaseNullArgument")
    void maximum_edgeCaseNullArgument(long[] values, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> MathUtilities.maximum(values));
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "values={0} → expected={1}")
    @MethodSource("provideAllNegativeValues")
    void maximum_allNegativeValues(long[] values, long expected) {
        assertEquals(expected, MathUtilities.maximum(values));
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "values={0} → expected={1}")
    @MethodSource("provideAllZeros")
    void maximum_allZeros(long[] values, long expected) {
        assertEquals(expected, MathUtilities.maximum(values));
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "values={0} → expected={1}")
    @MethodSource("provideDuplicateMaximumValues")
    void maximum_duplicateMaximumValues(long[] values, long expected) {
        assertEquals(expected, MathUtilities.maximum(values));
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "values={0} → expected={1}")
    @MethodSource("provideMaximumAtMiddle")
    void maximum_maximumAtMiddle(long[] values, long expected) {
        assertEquals(expected, MathUtilities.maximum(values));
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "values={0} → expected={1}")
    @MethodSource("provideSingleElementLongMin")
    void maximum_singleElementLongMin(long[] values, long expected) {
        assertEquals(expected, MathUtilities.maximum(values));
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "values={0} → expected={1}")
    @MethodSource("provideSingleElementLongMax")
    void maximum_singleElementLongMax(long[] values, long expected) {
        assertEquals(expected, MathUtilities.maximum(values));
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "values={0} → expected={1}")
    @MethodSource("provideMixedExtremes")
    void maximum_mixedExtremes(long[] values, long expected) {
        assertEquals(expected, MathUtilities.maximum(values));
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "values={0} → expected={1}")
    @MethodSource("provideIntExtremes")
    void maximum_intExtremes(long[] values, long expected) {
        assertEquals(expected, MathUtilities.maximum(values));
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "values={0} → expected={1}")
    @MethodSource("provideLargeRandomArray")
    void maximum_largeRandomArray(long[] values, long expected) {
        assertEquals(expected, MathUtilities.maximum(values));
    }
}