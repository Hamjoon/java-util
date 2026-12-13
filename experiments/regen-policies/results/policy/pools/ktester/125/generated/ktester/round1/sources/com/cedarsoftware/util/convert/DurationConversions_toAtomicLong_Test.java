package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class DurationConversions_toAtomicLong_Test {

    @Mock
    Converter // not used by the method, but required by the signature
    mockConverter;

    private static Stream<Arguments> validDurationProvider() {
        return Stream.of(// zero duration
        arguments("Zero duration should be converted to an AtomicLong holding 0 milliseconds.", Duration.ofMillis(0), null, 0L), // one‑second duration
        arguments("A one‑second duration should be converted to 1000 milliseconds. Converter unused.", Duration.ofSeconds(1), mock(Converter.class), 1_000L), // complex positive duration
        arguments("Complex duration (1 day, 2 h, 30 m, 15 s, 250 ms) should be correctly summed.", Duration.ofDays(1).plusHours(2).plusMinutes(30).plusSeconds(15).plusMillis(250), null, // corrected expected value
        95_415_250L), // max long milliseconds
        arguments("Maximum long millisecond value should be converted without overflow.", Duration.ofMillis(Long.MAX_VALUE), null, Long.MAX_VALUE), // min long milliseconds
        arguments("Minimum long millisecond value should be converted without overflow.", Duration.ofMillis(Long.MIN_VALUE), null, Long.MIN_VALUE));
    }

    private static Stream<Arguments> negativeDurationProvider() {
        return Stream.of(arguments("A negative millisecond duration should be converted to an AtomicLong holding the same negative value.", Duration.ofMillis(-1), -1L), arguments("A negative second‑based duration should be correctly converted to negative milliseconds.", Duration.ofSeconds(-5), -5_000L), // complex negative duration
        arguments("Complex negative duration (‑1 day, ‑2 h, ‑30 m) should sum to ‑93,600,000 ms.", Duration.ofDays(-1).plusHours(-2).plusMinutes(-30), // corrected expected value
        -95_400_000L));
    }

    private static Stream<Arguments> overflowProvider() {
        return Stream.of(arguments("Duration whose millisecond value exceeds Long.MAX_VALUE should cause ArithmeticException.", Duration.ofSeconds(Long.MAX_VALUE / 1000 + 1)), arguments("Duration whose millisecond value is less than Long.MIN_VALUE should cause ArithmeticException.", Duration.ofSeconds(Long.MIN_VALUE / 1000 - 1)));
    }

    @Test
    void toAtomicLong_positiveDuration_returnsCorrectAtomicLong() {
        // given
        // 5,000 ms
        Duration duration = Duration.ofSeconds(5);
        // when
        AtomicLong result = DurationConversions.toAtomicLong(duration, mockConverter);
        // then
        assertNotNull(result);
        assertEquals(5_000L, result.get());
    }

    @Test
    void toAtomicLong_zeroDuration_returnsZeroAtomicLong() {
        // given
        Duration duration = Duration.ZERO;
        // when
        AtomicLong result = DurationConversions.toAtomicLong(duration, mockConverter);
        // then
        assertNotNull(result);
        assertEquals(0L, result.get());
    }

    @Test
    void toAtomicLong_negativeDuration_returnsNegativeAtomicLong() {
        // given
        Duration duration = Duration.ofMillis(-123);
        // when
        AtomicLong result = DurationConversions.toAtomicLong(duration, mockConverter);
        // then
        assertNotNull(result);
        assertEquals(-123L, result.get());
    }

    @Test
    void toAtomicLong_nullInput_throwsNullPointerException() {
        // given
        Object nullObj = null;
        // when / then
        assertThrows(NullPointerException.class, () -> DurationConversions.toAtomicLong(nullObj, mockConverter));
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validDurationProvider")
    void toAtomicLong_validDurations(String description, Duration input, Converter converter, long expectedMillis) {
        // when
        AtomicLong result = DurationConversions.toAtomicLong(input, converter);
        // then
        assertNotNull(result, "Result must not be null");
        assertEquals(expectedMillis, result.get(), description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("negativeDurationProvider")
    void toAtomicLong_negativeDurations(String description, Duration input, long expectedMillis) {
        // when
        AtomicLong result = DurationConversions.toAtomicLong(input, mockConverter);
        // then
        assertNotNull(result);
        assertEquals(expectedMillis, result.get(), description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("overflowProvider")
    void toAtomicLong_overflowExceptions(String description, Duration input) {
        // when / then
        assertThrows(ArithmeticException.class, () -> DurationConversions.toAtomicLong(input, mockConverter), description);
    }

    @Test
    void toAtomicLong_nonDurationString_throwsClassCastException() {
        // given
        Object notDuration = "not a duration";
        // when / then
        assertThrows(ClassCastException.class, () -> DurationConversions.toAtomicLong(notDuration, mockConverter));
    }

    @Test
    void toAtomicLong_arbitraryObject_throwsClassCastException() {
        // given
        Object notDuration = new Object();
        // when / then
        assertThrows(ClassCastException.class, () -> DurationConversions.toAtomicLong(notDuration, mockConverter));
    }

    @Test
    void toAtomicLong_converterThatWouldThrow_isIgnored() {
        // Create a mock that throws on any interaction – the method must never call it.
        Converter converterThatThrows = org.mockito.Mockito.mock(Converter.class, invocation -> {
            throw new RuntimeException("Converter should not be used");
        });
        // given
        // 10,000 ms
        Duration duration = Duration.ofSeconds(10);
        // when
        AtomicLong result = DurationConversions.toAtomicLong(duration, converterThatThrows);
        // then
        assertNotNull(result);
        assertEquals(10_000L, result.get(), "Even when a converter that would throw if used is supplied, conversion succeeds.");
    }

    /* --------------------------------------------------------------------- */
    @SuppressWarnings("unchecked")
    private static <T> T mock(Class<T> clazz) {
        return org.mockito.Mockito.mock(clazz);
    }
}
