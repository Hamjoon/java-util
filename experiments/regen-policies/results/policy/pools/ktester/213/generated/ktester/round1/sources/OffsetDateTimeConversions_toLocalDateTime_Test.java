package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import java.sql.Timestamp;

@ExtendWith(MockitoExtension.class)
class OffsetDateTimeConversions_toLocalDateTime_Test {

    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // Initialise a Converter that will be reused for all test cases.
        // ConverterOptions is abstract; we use an anonymous subclass for a concrete instance.
        converter = new Converter(new ConverterOptions() {
        });
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static Converter reference.
        converter = null;
    }

    static Stream<Arguments> successfulConversionsProvider() {
        return Stream.of(// ZonedDateTime (UTC)
        Arguments.of("Converts a ZonedDateTime (UTC) to its LocalDateTime component.", ZonedDateTime.of(2023, 5, 10, 14, 30, 0, 0, ZoneOffset.UTC), LocalDateTime.of(2023, 5, 10, 14, 30, 0)), // OffsetDateTime with negative offset
        Arguments.of("Converts an OffsetDateTime to its LocalDateTime, ignoring the offset.", OffsetDateTime.of(2022, 12, 31, 23, 59, 59, 0, ZoneOffset.ofHours(-5)), LocalDateTime.of(2022, 12, 31, 23, 59, 59)), // Already a LocalDateTime
        Arguments.of("When the source object is already a LocalDateTime, it is returned unchanged.", LocalDateTime.of(2021, 1, 1, 0, 0, 0), LocalDateTime.of(2021, 1, 1, 0, 0, 0)), // java.util.Date (epoch 0)
        Arguments.of("Converts a java.util.Date (epoch 0) to LocalDateTime using the system default time‑zone.", new Date(0L), LocalDateTime.ofInstant(Instant.ofEpochMilli(0L), ZoneId.systemDefault())), // java.sql.Timestamp
        Arguments.of("Converts a java.sql Timestamp to the equivalent LocalDateTime.", Timestamp.valueOf("2020-06-15 08:45:30"), LocalDateTime.of(2020, 6, 15, 8, 45, 30)), // Instant
        Arguments.of("Converts an Instant to LocalDateTime using the system default zone.", Instant.parse("2024-03-01T12:00:00Z"), LocalDateTime.ofInstant(Instant.parse("2024-03-01T12:00:00Z"), ZoneId.systemDefault())), // Long epoch milliseconds
        Arguments.of("Converts a Long representing epoch milliseconds to LocalDateTime.", Long.valueOf(1_640_995_200_000L), LocalDateTime.ofInstant(Instant.ofEpochMilli(1_640_995_200_000L), ZoneId.systemDefault())), // ISO‑8601 date‑time string without offset
        Arguments.of("Parses an ISO‑8601 date‑time string to LocalDateTime.", "2023-08-15T12:34:56", LocalDateTime.parse("2023-08-15T12:34:56")));
    }

    static Stream<Arguments> dateOnlyTypesProvider() {
        return Stream.of(Arguments.of("A LocalDate should be converted to a LocalDateTime at the start of the day (midnight).", LocalDate.of(2021, 12, 31), LocalDateTime.of(2021, 12, 31, 0, 0)), Arguments.of("A YearMonth is converted to the first day of that month at midnight.", YearMonth.of(2020, 2), LocalDateTime.of(2020, 2, 1, 0, 0)), Arguments.of("A Year is converted to January 1st of that year at midnight.", Year.of(1999), LocalDateTime.of(1999, 1, 1, 0, 0)));
    }

    static Stream<Arguments> stringParsingVariationsProvider() {
        return Stream.of(Arguments.of("ISO‑8601 string that includes a zone offset; the offset is ignored after conversion to LocalDateTime.", "2023-08-15T12:34:56+02:00", LocalDateTime.of(2023, 8, 15, 12, 34, 56)), Arguments.of("Date‑only ISO string is parsed and interpreted as midnight of that date.", "2023-08-15", LocalDateTime.of(2023, 8, 15, 0, 0)));
    }

    static Stream<Arguments> invalidStringFormatsProvider() {
        return Stream.of(Arguments.of("String with an impossible date (Feb 30) should cause a DateTimeParseException.", "2023-02-30T12:00:00"), Arguments.of("Completely non‑date string should cause a DateTimeParseException.", "not-a-date"), Arguments.of("Time‑only ISO string cannot be parsed to a LocalDateTime and should throw DateTimeParseException.", "12:34:56"));
    }

    static Stream<Arguments> unsupportedTemporalTypesProvider() {
        return Stream.of(Arguments.of("LocalTime cannot be converted to LocalDateTime; method should throw IllegalArgumentException.", LocalTime.of(12, 34, 56)), Arguments.of("OffsetTime is not supported for conversion to LocalDateTime and should raise IllegalArgumentException.", OffsetTime.of(12, 34, 56, 0, ZoneOffset.UTC)), Arguments.of("MonthDay lacks a year component; conversion to LocalDateTime is undefined and should throw IllegalArgumentException.", MonthDay.of(2, 29)));
    }

    static Stream<Arguments> unsupportedNonTemporalTypesProvider() {
        return Stream.of(Arguments.of("A generic Map cannot be converted to LocalDateTime; method should throw IllegalArgumentException.", new HashMap<>()), Arguments.of("BigDecimal is not a supported source type for LocalDateTime conversion; expect IllegalArgumentException.", new java.math.BigDecimal("123.45")));
    }

    @Test
    void toLocalDateTime_givenOffsetDateTime_returnsSameLocalDateTime() {
        // GIVEN
        OffsetDateTime odt = OffsetDateTime.of(2023, 8, 15, 12, 34, 56, 0, ZoneOffset.ofHours(2));
        // WHEN
        LocalDateTime result = OffsetDateTimeConversions.toLocalDateTime(odt, converter);
        // THEN
        LocalDateTime expected = odt.toLocalDateTime();
        assertEquals(expected, result);
    }

    @Test
    void toLocalDateTime_givenStringWithOffset_returnsParsedLocalDateTime() {
        // GIVEN
        String isoString = "2023-08-15T12:34:56+02:00";
        // WHEN
        LocalDateTime result = OffsetDateTimeConversions.toLocalDateTime(isoString, converter);
        // THEN
        LocalDateTime expected = LocalDateTime.of(2023, 8, 15, 12, 34, 56);
        assertEquals(expected, result);
    }

    @Test
    void toLocalDateTime_givenZonedDateTime_returnsCorrespondingLocalDateTime() {
        // GIVEN
        java.time.ZonedDateTime zdt = java.time.ZonedDateTime.of(2023, 8, 15, 12, 34, 56, 0, ZoneOffset.ofHours(2));
        // WHEN
        LocalDateTime result = OffsetDateTimeConversions.toLocalDateTime(zdt, converter);
        // THEN
        LocalDateTime expected = zdt.toLocalDateTime();
        assertEquals(expected, result);
    }

    @Test
    void toLocalDateTime_givenInstant_returnsLocalDateTimeInSystemDefaultZone() {
        // GIVEN
        java.time.Instant instant = java.time.Instant.parse("2023-08-15T10:34:56Z");
        // WHEN
        LocalDateTime result = OffsetDateTimeConversions.toLocalDateTime(instant, converter);
        // THEN
        OffsetDateTime odt = instant.atOffset(ZoneOffset.systemDefault().getRules().getOffset(instant));
        LocalDateTime expected = odt.toLocalDateTime();
        assertEquals(expected, result);
    }

    /**
     * Successful conversion scenarios.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("successfulConversionsProvider")
    void successfulConversions(String description, Object from, LocalDateTime expected) {
        LocalDateTime actual = OffsetDateTimeConversions.toLocalDateTime(from, null);
        assertEquals(expected, actual, description);
    }

    /**
     * Null handling – source is null.
     */
    @Test
    void nullHandling_returnsNullWhenSourceIsNull() {
        assertNull(OffsetDateTimeConversions.toLocalDateTime(null, null), "When the source object is null the conversion should return null.");
    }

    /**
     * Calendar conversion.
     */
    @Test
    void calendarConversion_returnsEquivalentLocalDateTime() {
        // GregorianCalendar uses zero‑based months; Calendar.MARCH == 2.
        Calendar cal = new GregorianCalendar(2022, Calendar.MARCH, 15, 10, 20, 30);
        // ensure default zone is used
        cal.setTimeZone(TimeZone.getDefault());
        LocalDateTime expected = LocalDateTime.ofInstant(cal.toInstant(), ZoneId.systemDefault());
        LocalDateTime actual = OffsetDateTimeConversions.toLocalDateTime(cal, null);
        assertEquals(expected, actual, "Converts a java.util.Calendar (with explicit fields) to the equivalent LocalDateTime using the calendar's instant and the system default zone.");
    }

    /**
     * Date‑only types (LocalDate, YearMonth, Year).
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("dateOnlyTypesProvider")
    void dateOnlyTypes(String description, Object from, LocalDateTime expected) {
        LocalDateTime actual = OffsetDateTimeConversions.toLocalDateTime(from, null);
        assertEquals(expected, actual, description);
    }

    /**
     * String parsing variations (offset, date‑only).
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("stringParsingVariationsProvider")
    void stringParsingVariations(String description, String from, LocalDateTime expected) {
        LocalDateTime actual = OffsetDateTimeConversions.toLocalDateTime(from, null);
        assertEquals(expected, actual, description);
    }

    /**
     * Unsupported source type – should raise IllegalArgumentException.
     */
    @Test
    void unsupportedSourceType_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> OffsetDateTimeConversions.toLocalDateTime(Boolean.TRUE, null), "Passing a type that cannot be converted (e.g., Boolean) should result in an IllegalArgumentException.");
    }

    /**
     * Non‑null converter argument – source already a LocalDateTime.
     */
    @Test
    void nonNullConverterArgument_sourceIsLocalDateTime_returnsSameInstance() {
        LocalDateTime source = LocalDateTime.of(2022, 5, 20, 9, 15, 0);
        // default options, no special behaviour
        Converter customConverter = new Converter(new ConverterOptions() {
        });
        LocalDateTime result = OffsetDateTimeConversions.toLocalDateTime(source, customConverter);
        assertEquals(source, result, "When a non‑null Converter is supplied but the source is already a LocalDateTime, the method should simply return the original value.");
    }

    /**
     * Invalid string formats – expect DateTimeParseException.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("invalidStringFormatsProvider")
    void invalidStringFormats(String description, String from) {
        assertThrows(DateTimeParseException.class, () -> OffsetDateTimeConversions.toLocalDateTime(from, null), description);
    }

    /**
     * Unsupported temporal types – expect IllegalArgumentException.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("unsupportedTemporalTypesProvider")
    void unsupportedTemporalTypes(String description, Object from) {
        assertThrows(IllegalArgumentException.class, () -> OffsetDateTimeConversions.toLocalDateTime(from, null), description);
    }

    /**
     * Unsupported non‑temporal types – expect IllegalArgumentException.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("unsupportedNonTemporalTypesProvider")
    void unsupportedNonTemporalTypes(String description, Object from) {
        assertThrows(IllegalArgumentException.class, () -> OffsetDateTimeConversions.toLocalDateTime(from, null), description);
    }
}
