package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.ZoneId;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TimestampConversions_toString_Test {

    @Mock
    private Converter // the Converter used by TimestampConversions
    converter;

    @Mock
    private ConverterOptions // options returned from converter.getOptions()
    options;

    @BeforeEach
    void setupBeforeEach() {
        // By default configure the mocks so that converter.getOptions().getZoneId() returns UTC
        when(converter.getOptions()).thenReturn(options);
        when(options.getZoneId()).thenReturn(ZoneId.of("UTC"));
    }

    @Test
    void toString_WholeSeconds_NoNanos() {
        // given: a Timestamp with zero nanos (exact second)
        Timestamp ts = Timestamp.from(Instant.parse("2023-01-02T03:04:05Z"));
        // when: converting to String
        String result = TimestampConversions.toString(ts, converter);
        // then: pattern without fractional part is used
        assertEquals("2023-01-02T03:04:05Z", result);
    }

    @Test
    void toString_Milliseconds_NanosDivisibleByOneMillion() {
        // given: a Timestamp with 123 milliseconds (123_000_000 nanos)
        Timestamp ts = Timestamp.from(Instant.parse("2023-01-02T03:04:05Z"));
        // 123 ms
        ts.setNanos(123_000_000);
        // when: converting to String
        String result = TimestampConversions.toString(ts, converter);
        // then: pattern with milliseconds is used
        assertEquals("2023-01-02T03:04:05.123Z", result);
    }

    @Test
    void toString_Nanoseconds_NanosNotDivisibleByOneMillion() {
        // given: a Timestamp with 123,456,789 nanoseconds
        Timestamp ts = Timestamp.from(Instant.parse("2023-01-02T03:04:05Z"));
        // 123456789 ns
        ts.setNanos(123_456_789);
        // when: converting to String
        String result = TimestampConversions.toString(ts, converter);
        // then: pattern with full nanosecond precision is used
        assertEquals("2023-01-02T03:04:05.123456789Z", result);
    }

    /* --------------------------------------------------------------
     *  Non‑UTC zone handling – whole seconds
     * -------------------------------------------------------------- */
    @Test
    void toString_WholeSeconds_NonUtcZone() {
        // given: a UTC instant that will be displayed in America/New_York (UTC‑5)
        Timestamp ts = Timestamp.from(Instant.parse("2023-03-15T15:20:30Z"));
        when(options.getZoneId()).thenReturn(ZoneId.of("America/New_York"));
        // when
        String result = TimestampConversions.toString(ts, converter);
        // then: offset is applied, resulting in 10:20:30‑05:00
        assertEquals("2023-03-15T10:20:30-05:00", result);
    }

    /* --------------------------------------------------------------
     *  Non‑UTC zone handling – milliseconds pattern
     * -------------------------------------------------------------- */
    @Test
    void toString_Milliseconds_NonUtcZone() {
        // given: 2023‑06‑01T12:34:56.250Z → Europe/Paris is UTC+2 in summer
        Timestamp ts = Timestamp.from(Instant.parse("2023-06-01T12:34:56Z"));
        // .250 seconds
        ts.setNanos(250_000_000);
        when(options.getZoneId()).thenReturn(ZoneId.of("Europe/Paris"));
        // when
        String result = TimestampConversions.toString(ts, converter);
        // then: time shifted by +02:00, pattern includes milliseconds
        assertEquals("2023-06-01T14:34:56.250+02:00", result);
    }

    /* --------------------------------------------------------------
     *  Non‑UTC zone handling – nanoseconds pattern
     * -------------------------------------------------------------- */
    @Test
    void toString_Nanoseconds_NonUtcZone() {
        // given: 2023‑06‑01T12:34:56.123456789Z → Asia/Kolkata (+05:30)
        Timestamp ts = Timestamp.from(Instant.parse("2023-06-01T12:34:56Z"));
        ts.setNanos(123_456_789);
        when(options.getZoneId()).thenReturn(ZoneId.of("Asia/Kolkata"));
        // when
        String result = TimestampConversions.toString(ts, converter);
        // then: offset applied, full nanosecond precision retained
        assertEquals("2023-06-01T18:04:56.123456789+05:30", result);
    }

    /* --------------------------------------------------------------
     *  Sub‑millisecond nanoseconds (requires nanosecond pattern)
     * -------------------------------------------------------------- */
    @Test
    void toString_SubMillisecond_NanosLessThanOneMillion() {
        // given: 2023‑01‑01T00:00:00.000500000Z (500 µs)
        Timestamp ts = Timestamp.from(Instant.parse("2023-01-01T00:00:00Z"));
        // 0.0005 s
        ts.setNanos(500_000);
        // when
        String result = TimestampConversions.toString(ts, converter);
        // then: nine‑digit fraction with leading zeros
        assertEquals("2023-01-01T00:00:00.000500000Z", result);
    }

    /* --------------------------------------------------------------
     *  Negative epoch (pre‑1970)
     * -------------------------------------------------------------- */
    @Test
    void toString_NegativeEpoch_WholeSeconds() {
        // given: 1960‑07‑04T08:15:30Z (pre‑Unix epoch)
        Timestamp ts = Timestamp.from(Instant.parse("1960-07-04T08:15:30Z"));
        // when
        String result = TimestampConversions.toString(ts, converter);
        // then: still formatted correctly
        assertEquals("1960-07-04T08:15:30Z", result);
    }

    /* --------------------------------------------------------------
     *  Half‑second milliseconds pattern (exactly 500 ms)
     * -------------------------------------------------------------- */
    @Test
    void toString_HalfSecond_MillisecondsPattern() {
        // given: 2023‑12‑31T23:59:59.500Z
        Timestamp ts = Timestamp.from(Instant.parse("2023-12-31T23:59:59Z"));
        // 500 ms
        ts.setNanos(500_000_000);
        // when
        String result = TimestampConversions.toString(ts, converter);
        // then: milliseconds pattern with ".500"
        assertEquals("2023-12-31T23:59:59.500Z", result);
    }

    /* --------------------------------------------------------------
     *  Error handling – invalid source type
     * -------------------------------------------------------------- */
    @Test
    void toString_InvalidSourceType_ThrowsClassCastException() {
        // given: a non‑Timestamp object
        Object notATimestamp = "not a timestamp";
        // when / then
        assertThrows(ClassCastException.class, () -> TimestampConversions.toString(notATimestamp, converter));
    }

    /* --------------------------------------------------------------
     *  Error handling – null source argument
     * -------------------------------------------------------------- */
    @Test
    void toString_NullSource_ThrowsNullPointerException() {
        // when / then
        assertThrows(NullPointerException.class, () -> TimestampConversions.toString(null, converter));
    }

    /* --------------------------------------------------------------
     *  Error handling – null zone (options return null)
     * -------------------------------------------------------------- */
    @Test
    void toString_NullZoneId_ThrowsNullPointerException() {
        // given: a normal timestamp
        Timestamp ts = Timestamp.from(Instant.parse("2023-03-15T10:20:30Z"));
        // make options return null ZoneId
        when(options.getZoneId()).thenReturn(null);
        // when / then
        assertThrows(NullPointerException.class, () -> TimestampConversions.toString(ts, converter));
    }

    /* --------------------------------------------------------------
     *  Error handling – null converter argument
     * -------------------------------------------------------------- */
    @Test
    void toString_NullConverter_ThrowsNullPointerException() {
        // given: a valid timestamp
        Timestamp ts = Timestamp.from(Instant.parse("2023-01-01T12:00:00Z"));
        // when / then
        assertThrows(NullPointerException.class, () -> TimestampConversions.toString(ts, null));
    }

    /* --------------------------------------------------------------
     *  Error handling – converter returns null options
     * -------------------------------------------------------------- */
    @Test
    void toString_NullConverterOptions_ThrowsNullPointerException() {
        // given: a valid timestamp and a converter that returns null options
        Timestamp ts = Timestamp.from(Instant.parse("2023-01-01T12:00:00Z"));
        when(converter.getOptions()).thenReturn(null);
        // when / then
        assertThrows(NullPointerException.class, () -> TimestampConversions.toString(ts, converter));
    }
}
