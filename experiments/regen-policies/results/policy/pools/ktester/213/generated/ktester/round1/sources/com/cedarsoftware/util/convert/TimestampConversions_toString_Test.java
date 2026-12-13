package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import java.sql.Timestamp;
import java.time.*;
import java.time.format.DateTimeFormatter;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class TimestampConversions_toString_Test {

    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // The real Converter is not used by the method, but we provide a default instance.
        converter = new Converter(new DefaultConverterOptions());
    }

    /**
     * Supplies a variety of {@link Timestamp}s together with the expected ISO‑8601 string.
     */
    private static Stream<Arguments> provideTimestampsForFormatting() {
        // Helper to create a Timestamp from an instant
        java.util.function.Function<Instant, Timestamp> tsFromInstant = Timestamp::from;
        // 1. Millisecond precision (nanos divisible by 1_000_000)
        Timestamp msPrecision = tsFromInstant.apply(LocalDateTime.of(2023, 1, 2, 15, 4, 5, 123_000_000).atZone(ZoneOffset.UTC).toInstant());
        // 2. Nanosecond precision (nanos NOT divisible by 1_000_000)
        Timestamp nsPrecision = tsFromInstant.apply(LocalDateTime.of(2023, 1, 2, 15, 4, 5, 123_456_789).atZone(ZoneOffset.UTC).toInstant());
        // 3. Epoch zero (1970‑01‑01T00:00:00.000Z)
        Timestamp epochZero = tsFromInstant.apply(Instant.ofEpochSecond(0));
        // 4. Maximum nanosecond fraction (999 999 999)
        Timestamp maxNanos = tsFromInstant.apply(LocalDateTime.of(2023, 12, 31, 23, 59, 59, 999_999_999).atZone(ZoneOffset.UTC).toInstant());
        // 5. Pre‑epoch timestamp with millisecond precision
        Timestamp preEpochMs = tsFromInstant.apply(LocalDate.of(1969, 12, 31).atTime(23, 59, 59, 123_000_000).atZone(ZoneOffset.UTC).toInstant());
        // 6. Timestamp created from a non‑UTC zone (America/New_York, UTC‑05:00)
        ZonedDateTime zdtNY = ZonedDateTime.of(LocalDateTime.of(2023, 1, 2, 15, 4, 5, 123_000_000), ZoneId.of("America/New_York"));
        Timestamp fromNY = tsFromInstant.apply(zdtNY.toInstant());
        return Stream.of(Arguments.of("Millisecond precision (123 ms)", msPrecision, "2023-01-02T15:04:05.123Z"), Arguments.of("Nanosecond precision (123456789 ns)", nsPrecision, "2023-01-02T15:04:05.123456789Z"), Arguments.of("Epoch zero (millisecond precision)", epochZero, "1970-01-01T00:00:00.000Z"), Arguments.of("Maximum nanosecond fraction", maxNanos, "2023-12-31T23:59:59.999999999Z"), Arguments.of("Pre‑epoch millisecond precision", preEpochMs, "1969-12-31T23:59:59.123Z"), Arguments.of("Non‑UTC zone conversion to UTC", fromNY, // 5‑hour shift forward
        "2023-01-02T20:04:05.123Z"));
    }

    /**
     * Verify that a {@link Timestamp} whose nanosecond component is an exact multiple of 1 000 000
     * (i.e. millisecond precision) is formatted with a three‑digit fractional part.
     */
    @Test
    void toString_formatsMillisecondPrecision() {
        // 2021‑04‑05 12:34:56.789 UTC  (nanos = 789_000_000, which is a multiple of 1_000_000)
        Timestamp ts = Timestamp.from(LocalDate.of(2021, 4, 5).atTime(12, 34, 56, 789_000_000).atZone(ZoneOffset.UTC).toInstant());
        String actual = TimestampConversions.toString(ts, converter);
        String expected = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'").withZone(ZoneOffset.UTC).format(ts.toInstant());
        assertEquals(expected, actual);
    }

    /**
     * Verify that a {@link Timestamp} whose nanosecond component is *not* an exact multiple of
     * 1 000 000 (i.e. nanosecond precision) is formatted with a nine‑digit fractional part.
     */
    @Test
    void toString_formatsNanosecondPrecision() {
        // 2021‑04‑05 12:34:56.123456789 UTC (nanos not divisible by 1_000_000)
        Timestamp ts = Timestamp.from(LocalDate.of(2021, 4, 5).atTime(12, 34, 56, 123_456_789).atZone(ZoneOffset.UTC).toInstant());
        String actual = TimestampConversions.toString(ts, converter);
        String expected = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSSSSSSS'Z'").withZone(ZoneOffset.UTC).format(ts.toInstant());
        assertEquals(expected, actual);
    }

    /**
     * Additional sanity check: ensure that the method works for timestamps representing
     * moments before the epoch (negative epoch seconds) and still respects the chosen pattern.
     */
    @Test
    void toString_handlesPreEpochTimestamp() {
        // 1960‑01‑01 00:00:00.000 UTC (pre‑epoch, millisecond precision)
        Timestamp ts = Timestamp.from(LocalDate.of(1960, 1, 1).atStartOfDay().atZone(ZoneOffset.UTC).toInstant());
        String actual = TimestampConversions.toString(ts, converter);
        String expected = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'").withZone(ZoneOffset.UTC).format(ts.toInstant());
        assertEquals(expected, actual);
    }

    /**
     * Verify that timestamps are formatted correctly according to the chosen pattern
     * (millisecond vs. nanosecond precision) and that the instant is always rendered
     * in UTC.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideTimestampsForFormatting")
    void toString_formatsAccordingToPrecision(String description, Timestamp ts, String expected) {
        String actual = TimestampConversions.toString(ts, converter);
        assertEquals(expected, actual, description);
    }

    /**
     * Passing a {@code null} reference as {@code from} should result in a
     * {@link NullPointerException} because the method attempts to call {@code getNanos()}
     * on the casted value.
     */
    @Test
    void toString_nullFrom_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> TimestampConversions.toString(null, converter));
    }

    /**
     * Passing an object that is not a {@link Timestamp} triggers a {@link ClassCastException}
     * due to the unchecked cast performed inside the method.
     */
    @Test
    void toString_nonTimestampFrom_throwsClassCastException() {
        Object notATimestamp = new Object();
        assertThrows(ClassCastException.class, () -> TimestampConversions.toString(notATimestamp, converter));
    }

    /**
     * The {@code converter} argument is ignored by the implementation.
     * Supplying a Mockito mock should not affect the output.
     */
    @Test
    void toString_ignoresConverterArgument(@Mock Converter mockConverter) {
        Timestamp ts = Timestamp.from(LocalDateTime.of(2023, 1, 2, 15, 4, 5, 123_000_000).atZone(ZoneOffset.UTC).toInstant());
        String actual = TimestampConversions.toString(ts, mockConverter);
        assertEquals("2023-01-02T15:04:05.123Z", actual);
        // Verify that the mock was never interacted with (optional sanity check)
        Mockito.verifyNoInteractions(mockConverter);
    }
}