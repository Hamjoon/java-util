package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.Duration;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DurationConversions_toLong_Test {

    @Mock
    Converter // not used by the method but required by the signature
    mockConverter;

    static Stream<Arguments> validDurationsProvider() {
        return Stream.of(Arguments.of("Zero duration should return 0 milliseconds.", Duration.ofMillis(0), 0L), Arguments.of("One second duration should return 1000 milliseconds.", Duration.ofSeconds(1), 1_000L), Arguments.of("Two minutes and thirty seconds equals 150,000 milliseconds.", Duration.ofMinutes(2).plusSeconds(30), 150_000L), Arguments.of("One hour duration should return 3,600,000 milliseconds.", Duration.ofHours(1), 3_600_000L), Arguments.of("One day duration should return 86,400,000 milliseconds.", Duration.ofDays(1), 86_400_000L), Arguments.of("Negative duration should correctly return negative milliseconds.", Duration.ofSeconds(-5), -5_000L));
    }

    static Stream<Arguments> overflowDurationsProvider() {
        // Helper to create a Duration that will overflow when converted to millis.
        // Duration.ofSeconds(Long.MAX_VALUE / 1000 + 1) is just over the limit.
        Duration overflow1 = Duration.ofSeconds(Long.MAX_VALUE / 1000 + 1);
        // Duration.ofSeconds(Long.MAX_VALUE) definitely overflows.
        Duration overflow2 = Duration.ofSeconds(Long.MAX_VALUE);
        return Stream.of(Arguments.of("Duration whose total milliseconds exceed Long.MAX_VALUE (seconds = Long.MAX_VALUE/1000 + 1).", overflow1, ArithmeticException.class), Arguments.of("Duration.ofSeconds(Long.MAX_VALUE) overflows when converting to milliseconds.", overflow2, ArithmeticException.class));
    }

    @Test
    void toLong_WithPositiveDuration_ReturnsCorrectMillis() {
        // given
        // 5.123456789 seconds
        Duration duration = Duration.ofSeconds(5, 123_456_789);
        long expected = duration.toMillis();
        // when
        long actual = DurationConversions.toLong(duration, mockConverter);
        // then
        assertEquals(expected, actual, "toLong should return the exact millisecond value of the Duration");
    }

    @Test
    void toLong_WithZeroDuration_ReturnsZero() {
        // given
        Duration zero = Duration.ZERO;
        long expected = 0L;
        // when
        long actual = DurationConversions.toLong(zero, mockConverter);
        // then
        assertEquals(expected, actual, "toLong should return 0 for a zero Duration");
    }

    @Test
    void toLong_WithNegativeDuration_ReturnsNegativeMillis() {
        // given
        // -3.5 seconds
        Duration negative = Duration.ofSeconds(-3, -500_000_000);
        long expected = negative.toMillis();
        // when
        long actual = DurationConversions.toLong(negative, mockConverter);
        // then
        assertEquals(expected, actual, "toLong should correctly handle negative Durations");
    }

    @Test
    void toLong_WithInvalidObject_ThrowsClassCastException() {
        // given
        Object notADuration = new Object();
        // when / then
        assertThrows(ClassCastException.class, () -> DurationConversions.toLong(notADuration, mockConverter), "toLong should throw ClassCastException when the source object is not a Duration");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validDurationsProvider")
    void testValidDurations(String description, Duration input, long expected) {
        long actual = DurationConversions.toLong(input, mockConverter);
        assertEquals(expected, actual, () -> "Unexpected millis for duration: " + description);
    }

    @Test
    @DisplayName("Null source object should throw NullPointerException")
    void testNullFrom() {
        assertThrows(NullPointerException.class, () -> DurationConversions.toLong(null, mockConverter), "Passing null as the source object should result in a NullPointerException");
    }

    @Test
    @DisplayName("Invalid source type should throw ClassCastException")
    void testInvalidType() {
        Object notADuration = "not a duration";
        assertThrows(ClassCastException.class, () -> DurationConversions.toLong(notADuration, mockConverter), "Providing a non‑Duration object should cause a ClassCastException");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("overflowDurationsProvider")
    void testOverflow(String description, Duration input, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> DurationConversions.toLong(input, mockConverter), () -> "Expected " + expectedException.getSimpleName() + " for: " + description);
    }
}
