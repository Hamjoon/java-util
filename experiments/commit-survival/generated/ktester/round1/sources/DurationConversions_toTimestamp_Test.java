package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.sql.Timestamp;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DurationConversions_toTimestamp_Test {

    @Mock
    private Converter // not used by the method but required by signature
    mockConverter;

    private static Stream<Arguments> validConversionsProvider() {
        return Stream.of(Arguments.of("Convert a positive Duration of 10 seconds to a Timestamp; should equal epoch plus 10 seconds.", Duration.ofSeconds(10), "1970-01-01 00:00:10.0"), Arguments.of("Convert a zero Duration; result must be the epoch Timestamp.", Duration.ZERO, "1970-01-01 00:00:00.0"), Arguments.of("Convert a negative Duration of -5 seconds; Timestamp should represent epoch minus 5 seconds.", Duration.ofSeconds(-5), "1969-12-31 23:59:55.0"), Arguments.of("Convert a Duration with nanosecond precision; Timestamp should preserve the nanoseconds.", Duration.ofNanos(123_456_789), "1970-01-01 00:00:00.123456789"));
    }

    private static Stream<Arguments> largeDurationProvider() {
        return Stream.of(Arguments.of("Convert a Duration of exactly one day; result should be epoch plus 24 hours.", Duration.ofDays(1), "1970-01-02 00:00:00.0"), Arguments.of("Convert a mixed Duration (hours, minutes, seconds, nanoseconds); verify full precision is kept.", Duration.ofHours(5).plusMinutes(30).plusSeconds(15).plusNanos(250_000_000), "1970-01-01 05:30:15.250000000"), Arguments.of("Convert a Duration expressed in milliseconds (1500 ms = 1.5 s); ensure fractional seconds are represented.", Duration.ofMillis(1500), "1970-01-01 00:00:01.500"), Arguments.of("Convert a Duration that is just shy of one second (nanosecond precision); check nanosecond field.", Duration.ofSeconds(0, 999_999_999), "1970-01-01 00:00:00.999999999"));
    }

    private static Stream<Arguments> exceptionProvider() {
        return Stream.of(Arguments.of("Passing a null `from` argument should result in a NullPointerException due to the cast to Duration.", null, NullPointerException.class), Arguments.of("Providing an object that is not a Duration (e.g., Integer) must cause a ClassCastException.", Integer.valueOf(5), ClassCastException.class), Arguments.of("A Duration whose seconds exceed the range of Instant should throw DateTimeException when added to the epoch.", Duration.ofSeconds(Long.MAX_VALUE), DateTimeException.class), Arguments.of("A Duration with a very large negative value should also cause DateTimeException due to underflow.", Duration.ofSeconds(Long.MIN_VALUE), DateTimeException.class));
    }

    private static Stream<Arguments> overflowProvider() {
        return Stream.of(Arguments.of("Adding a nanosecond to a Duration already at Long.MAX_VALUE seconds overflows the Instant range when epoch.plus(duration) is evaluated.", Duration.ofSeconds(Long.MAX_VALUE).plusNanos(1), DateTimeException.class), Arguments.of("Subtracting a nanosecond from a Duration at Long.MIN_VALUE seconds underflows the Instant range.", Duration.ofSeconds(Long.MIN_VALUE).minusNanos(1), DateTimeException.class), Arguments.of("A Duration created from Long.MAX_VALUE nanoseconds translates to a number of seconds that exceeds the Instant limits, causing DateTimeException on epoch.plus.", Duration.ofNanos(Long.MAX_VALUE), DateTimeException.class), Arguments.of("A Duration created from Long.MIN_VALUE nanoseconds results in an instant before Instant.MIN, triggering DateTimeException.", Duration.ofNanos(Long.MIN_VALUE), DateTimeException.class), Arguments.of("The resulting Instant is within the Instant range but exceeds the maximum value representable by java.sql.Timestamp, causing IllegalArgumentException in Timestamp.from.", Duration.ofSeconds(Instant.MAX.getEpochSecond()), IllegalArgumentException.class), Arguments.of("Even with an additional nanosecond, the instant remains beyond Timestamp's upper bound, resulting in IllegalArgumentException.", Duration.ofSeconds(Instant.MAX.getEpochSecond()).plusNanos(1), IllegalArgumentException.class));
    }

    @Test
    void toTimestamp_zeroDuration_returnsEpoch() {
        // given
        Duration duration = Duration.ZERO;
        // when
        Timestamp ts = DurationConversions.toTimestamp(duration, mockConverter);
        // then
        Timestamp expected = Timestamp.from(Instant.EPOCH);
        assertEquals(expected, ts, "Timestamp for zero duration should be the epoch");
    }

    @Test
    void toTimestamp_positiveDuration_returnsCorrectTimestamp() {
        // given
        // 5.123456789 seconds
        Duration duration = Duration.ofSeconds(5).plusNanos(123_456_789);
        // when
        Timestamp ts = DurationConversions.toTimestamp(duration, mockConverter);
        // then
        Instant expectedInstant = Instant.EPOCH.plus(duration);
        Timestamp expected = Timestamp.from(expectedInstant);
        assertEquals(expected, ts, "Timestamp should represent epoch plus the given positive duration");
    }

    @Test
    void toTimestamp_negativeDuration_returnsCorrectTimestamp() {
        // given
        // -10.5 seconds
        Duration duration = Duration.ofSeconds(-10).minusNanos(500_000_000);
        // when
        Timestamp ts = DurationConversions.toTimestamp(duration, mockConverter);
        // then
        Instant expectedInstant = Instant.EPOCH.plus(duration);
        Timestamp expected = Timestamp.from(expectedInstant);
        assertEquals(expected, ts, "Timestamp should represent epoch plus the given negative duration");
    }

    @Test
    void toTimestamp_invalidObject_throwsClassCastException() {
        // given
        Object notADuration = "I am not a Duration";
        // when / then
        assertThrows(ClassCastException.class, () -> DurationConversions.toTimestamp(notADuration, mockConverter), "Passing a non‑Duration object should result in ClassCastException");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validConversionsProvider")
    void toTimestamp_validConversions(String description, Duration input, String expectedString) {
        // when
        Timestamp actual = DurationConversions.toTimestamp(input, mockConverter);
        // then
        Timestamp expected = Timestamp.valueOf(expectedString);
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("largeDurationProvider")
    void toTimestamp_largeDurations(String description, Duration input, String expectedString) {
        Timestamp actual = DurationConversions.toTimestamp(input, mockConverter);
        Timestamp expected = Timestamp.valueOf(expectedString);
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("exceptionProvider")
    void toTimestamp_exceptions(String description, Object input, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> DurationConversions.toTimestamp(input, mockConverter), description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("overflowProvider")
    void toTimestamp_rangeAndOverflow(String description, Duration input, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> DurationConversions.toTimestamp(input, mockConverter), description);
    }
}
