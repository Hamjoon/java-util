package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.time.LocalTime;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class AtomicLongConversions_toAtomicLong_Test {

    @Mock
    private Converter // Converter is not used by the method but must be supplied
    converter;

    /**
     * Provides a stream of arguments for successful conversions.
     * Each argument consists of:
     *   - the source AtomicLong
     *   - the expected long value in the result
     *   - a description (used only for readability)
     */
    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(Arguments.of(new AtomicLong(0L), 0L, "zero value"), Arguments.of(new AtomicLong(12345L), 12345L, "positive value"), Arguments.of(new AtomicLong(-9876L), -9876L, "negative value"), Arguments.of(new AtomicLong(Long.MAX_VALUE), Long.MAX_VALUE, "max long value"), Arguments.of(new AtomicLong(Long.MIN_VALUE), Long.MIN_VALUE, "min long value"));
    }

    private static Stream<Arguments> invalidSourceProvider() {
        return Stream.of(Arguments.of(null, NullPointerException.class), Arguments.of(Integer.valueOf(10), ClassCastException.class), Arguments.of("12345", ClassCastException.class));
    }

    @Test
    void toAtomicLongCreatesNewInstanceWithSameValue() {
        // given
        AtomicLong original = new AtomicLong(42L);
        // when
        AtomicLong result = AtomicLongConversions.toAtomicLong(original, converter);
        // then
        assertNotNull(result, "Result should not be null");
        assertEquals(original.get(), result.get(), "The value should be copied");
        assertNotSame(original, result, "A new AtomicLong instance should be created");
    }

    @Test
    void toAtomicLongThrowsClassCastExceptionWhenSourceIsNotAtomicLong() {
        // given
        Object notAtomic = "not an atomic long";
        // when / then
        assertThrows(ClassCastException.class, () -> AtomicLongConversions.toAtomicLong(notAtomic, converter), "Casting a non‑AtomicLong should throw ClassCastException");
    }

    @Test
    void toAtomicLongThrowsNullPointerExceptionWhenSourceIsNull() {
        // given
        Object nullSource = null;
        // when / then
        assertThrows(NullPointerException.class, () -> AtomicLongConversions.toAtomicLong(nullSource, converter), "Passing null should result in NullPointerException");
    }

    @ParameterizedTest(name = "[{index}] Convert {2}")
    @MethodSource("validConversionProvider")
    void toAtomicLongValidConversions(AtomicLong source, long expectedValue, String description) {
        // when
        // converter may be null
        AtomicLong result = AtomicLongConversions.toAtomicLong(source, null);
        // then
        assertNotNull(result, "Result should never be null");
        assertEquals(expectedValue, result.get(), () -> "Converted value should match expected for " + description);
        assertNotSame(source, result, () -> "Result should be a new instance, not the original for " + description);
    }

    @ParameterizedTest(name = "[{index}] Invalid source type: {0}")
    @MethodSource("invalidSourceProvider")
    void toAtomicLongInvalidSources(Object invalidSource, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> AtomicLongConversions.toAtomicLong(invalidSource, null), () -> "Expected " + expectedException.getSimpleName() + " for source: " + invalidSource);
    }

    @Test
    void toAtomicLongReturnsCopyIndependentOfLaterMutations() {
        // given
        AtomicLong original = new AtomicLong(0L);
        AtomicLong copy = AtomicLongConversions.toAtomicLong(original, null);
        // mutate the original after conversion
        original.set(999L);
        // then
        assertEquals(0L, copy.get(), "The returned AtomicLong must retain the original value even after the source is mutated");
        assertNotSame(original, copy, "Returned instance must be a different object");
    }

    @Test
    void toAtomicLongIgnoresNonNullConverter() {
        // given
        AtomicLong source = new AtomicLong(7L);
        // 'converter' mock is injected by Mockito and is non‑null
        // when
        AtomicLong result = AtomicLongConversions.toAtomicLong(source, converter);
        // then
        assertNotNull(result);
        assertEquals(7L, result.get(), "Value should be copied unchanged");
        assertNotSame(source, result, "A new instance should be created even when converter is non‑null");
    }
}
