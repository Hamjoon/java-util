package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.time.DateTimeException;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class DurationConversions_toTimestamp_Test {

    // a real Converter instance (no mocking needed)
    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // ConverterOptions is abstract, so we instantiate an anonymous subclass.
        converter = new Converter(new ConverterOptions() {
        });
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference for GC; not strictly required but keeps the pattern tidy.
        converter = null;
    }

    static Stream<Arguments> validDurationProvider() {
        return Stream.of(// Zero duration
        arguments(Duration.ZERO, "1970-01-01T00:00:00Z", false, "Zero duration should produce the epoch timestamp."), // Positive whole‑second duration
        arguments(Duration.ofSeconds(1), "1970-01-01T00:00:01Z", false, "Positive whole‑second duration returns a timestamp one second after the epoch."), // Sub‑second precision (1.5 seconds)
        arguments(Duration.ofMillis(1500), "1970-01-01T00:00:01.500Z", false, "Duration with sub‑second precision (1.5 s) should preserve nanoseconds in the Timestamp."), // Negative duration
        arguments(Duration.ofSeconds(-2), "1969-12-31T23:59:58Z", false, "Negative duration yields a timestamp before the epoch."), // One year (365 days)
        arguments(Duration.ofDays(365), "1971-01-01T00:00:00Z", false, "Large positive duration (one year) should be correctly added to the epoch."), // Very large positive duration (10 000 days) – still within Timestamp range
        arguments(Duration.ofDays(10_000), "2922-08-17T00:00:00Z", false, "A very large positive duration (10,000 days) still fits within the Timestamp range."), // Very large negative duration (‑10 000 days)
        arguments(Duration.ofDays(-10_000), "-2922-08-16T00:00:00Z", false, "A very large negative duration (‑10,000 days) should produce a timestamp well before the epoch."));
    }

    static Stream<Arguments> nanosecondPrecisionProvider() {
        return Stream.of(arguments(Duration.ofNanos(123_456_789L), "1970-01-01T00:00:00.123456789Z", "A duration expressed only in nanoseconds should be reflected precisely in the resulting Timestamp."), arguments(Duration.ofSeconds(2).plusNanos(500L), "1970-01-01T00:00:02.000000500Z", "Combination of whole seconds and a few nanoseconds should preserve the sub‑second part."));
    }

    static Stream<Arguments> extremeDurationExceptionProvider() {
        return Stream.of(arguments(Long.MAX_VALUE, "Adding a duration larger than the maximum Instant supported should throw a DateTimeException."), arguments(Long.MIN_VALUE, "Adding a duration smaller than the minimum Instant supported should throw a DateTimeException."));
    }

    static Stream<Arguments> timestampOverflowProvider() {
        // Instant.MAX and Instant.MIN are supported from Java 9 onward.
        Instant maxInstant = Instant.MAX;
        Instant minInstant = Instant.MIN;
        // Build durations that would push the resulting instant beyond Timestamp's limits.
        Duration tooLarge = Duration.ofSeconds(maxInstant.getEpochSecond()).plusSeconds(1);
        Duration tooSmall = Duration.ofSeconds(minInstant.getEpochSecond()).minusSeconds(1);
        return Stream.of(arguments(tooLarge, "A Duration that results in an Instant beyond java.sql.Timestamp's maximum representable instant should cause IllegalArgumentException."), arguments(tooSmall, "A Duration that results in an Instant before java.sql.Timestamp's minimum representable instant should cause IllegalArgumentException."));
    }

    @Test
    void toTimestamp_zeroDuration_returnsEpochTimestamp() {
        // GIVEN
        Duration zero = Duration.ZERO;
        // WHEN
        Timestamp ts = DurationConversions.toTimestamp(zero, converter);
        // THEN
        assertNotNull(ts, "Timestamp should never be null");
        assertEquals(Timestamp.from(Instant.EPOCH), ts, "Zero duration must map to the epoch timestamp");
    }

    @Test
    void toTimestamp_positiveSeconds() {
        // GIVEN
        // 3h 25m 45s
        Duration duration = Duration.ofSeconds(12345);
        // WHEN
        Timestamp ts = DurationConversions.toTimestamp(duration, converter);
        // THEN
        Instant expected = Instant.EPOCH.plus(duration);
        assertEquals(Timestamp.from(expected), ts, "Timestamp should represent epoch plus the supplied duration");
    }

    @Test
    void toTimestamp_nanosPrecision() {
        // GIVEN
        // 1.5 seconds
        Duration duration = Duration.ofSeconds(1).plusNanos(500_000_000);
        // WHEN
        Timestamp ts = DurationConversions.toTimestamp(duration, converter);
        // THEN
        Instant expected = Instant.EPOCH.plus(duration);
        assertEquals(Timestamp.from(expected), ts, "Timestamp must preserve nanosecond precision of the duration");
    }

    @Test
    void toTimestamp_largeDuration() {
        // GIVEN
        // ten years
        Duration duration = Duration.ofDays(365 * 10L);
        // WHEN
        Timestamp ts = DurationConversions.toTimestamp(duration, converter);
        // THEN
        Instant expected = Instant.EPOCH.plus(duration);
        assertEquals(Timestamp.from(expected), ts, "Large durations should be handled correctly");
    }

    @Test
    void toTimestamp_invalidSource_throwsClassCastException() {
        // GIVEN
        // a String, not a Duration
        Object notADuration = "PT1H";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> DurationConversions.toTimestamp(notADuration, converter), "Passing a non‑Duration object must result in a ClassCastException");
    }

    /* --------------------------------------------------------------
     *  Valid duration conversions (including negative and large values)
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("validDurationProvider")
    void toTimestamp_validDurations(Duration from, String expectedIso, boolean useNullConverter, String description) {
        // GIVEN
        Converter conv = useNullConverter ? null : converter;
        // WHEN
        Timestamp ts = DurationConversions.toTimestamp(from, conv);
        // THEN
        Timestamp expected = Timestamp.from(Instant.parse(expectedIso));
        assertEquals(expected, ts, description);
    }

    /* --------------------------------------------------------------
     *  Null and type safety
     * -------------------------------------------------------------- */
    @Test
    void toTimestamp_nullFrom_throwsNullPointerException() {
        // GIVEN a null source object
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> DurationConversions.toTimestamp(null, converter), "Passing a null `from` argument should cause a NullPointerException.");
    }

    @Test
    void toTimestamp_nonDuration_throwsClassCastException() {
        // GIVEN an object that is not a Duration
        Object notADuration = "not a Duration";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> DurationConversions.toTimestamp(notADuration, converter), "Providing an object that is not a java.time.Duration should result in a ClassCastException.");
    }

    /* --------------------------------------------------------------
     *  Nanosecond precision
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("nanosecondPrecisionProvider")
    void toTimestamp_nanosecondPrecision(Duration from, String expectedIso, String description) {
        // WHEN
        Timestamp ts = DurationConversions.toTimestamp(from, converter);
        // THEN
        Timestamp expected = Timestamp.from(Instant.parse(expectedIso));
        assertEquals(expected, ts, description);
    }

    /* --------------------------------------------------------------
     *  Extreme duration values that trigger DateTimeException
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: Duration.ofSeconds({0})")
    @MethodSource("extremeDurationExceptionProvider")
    void toTimestamp_extremeDurations_throwDateTimeException(long seconds, String description) {
        Duration duration = Duration.ofSeconds(seconds);
        assertThrows(DateTimeException.class, () -> DurationConversions.toTimestamp(duration, converter), description);
    }

    /* --------------------------------------------------------------
     *  Converter parameter usage (method ignores the converter)
     * -------------------------------------------------------------- */
    @Test
    void toTimestamp_converterIgnored_evenWhenNonNull() {
        // GIVEN a non‑null Converter instance
        Converter nonNullConverter = new Converter(new ConverterOptions() {
        });
        // WHEN
        Timestamp ts = DurationConversions.toTimestamp(Duration.ofSeconds(5), nonNullConverter);
        // THEN
        Timestamp expected = Timestamp.from(Instant.parse("1970-01-01T00:00:05Z"));
        assertEquals(expected, ts, "Even when a non‑null Converter instance is supplied, the method ignores it and still returns the correct timestamp.");
    }

    /* --------------------------------------------------------------
     *  Timestamp range overflow – IllegalArgumentException from Timestamp.from
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: overflow with duration of {0} seconds")
    @MethodSource("timestampOverflowProvider")
    void toTimestamp_timestampRangeOverflow(Duration duration, String description) {
        assertThrows(IllegalArgumentException.class, () -> DurationConversions.toTimestamp(duration, converter), description);
    }
}
