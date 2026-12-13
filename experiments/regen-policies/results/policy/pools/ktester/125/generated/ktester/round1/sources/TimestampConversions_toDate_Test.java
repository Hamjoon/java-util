package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.sql.Timestamp;
import java.util.Date;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.time.*;
import java.util.stream.Stream;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class TimestampConversions_toDate_Test {

    @Mock
    private Converter // Converter is not used by toDate, but supplied for signature
    mockConverter;

    static Stream<Arguments> validInputProvider() {
        return Stream.of(Arguments.of("Convert a Timestamp at the epoch (0 ms) to a Date", new Timestamp(0L), Date.from(Instant.ofEpochMilli(0L))), Arguments.of("Convert a typical positive timestamp (2021‑06‑01) to a Date", // 2021‑06‑01T00:00:00Z
        new Timestamp(1622548800000L), Date.from(Instant.ofEpochMilli(1622548800000L))), Arguments.of("Timestamp contains nanoseconds; Date should reflect the millisecond part (123 ms)", Timestamp.valueOf("2022-12-31 23:59:59.123456789"), Date.from(Instant.ofEpochMilli(Timestamp.valueOf("2022-12-31 23:59:59.123456789").getTime()))), Arguments.of("Convert a negative timestamp (one day before epoch)", // -1 day
        new Timestamp(-86_400_000L), Date.from(Instant.ofEpochMilli(-86_400_000L))));
    }

    static Stream<Arguments> invalidInputProvider() {
        return Stream.of(Arguments.of("Passing a null 'from' argument", null, NullPointerException.class), Arguments.of("Passing a non‑Timestamp object (String)", "2021-01-01", ClassCastException.class));
    }

    static Stream<Arguments> edgeCaseProvider() {
        return Stream.of(Arguments.of("Maximum long millisecond value (future date)", new Timestamp(Long.MAX_VALUE), Date.from(Instant.ofEpochMilli(Long.MAX_VALUE))), Arguments.of("Minimum long millisecond value (far past date)", new Timestamp(Long.MIN_VALUE), Date.from(Instant.ofEpochMilli(Long.MIN_VALUE))), Arguments.of("Timestamp with sub‑millisecond nanoseconds (500 µs) – should truncate to 0 ms", Timestamp.valueOf("2023-03-15 12:34:56.000500000"), Date.from(Instant.ofEpochMilli(Timestamp.valueOf("2023-03-15 12:34:56.000500000").getTime()))), Arguments.of("Timestamp just below the next millisecond (999 999 999 ns) – keep 999 ms", Timestamp.valueOf("1970-01-01 00:00:00.999999999"), Date.from(Instant.ofEpochMilli(Timestamp.valueOf("1970-01-01 00:00:00.999999999").getTime()))));
    }

    static Stream<Arguments> extremeTimestampExceptionProvider() {
        return Stream.of(Arguments.of("Timestamp constructed with Long.MAX_VALUE milliseconds exceeds Instant range", new Timestamp(Long.MAX_VALUE)), Arguments.of("Timestamp constructed with Long.MIN_VALUE milliseconds exceeds Instant range", new Timestamp(Long.MIN_VALUE)));
    }

    @Test
    void toDate_givenValidTimestamp_returnsEquivalentDate() {
        // GIVEN
        Timestamp timestamp = Timestamp.valueOf("2023-01-01 12:34:56.123456789");
        Instant expectedInstant = timestamp.toInstant();
        Date expectedDate = Date.from(expectedInstant);
        // WHEN
        Date actual = TimestampConversions.toDate(timestamp, mockConverter);
        // THEN
        assertEquals(expectedDate, actual, "The Date returned should represent the same instant as the original Timestamp");
    }

    @Test
    void toDate_givenNonTimestampObject_throwsClassCastException() {
        // GIVEN
        Object notATimestamp = "2023-01-01";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> TimestampConversions.toDate(notATimestamp, mockConverter), "A non‑Timestamp source should cause a ClassCastException");
    }

    @Test
    void toDate_givenNull_throwsNullPointerException() {
        // GIVEN
        Object nullObj = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> TimestampConversions.toDate(nullObj, mockConverter), "Passing null should result in a NullPointerException when the method attempts to call toInstant()");
    }

    // ---------- toDate_valid_inputs ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validInputProvider")
    void toDate_valid_inputs(String description, Timestamp input, Date expected) {
        // WHEN
        Date actual = TimestampConversions.toDate(input, null);
        // THEN
        assertEquals(expected, actual, () -> "Failed for case: " + description);
    }

    // ---------- toDate_invalid_inputs ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("invalidInputProvider")
    void toDate_invalid_inputs(String description, Object from, Class<? extends Throwable> expectedException) {
        // WHEN / THEN
        assertThrows(expectedException, () -> TimestampConversions.toDate(from, null), () -> "Expected " + expectedException.getSimpleName() + " for case: " + description);
    }

    // ---------- toDate_edge_cases ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("edgeCaseProvider")
    void toDate_edge_cases(String description, Timestamp input, Date expected) {
        // WHEN
        Date actual = TimestampConversions.toDate(input, null);
        // THEN
        assertEquals(expected, actual, () -> "Edge case failed: " + description);
    }

    // ---------- toDate_converter_ignored ----------
    @Test
    void toDate_converter_ignored() {
        // GIVEN: a Converter that throws if its convert method is called
        Converter throwingConverter = Mockito.mock(Converter.class);
        Mockito.doThrow(new RuntimeException("Converter should not be used")).when(throwingConverter).convert(Mockito.any(), Mockito.any());
        // 1970‑01‑01T00:02:03.456Z
        Timestamp ts = new Timestamp(123_456_789L);
        // WHEN (no exception should be thrown)
        Date result = TimestampConversions.toDate(ts, throwingConverter);
        // THEN
        assertEquals(Date.from(Instant.ofEpochMilli(123_456_789L)), result, "Conversion must ignore the supplied Converter");
    }

    // ---------- toDate_timestamp_immutability ----------
    @Test
    void toDate_timestamp_immutability() {
        // GIVEN: a Timestamp with a custom nanosecond field
        // 2021‑01‑01T00:00:00Z
        Timestamp ts = new Timestamp(1_609_459_200_000L);
        // set extra nanoseconds
        ts.setNanos(987_654_321);
        // Capture the nanosecond value before conversion
        int nanosBefore = ts.getNanos();
        // WHEN
        Date result = TimestampConversions.toDate(ts, null);
        // THEN
        assertEquals(Date.from(Instant.ofEpochMilli(1_609_459_200_000L)), result, "Date should correspond to the millisecond part of the Timestamp");
        assertEquals(nanosBefore, ts.getNanos(), "The original Timestamp must remain unchanged after conversion");
    }

    // ---------- toDate_extreme_timestamp_exceptions ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("extremeTimestampExceptionProvider")
    void toDate_extreme_timestamp_exceptions(String description, Timestamp input) {
        // WHEN / THEN
        assertThrows(DateTimeException.class, () -> TimestampConversions.toDate(input, null), () -> "Expected DateTimeException for case: " + description);
    }
}
