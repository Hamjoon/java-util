package com.cedarsoftware.util.convert;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link DurationConversions#toAtomicLong(Object, Converter)}.
 */
@ExtendWith(MockitoExtension.class)
class DurationConversions_toAtomicLong_Test {

    /** Shared Converter instance used for all tests. */
    private static Converter converter;

    /** Dummy non‑null converter used in {@code @MethodSource} data. */
    private static final Converter DUMMY_CONVERTER = Mockito.mock(Converter.class);

    @BeforeAll
    static void setupBeforeAll() {
        // Converter requires a ConverterOptions instance; we mock it because the class is abstract.
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        converter = new Converter(options);
    }

    @AfterAll
    static void teardownAfterAll() {
        converter = null;
    }

    /** Provides normal conversion test data. */
    static Stream<Arguments> normalConversionProvider() {
        return Stream.of(
                // Simple positive duration (1 second)
                Arguments.of(Duration.ofSeconds(1), null, 1_000L),
                // Zero duration
                Arguments.of(Duration.ZERO, null, 0L),
                // Negative duration (-2 seconds)
                Arguments.of(Duration.ofSeconds(-2), null, -2_000L),
                // Large duration (1000 days)
                Arguments.of(Duration.ofDays(1000), null, 86_400_000_000L),
                // Duration with extra nanos that are truncated – uses a non‑null converter
                Arguments.of(Duration.ofHours(24).plusNanos(500_000_000), DUMMY_CONVERTER, 86_400_000L)
        );
    }

    /** Provides edge‑case conversion test data. */
    static Stream<Arguments> edgeConversionProvider() {
        return Stream.of(
                // 0.5 ms → truncates to 0
                Arguments.of(Duration.ofNanos(500_000), 0L),
                // -0.5 ms → truncates toward zero → 0
                Arguments.of(Duration.ofNanos(-500_000), 0L),
                // Extreme positive seconds that overflow long when converted to millis
                Arguments.of(Duration.ofSeconds(Long.MAX_VALUE), -1_000L),
                // Same overflow with maximum nanos added (still overflows)
                Arguments.of(Duration.ofSeconds(Long.MAX_VALUE).plusNanos(999_999_999), -1_000L)
        );
    }

    /** Provides exception‑scenario test data. */
    static Stream<Arguments> exceptionProvider() {
        return Stream.of(
                // Null 'from' argument
                Arguments.of(null, null, NullPointerException.class),
                // Wrong type – String
                Arguments.of("not a duration", null, ClassCastException.class),
                // Wrong type – generic Object
                Arguments.of(new Object(), null, ClassCastException.class)
        );
    }

    @Test
    void toAtomicLong_positiveDuration_returnsCorrectMillis() {
        // given
        Duration duration = Duration.ofSeconds(5, 123_000_000); // 5.123 seconds
        // when
        AtomicLong result = DurationConversions.toAtomicLong(duration, converter);
        // then
        assertNotNull(result);
        assertEquals(5_123L, result.get());
    }

    @Test
    void toAtomicLong_zeroDuration_returnsZero() {
        // given
        Duration duration = Duration.ZERO;
        // when
        AtomicLong result = DurationConversions.toAtomicLong(duration, converter);
        // then
        assertNotNull(result);
        assertEquals(0L, result.get());
    }

    @Test
    void toAtomicLong_negativeDuration_returnsNegativeMillis() {
        // given
        Duration duration = Duration.ofSeconds(-2, -500_000_000); // -2.5 seconds
        // when
        AtomicLong result = DurationConversions.toAtomicLong(duration, converter);
        // then
        assertNotNull(result);
        assertEquals(-2_500L, result.get());
    }

    @Test
    void toAtomicLong_nullInput_throwsNullPointerException() {
        // given
        Object nullObj = null;
        // when / then
        assertThrows(NullPointerException.class,
                () -> DurationConversions.toAtomicLong(nullObj, converter));
    }

    /**
     * Normal conversion scenarios – the expected result is a concrete millisecond value.
     */
    @ParameterizedTest(name = "[{index}] from={0}, converter={1}")
    @MethodSource("normalConversionProvider")
    void toAtomicLong_normalConversions(Duration from, Converter conv, long expectedMillis) {
        // when
        AtomicLong result = DurationConversions.toAtomicLong(from, conv);
        // then
        assertNotNull(result);
        assertEquals(expectedMillis, result.get(),
                () -> "Expected millis for duration " + from + " to be " + expectedMillis);
    }

    /**
     * Edge‑case conversions – sub‑millisecond truncation and overflow handling.
     */
    @ParameterizedTest(name = "[{index}] edge case from={0}")
    @MethodSource("edgeConversionProvider")
    void toAtomicLong_edgeConversions(Duration from, long expectedMillis) {
        // when
        AtomicLong result = DurationConversions.toAtomicLong(from, null);
        // then
        assertNotNull(result);
        assertEquals(expectedMillis, result.get(),
                () -> "Edge case: expected " + expectedMillis + " but got " + result.get());
    }

    /**
     * Exception scenarios – verify that the correct exception type is thrown.
     */
    @ParameterizedTest(name = "[{index}] from={0} expects {2}")
    @MethodSource("exceptionProvider")
    void toAtomicLong_exceptions(Object from, Converter conv, Class<? extends Throwable> expectedException) {
        // when / then
        assertThrows(expectedException, () -> DurationConversions.toAtomicLong(from, conv));
    }
}