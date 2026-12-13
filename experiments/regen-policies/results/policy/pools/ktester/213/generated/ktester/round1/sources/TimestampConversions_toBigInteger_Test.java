package com.cedarsoftware.util.convert;

import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.ZoneId;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.DateTimeException;
import java.time.Instant;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class TimestampConversions_toBigInteger_Test {

    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // The library provides a default set of options that are suitable for the tests.
        converter = new Converter(new DefaultConverterOptions());
    }

    /**
     * Helper that creates a {@link Timestamp} from a date string and a time component.
     */
    private static Timestamp createTimestamp(String date, int hour, int minute, int second, int nanos) {
        return Timestamp.from(LocalDate.parse(date).atTime(hour, minute, second, nanos).atZone(ZoneId.systemDefault()).toInstant());
    }

    private static Stream<Arguments> invalidTypeProvider() {
        return Stream.of(// String
        Arguments.of("2023-01-01"), // java.util.Date
        Arguments.of(new java.util.Date()));
    }

    @Test
    void testToBigIntegerVariousInstants() {
        // Arrange – a collection of timestamps covering different epochs and nanos.
        Timestamp[] timestamps = new Timestamp[] { // epoch start
        createTimestamp("1970-01-01", 0, 0, 0, 0), // same second, non‑zero nanos
        createTimestamp("1970-01-01", 0, 0, 0, 123_456_789), // leap year
        createTimestamp("2000-02-29", 12, 30, 45, 987_654_321), // far past
        createTimestamp("1888-01-02", 9, 15, 30, 333_333_333), // recent date
        createTimestamp("2023-06-15", 21, 5, 55, 888_888_888) };
        // Act & Assert – each conversion must match the result produced by the public API.
        for (Timestamp ts : timestamps) {
            BigInteger expected = converter.convert(ts, BigInteger.class);
            BigInteger actual = TimestampConversions.toBigInteger(ts, converter);
            assertEquals(expected, actual, "BigInteger conversion mismatch for timestamp: " + ts);
        }
    }

    @Test
    void testToBigIntegerWithMaximumNanos() {
        // Timestamp with the maximum nanosecond value (999,999,999)
        Timestamp ts = createTimestamp("2021-12-31", 23, 59, 59, 999_999_999);
        BigInteger expected = converter.convert(ts, BigInteger.class);
        BigInteger actual = TimestampConversions.toBigInteger(ts, null);
        assertEquals(expected, actual, "Conversion should handle max nanos correctly");
    }

    @Test
    void testToBigIntegerWithNegativeEpochSeconds() {
        // Dates before 1970 produce negative epoch seconds.
        Timestamp ts = createTimestamp("1965-07-20", 15, 30, 0, 0);
        BigInteger expected = converter.convert(ts, BigInteger.class);
        BigInteger actual = TimestampConversions.toBigInteger(ts, null);
        assertEquals(expected, actual, "Conversion should handle negative epoch seconds");
    }

    /**
     * Group: Valid Timestamp conversion
     */
    @Test
    void testValidTimestampConversion() {
        Timestamp ts = Timestamp.valueOf("2023-01-01 12:34:56.123456789");
        // Expected value computed directly from the Instant representation.
        Instant instant = ts.toInstant();
        BigInteger expected = BigInteger.valueOf(instant.getEpochSecond()).multiply(BigInteger.valueOf(1_000_000_000L)).add(BigInteger.valueOf(instant.getNano()));
        BigInteger actual = TimestampConversions.toBigInteger(ts, null);
        assertEquals(expected, actual, "Conversion of a valid Timestamp should match the nanosecond‑based BigInteger");
    }

    /**
     * Group: Null input object
     */
    @Test
    void testNullInputObject() {
        assertThrows(NullPointerException.class, () -> TimestampConversions.toBigInteger(null, null), "Passing null as the source object must throw NullPointerException");
    }

    /**
     * Group: Invalid type (not a Timestamp) – parameterized for two cases
     */
    @ParameterizedTest(name = "{index}: from={0}")
    @MethodSource("invalidTypeProvider")
    void testInvalidType(Object from) {
        assertThrows(ClassCastException.class, () -> TimestampConversions.toBigInteger(from, null), "Supplying a non‑Timestamp object should result in ClassCastException");
    }

    /**
     * Group: Epoch Timestamp conversion
     */
    @Test
    void testEpochTimestampConversion() {
        Timestamp ts = Timestamp.valueOf("1970-01-01 00:00:00.0");
        BigInteger actual = TimestampConversions.toBigInteger(ts, null);
        assertEquals(BigInteger.ZERO, actual, "The Unix epoch Timestamp must be converted to BigInteger.ZERO");
    }

    /**
     * Group: Pre‑epoch Timestamp conversion
     */
    @Test
    void testPreEpochTimestampConversion() {
        Timestamp ts = Timestamp.valueOf("1969-12-31 23:59:59.999999999");
        // One nanosecond before the epoch → -1 nanoseconds.
        BigInteger expected = BigInteger.valueOf(-1);
        BigInteger actual = TimestampConversions.toBigInteger(ts, null);
        assertEquals(expected, actual, "A Timestamp one nanosecond before epoch should yield BigInteger -1");
    }

    /**
     * Group: Maximum millisecond Timestamp conversion
     */
    @Test
    void testMaximumMillisecondTimestampConversion() {
        // Timestamp constructed with Long.MAX_VALUE milliseconds.
        Timestamp ts = new Timestamp(Long.MAX_VALUE);
        long millis = Long.MAX_VALUE;
        long seconds = millis / 1000L;
        long remainingMillis = millis % 1000L;
        // Convert to nanoseconds as per the expected formula.
        BigInteger expected = BigInteger.valueOf(seconds).multiply(BigInteger.valueOf(1_000_000_000L)).add(BigInteger.valueOf(remainingMillis * 1_000_000L));
        BigInteger actual = TimestampConversions.toBigInteger(ts, null);
        assertEquals(expected, actual, "Conversion of Timestamp(Long.MAX_VALUE) must match the calculated BigInteger");
    }

    /**
     * Group: Timestamp with zero nanoseconds
     */
    @Test
    void testTimestampWithZeroNanoseconds() {
        Timestamp ts = Timestamp.valueOf("2023-01-01 00:00:00.0");
        // nanosecond component is 0
        Instant instant = ts.toInstant();
        BigInteger expected = BigInteger.valueOf(instant.getEpochSecond()).multiply(BigInteger.valueOf(1_000_000_000L)).add(BigInteger.valueOf(instant.getNano()));
        BigInteger actual = TimestampConversions.toBigInteger(ts, null);
        assertEquals(expected, actual, "Timestamp with explicit zero nanos should produce a BigInteger with 0 nanosecond part");
    }

    /**
     * Group: Timestamp with non‑null Converter (no effect)
     */
    @Test
    void testTimestampWithNonNullConverterIgnored() {
        Timestamp ts = Timestamp.valueOf("2023-01-01 12:34:56.123456789");
        // Create a mock Converter that throws if its convert method is ever called.
        Converter hostileConverter = Mockito.mock(Converter.class);
        Mockito.doAnswer(invocation -> {
            throw new AssertionError("Converter should not be invoked by TimestampConversions");
        }).when(hostileConverter).convert(Mockito.any(), Mockito.any());
        Instant instant = ts.toInstant();
        BigInteger expected = BigInteger.valueOf(instant.getEpochSecond()).multiply(BigInteger.valueOf(1_000_000_000L)).add(BigInteger.valueOf(instant.getNano()));
        BigInteger actual = TimestampConversions.toBigInteger(ts, hostileConverter);
        assertEquals(expected, actual, "Even with a non‑null Converter, TimestampConversions must ignore it and return correct value");
    }

    /**
     * Group: Timestamp beyond Instant.MAX (future overflow)
     */
    @Test
    void testTimestampBeyondInstantMax() {
        // Construct a millisecond value that exceeds Instant.MAX (which is about year +1000000000)
        long overflowMillis = Instant.MAX.getEpochSecond() * 1000L + 1000L;
        Timestamp ts = new Timestamp(overflowMillis);
        assertThrows(DateTimeException.class, () -> TimestampConversions.toBigInteger(ts, null), "A Timestamp beyond Instant.MAX should propagate DateTimeException");
    }
}
