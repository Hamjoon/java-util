package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Date;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.Calendar;
import java.util.TimeZone;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class OffsetDateTimeConversions_toLocalDate_Test {

    private Converter converter;

    /**
     * A minimal {@link Converter} subclass used to verify that a non‑null
     * converter does not interfere with the conversion logic.
     */
//     private static class DummyConverter extends Converter {

        DummyConverter() {
//             super(new ConverterOptions());
        }
    }

    /**
     * Minimal concrete {@link ConverterOptions} implementation required to
     * instantiate {@link Converter}.  The library's {@code ConverterOptions}
     * is an interface, so we provide an empty implementation that supplies the
     * default behaviour.
     */
    private static class SimpleConverterOptions implements ConverterOptions {
        // No additional configuration required for the tests.
    }

    @BeforeEach
    void setupBeforeEach() {
        // The library's Converter requires a ConverterOptions instance.
        converter = new Converter(new SimpleConverterOptions());
    }

    private static Stream<Arguments> validConversionsProvider() {
        return Stream.of(// ZonedDateTime UTC
        Arguments.of(ZonedDateTime.parse("2023-05-15T00:00:00Z"), LocalDate.of(2023, 5, 15), "Converts a ZonedDateTime in UTC to the same LocalDate."), // OffsetDateTime with positive offset
        Arguments.of(OffsetDateTime.parse("2023-05-15T12:30:45+02:00"), LocalDate.of(2023, 5, 15), "Converts an OffsetDateTime with a positive offset; the date part should be preserved."), // java.util.Date representing midnight UTC
        Arguments.of(Date.from(Instant.parse("2023-05-15T00:00:00Z")), LocalDate.of(2023, 5, 15), "Converts a java.util.Date representing midnight UTC to the correct LocalDate."), // Calendar set to a specific UTC date/time
        Arguments.of(createUtcCalendar(2023, Calendar.MAY, 15, 8, 0, 0), LocalDate.of(2023, 5, 15), "Converts a Calendar set to a specific date/time in UTC; only the date component matters."), // LocalDateTime (system default zone)
        Arguments.of(LocalDateTime.of(2023, 5, 15, 23, 59, 59), LocalDate.of(2023, 5, 15), "Converts a LocalDateTime (no zone) using the system default zone; the date part should be retained."), // Long epoch‑millisecond value
        Arguments.of(Long.valueOf(Instant.parse("2023-05-15T00:00:00Z").toEpochMilli()), LocalDate.of(2023, 5, 15), "Converts a long epoch‑millisecond value to the corresponding LocalDate."), // ISO‑8601 string with offset
        Arguments.of("2023-05-15T13:45:30+01:00", LocalDate.of(2023, 5, 15), "Converts an ISO‑8601 date‑time string with offset to the correct LocalDate."));
    }

    private static Stream<Arguments> edgeCaseConversionsProvider() {
        return Stream.of(// Leap day
        Arguments.of(LocalDateTime.of(2020, 2, 29, 23, 0, 0), LocalDate.of(2020, 2, 29), "Leap day: conversion of a LocalDateTime representing 2020‑02‑29 should retain the leap‑day date."), // Offset string crossing midnight UTC (should become previous day)
        Arguments.of("2023-05-01T00:30:00+02:00", LocalDate.of(2023, 4, 30), "Offset string that crosses midnight UTC; the resulting LocalDate should be the previous calendar day."), // Negative epoch‑millisecond (one day before 1970‑01‑01)
        Arguments.of(Long.valueOf(-86400000L), LocalDate.of(1969, 12, 31), "Negative epoch‑millisecond value (one day before 1970‑01‑01) should convert to the correct LocalDate."), // Instant at the end of the year
        Arguments.of(Instant.parse("2023-12-31T23:00:00Z"), LocalDate.of(2023, 12, 31), "Instant at the end of the year should map to the same LocalDate."), // YearMonth interpreted as first day of month
        Arguments.of(YearMonth.of(2023, 7), LocalDate.of(2023, 7, 1), "YearMonth should be interpreted as the first day of the month."), // Year interpreted as first day of January
        Arguments.of(Year.of(2025), LocalDate.of(2025, 1, 1), "Year should be interpreted as the first day of January of that year."), // java.sql.Date
        Arguments.of(java.sql.Date.valueOf("2023-08-15"), LocalDate.of(2023, 8, 15), "SQL Date should be converted directly to the same LocalDate."), // java.sql.Timestamp
        Arguments.of(Timestamp.valueOf("2023-08-15 12:34:56"), LocalDate.of(2023, 8, 15), "SQL Timestamp should be converted based on its instant value, yielding the correct LocalDate."));
    }

    private static Stream<Arguments> invalidInputsProvider() {
        return Stream.of(// Malformed date‑time string
        Arguments.of("not-a-date", DateTimeParseException.class, "A malformed date‑time string should cause a parsing exception."), // Unsupported source type
        Arguments.of(new Object(), IllegalArgumentException.class, "An unsupported source type should result in an IllegalArgumentException."));
    }

    private static Stream<Arguments> unsupportedNumericProvider() {
        return Stream.of(Arguments.of(BigDecimal.valueOf(123.45), "BigDecimal does not contain date information; conversion should fail with IllegalArgumentException."), Arguments.of(BigInteger.valueOf(12345L), "BigInteger is not a supported source type for date conversion."), Arguments.of(new AtomicLong(1609459200000L), "AtomicLong is not a recognized temporal type; conversion should raise IllegalArgumentException."));
    }

    /**
     * Creates a {@link Calendar} instance set to UTC with the supplied date‑time fields.
     */
    private static Calendar createUtcCalendar(int year, int month, int day, int hour, int minute, int second) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setLenient(false);
        cal.set(year, month, day, hour, minute, second);
        cal.set(Calendar.MILLISECOND, 0);
        return cal;
    }

    @Test
    void toLocalDate_givenLocalDate_returnsSameDate() {
        // GIVEN
        LocalDate expected = LocalDate.of(2023, 5, 17);
        // WHEN
        LocalDate actual = OffsetDateTimeConversions.toLocalDate(expected, converter);
        // THEN
        assertEquals(expected, actual);
    }

    @Test
    void toLocalDate_givenDateObject_returnsCorrespondingLocalDate() {
        // GIVEN
        // 2022‑03‑15T00:00:00Z
        Instant instant = Instant.parse("2022-03-15T00:00:00Z");
        Date date = Date.from(instant);
        LocalDate expected = LocalDate.of(2022, 3, 15);
        // WHEN
        LocalDate actual = OffsetDateTimeConversions.toLocalDate(date, converter);
        // THEN
        assertEquals(expected, actual);
    }

    @Test
    void toLocalDate_givenString_returnsParsedLocalDate() {
        // GIVEN
        String source = "2022-04-01";
        LocalDate expected = LocalDate.of(2022, 4, 1);
        // WHEN
        LocalDate actual = OffsetDateTimeConversions.toLocalDate(source, converter);
        // THEN
        assertEquals(expected, actual);
    }

    @Test
    void toLocalDate_givenNull_returnsNull() {
        // GIVEN
        Object source = null;
        // WHEN
        LocalDate actual = OffsetDateTimeConversions.toLocalDate(source, converter);
        // THEN
        assertNull(actual);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("validConversionsProvider")
    void toLocalDate_validConversions(Object from, LocalDate expected, String description) {
        LocalDate actual = OffsetDateTimeConversions.toLocalDate(from, null);
        assertEquals(expected, actual, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("edgeCaseConversionsProvider")
    void toLocalDate_edgeCases(Object from, LocalDate expected, String description) {
        LocalDate actual = OffsetDateTimeConversions.toLocalDate(from, null);
        assertEquals(expected, actual, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("invalidInputsProvider")
    void toLocalDate_invalidInputs(Object from, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> OffsetDateTimeConversions.toLocalDate(from, null), description);
    }

    // -----------------------------------------------------------------
    @Test
    void toLocalDate_nullSource_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> OffsetDateTimeConversions.toLocalDate(null, null), "Passing a null source object should throw a NullPointerException.");
    }

    @Test
    void toLocalDate_nonNullConverter_stillWorks() {
        // GIVEN
        ZonedDateTime zdt = ZonedDateTime.parse("2023-05-15T00:00:00Z");
        LocalDate expected = LocalDate.of(2023, 5, 15);
        // WHEN
        LocalDate actual = OffsetDateTimeConversions.toLocalDate(zdt, new Converter(new SimpleConverterOptions()));
        // THEN
        assertEquals(expected, actual);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("unsupportedNumericProvider")
    void toLocalDate_unsupportedNumericTypes(Object from, String description) {
        assertThrows(IllegalArgumentException.class, () -> OffsetDateTimeConversions.toLocalDate(from, null), description);
    }
}