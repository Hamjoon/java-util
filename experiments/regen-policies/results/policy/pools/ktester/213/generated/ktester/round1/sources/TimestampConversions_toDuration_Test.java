package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import java.sql.Timestamp;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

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
     * Verify that a Timestamp representing the Unix epoch (1970‑01‑01T00:00:00Z)
     * yields a zero‑length Duration.
     */
    @Test
    void testEpochTimestampReturnsZeroDuration() {
        Timestamp epochTs = Timestamp.from(Instant.EPOCH);
        Duration result = TimestampConversions.toDuration(epochTs, converter);
        assertEquals(Duration.ZERO, result, "Duration for epoch timestamp should be zero");
    }

    /**
     * Verify that a Timestamp after the epoch is converted to the correct positive Duration.
     */
    @Test
    void testPositiveTimestampReturnsPositiveDuration() {
        // 2023‑06‑15T12:30:45.123456789Z
        Instant instant = LocalDateTime.of(2023, 6, 15, 12, 30, 45, 123_456_789).toInstant(ZoneOffset.UTC);
        Timestamp ts = Timestamp.from(instant);
        Duration expected = Duration.between(Instant.EPOCH, instant);
        Duration actual = TimestampConversions.toDuration(ts, converter);
        assertEquals(expected, actual, "Duration should match the time elapsed since the epoch");
    }

    /**
     * Verify that a Timestamp before the epoch yields a negative Duration.
     */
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

    /**
     * Verify that passing a non‑Timestamp object results in a ClassCastException,
     * because the implementation casts directly to {@code Timestamp}.
     */
    @Test
    void testNonTimestampThrowsClassCastException() {
        Object notATimestamp = "2023-01-01T00:00:00Z";
        assertThrows(ClassCastException.class, () -> TimestampConversions.toDuration(notATimestamp, converter), "Expected ClassCastException when source is not a Timestamp");
    }

    /**
     * Valid Timestamp conversions – covers zero, positive and negative milliseconds.
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("validTimestampProvider")
    void testValidTimestampConversions(Timestamp ts, Duration expected, String description) {
        Duration actual = TimestampConversions.toDuration(ts, converter);
        assertEquals(expected, actual, description);
    }

    /**
     * Null and type‑mismatch handling – expects exceptions.
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("exceptionProvider")
    void testExceptionScenarios(Object from, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> TimestampConversions.toDuration(from, converter), description);
    }

    /**
     * Ensure the {@code converter} argument is truly ignored.
     * The mock throws on any interaction; the method must still succeed.
     */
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

    /**
     * Nanosecond precision handling – the nanosecond part must be reflected in the Duration.
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("nanosecondPrecisionProvider")
    void testNanosecondPrecision(Timestamp ts, Duration expected, String description) {
        Duration actual = TimestampConversions.toDuration(ts, converter);
        assertEquals(expected, actual, description);
    }

    /**
     * Instant overflow handling – timestamps whose millisecond value exceeds the range
     * supported by {@link Instant} should result in a {@link DateTimeException}.
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("overflowProvider")
    void testInstantOverflow(Timestamp ts, String description) {
        assertThrows(DateTimeException.class, () -> TimestampConversions.toDuration(ts, converter), description);
    }
}
