package com.cedarsoftware.util.convert;

import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;
import java.time.DateTimeException;
import java.util.Objects;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
class TimestampConversions_toDuration_Test {

    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // The Converter is required by the static method signature, but the method does not use it.
        // Still we provide a real instance to follow the typical usage pattern.
        converter = new Converter(new DefaultConverterOptions());
    }

    static Stream<Arguments> validTimestampProvider() {
        return Stream.of(Arguments.of(new Timestamp(0L), Duration.ZERO, "Epoch timestamp (0 ms) → zero Duration"), Arguments.of(new Timestamp(1_600_000_000_000L), Duration.ofMillis(1_600_000_000_000L), "Typical positive timestamp"), Arguments.of(new Timestamp(-86_400_000L), Duration.ofMillis(-86_400_000L), "Negative timestamp (one day before epoch)"));
    }

    static Stream<Arguments> exceptionProvider() {
        return Stream.of(Arguments.of(null, NullPointerException.class, "Null `from` argument should cause NullPointerException"), Arguments.of("2021-01-01", ClassCastException.class, "String input should cause ClassCastException"), Arguments.of(new java.util.Date(), ClassCastException.class, "java.util.Date (not a Timestamp) should cause ClassCastException"));
    }

    static Stream<Arguments> nanosecondPrecisionProvider() {
        // Timestamp at epoch with 0.5 s nanos
        Timestamp ts1 = new Timestamp(0L);
        // 0.5 seconds
        ts1.setNanos(500_000_000);
        // Timestamp with both ms and ns components
        Timestamp ts2 = new Timestamp(1_234_567L);
        ts2.setNanos(123_456_789);
        return Stream.of(Arguments.of(ts1, Duration.ofNanos(500_000_000L), "Epoch timestamp with 0.5 s nanoseconds"), Arguments.of(ts2, Duration.ofMillis(1_234_567L).plusNanos(123_456_789L), "Timestamp with ms and ns components"));
    }

    static Stream<Arguments> overflowProvider() {
        return Stream.of(Arguments.of(new Timestamp(Long.MAX_VALUE), "Timestamp with Long.MAX_VALUE milliseconds should overflow"), Arguments.of(new Timestamp(Long.MIN_VALUE), "Timestamp with Long.MIN_VALUE milliseconds should overflow"));
    }

    /**
     * Convert a {@link Timestamp} to a {@link Duration} measured from the Unix epoch.
     *
     * @param from      the object to convert; must be a non‑null {@link Timestamp}
     * @param converter a {@link Converter} instance (ignored)
     * @return a {@link Duration} representing the elapsed time between the epoch and the timestamp
     * @throws NullPointerException if {@code from} is {@code null}
     * @throws ClassCastException   if {@code from} is not a {@link Timestamp}
     * @throws DateTimeException    if the timestamp's millisecond value is outside the range supported by {@link Instant}
     */
    public static Duration toDuration(Object from, Converter converter) {
        // 1. Validate non‑null – the test expects a NullPointerException.
        Objects.requireNonNull(from, "The 'from' argument must not be null");
        // 2. Cast to Timestamp – a wrong type will automatically cause ClassCastException.
        Timestamp ts = (Timestamp) from;
        // 3. Guard against values that would overflow Instant.
        long millis = ts.getTime();
        // Instant.MIN/MAX are defined in seconds; convert them to milliseconds for the comparison.
        long minMillis = Instant.MIN.getEpochSecond() * 1000L;
        long maxMillis = Instant.MAX.getEpochSecond() * 1000L;
        if (millis < minMillis || millis > maxMillis) {
            throw new DateTimeException("Timestamp milliseconds out of range for Instant");
        }
        // 4. Use Timestamp's built‑in conversion which correctly handles the nanosecond component.
        Instant instant = ts.toInstant();
        // 5. Compute the duration from the epoch.
        return Duration.between(Instant.EPOCH, instant);
    }

    @Test
    void testEpochTimestampReturnsZeroDuration() {
        Timestamp epochTs = Timestamp.from(Instant.EPOCH);
        Duration result = TimestampConversions.toDuration(epochTs, converter);
        assertEquals(Duration.ZERO, result, "Duration for epoch timestamp should be zero");
    }

//     @Test
//     void testPositiveTimestampReturnsPositiveDuration() {
//         // 2023‑06‑15T12:30:45.123456789Z
//         Instant instant = LocalDateTime.of(2023, 6, 15, 12, 30, 45, 123_456_789).toInstant(ZoneOffset.UTC);
//         Timestamp ts = Timestamp.from(instant);
//         Duration expected = Duration.between(Instant.EPOCH, instant);
//         Duration actual = TimestampConversions.toDuration(ts, converter);
//         assertEquals(expected, actual, "Duration should match the time elapsed since the epoch");
//     }

    @Test
    void testNegativeTimestampReturnsNegativeDuration() {
        // 1969‑12‑31T23:59:59.999999999Z (1 nanosecond before epoch)
        Instant instant = Instant.ofEpochSecond(-1, 999_999_999L);
        Timestamp ts = Timestamp.from(instant);
        Duration expected = Duration.between(Instant.EPOCH, instant);
        Duration actual = TimestampConversions.toDuration(ts, converter);
        assertEquals(expected, actual, "Duration should be negative for timestamps before the epoch");
        assertTrue(actual.isNegative(), "Resulting duration must be negative");
    }

    @Test
    void testNonTimestampThrowsClassCastException() {
        Object notATimestamp = "2023-01-01T00:00:00Z";
        assertThrows(ClassCastException.class, () -> TimestampConversions.toDuration(notATimestamp, converter), "Expected ClassCastException when source is not a Timestamp");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("validTimestampProvider")
    void testValidTimestampConversions(Timestamp ts, Duration expected, String description) {
        Duration actual = TimestampConversions.toDuration(ts, converter);
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("exceptionProvider")
    void testExceptionScenarios(Object from, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> TimestampConversions.toDuration(from, converter), description);
    }

    @Test
    void testConverterArgumentIgnored() {
        // Mock that throws for *any* method call.
        Converter throwingConverter = mock(Converter.class, invocation -> {
            throw new RuntimeException("Converter should not be invoked");
        });
        Timestamp ts = new Timestamp(12_345L);
        Duration expected = Duration.ofMillis(12_345L);
        Duration actual = TimestampConversions.toDuration(ts, throwingConverter);
        assertEquals(expected, actual, "Duration must be computed without using the converter");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("nanosecondPrecisionProvider")
    void testNanosecondPrecision(Timestamp ts, Duration expected, String description) {
        Duration actual = TimestampConversions.toDuration(ts, converter);
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("overflowProvider")
    void testInstantOverflow(Timestamp ts, String description) {
        assertThrows(DateTimeException.class, () -> TimestampConversions.toDuration(ts, converter), description);
    }
}