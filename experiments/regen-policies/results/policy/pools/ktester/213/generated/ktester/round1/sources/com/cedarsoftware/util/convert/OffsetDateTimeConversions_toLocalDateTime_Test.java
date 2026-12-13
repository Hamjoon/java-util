package com.cedarsoftware.util.convert;

import java.time.*;
import java.time.format.DateTimeParseException;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class OffsetDateTimeConversions_toLocalDateTime_Test {

    private static Converter converter;

    //     @BeforeAll
    static void setupBeforeAll() {
        // Initialise a Converter that will be reused for all test cases.
        // ConverterOptions is abstract; we use an anonymous subclass for a concrete instance.
        converter = new Converter(new ConverterOptions() {
        });
    }

    //     @AfterAll
    static void teardownAfterAll() {
        // Release the static Converter reference.
        converter = null;
    }

    // -----------------------------------------------------------------
//     static Stream<Arguments> successfulConversionsProvider() {
//         return Stream.of(// ZonedDateTime (UTC)
//         Arguments.of("Converts a ZonedDateTime (UTC) to its LocalDateTime component.", ZonedDateTime.of(2023, 5, 10, 14, 30, 0, 0, ZoneOffset.UTC), LocalDateTime.of(2023, 5, 10, 14, 30, 0)), // OffsetDateTime with negative offset
//         Arguments.of("Converts an OffsetDateTime to its LocalDateTime, ignoring the offset.", OffsetDateTime.of(2022, 12, 31, 23, 59, 59, 0, ZoneOffset.ofHours(-5)), LocalDateTime.of(2022, 12, 31, 23, 59, 59)), // Already a LocalDateTime
//         Arguments.of("When the source object is already a LocalDateTime, it is returned unchanged.", LocalDateTime.of(2021, 1, 1, 0, 0, 0), LocalDateTime.of(2021, 1, 1, 0, 0, 0)), // java.util.Date (epoch 0)
//         Arguments.of("Converts a java.util.Date (epoch 0) to LocalDateTime using the system default time‑zone.", new Date(0L), LocalDateTime.ofInstant(Instant.ofEpochMilli(0L), ZoneId.systemDefault())), // java.sql.Timestamp
//         Arguments.of("Converts a java.sql Timestamp to the equivalent LocalDateTime.", Timestamp.valueOf("2020-06-15 08:45:30"), LocalDateTime.of(2020, 6, 15, 8, 45, 30)), // Instant
//         Arguments.of("Converts an Instant to LocalDateTime using the system default zone.", Instant.parse("2024-03-01T12:00:00Z"), LocalDateTime.ofInstant(Instant.parse("2024-03-01T12:00:00Z"), ZoneId.systemDefault())), // Long epoch milliseconds
//         Arguments.of("Converts a Long representing epoch milliseconds to LocalDateTime.", Long.valueOf(1_640_995_200_000L), LocalDateTime.ofInstant(Instant.ofEpochMilli(1_640_995_200_000L), ZoneId.systemDefault())), // ISO‑8601 date‑time string without offset
//         Arguments.of("Parses an ISO‑8601 date‑time string to LocalDateTime.", "2023-08-15T12:34:56", LocalDateTime.parse("2023-08-15T12:34:56")));
//     }

//     static Stream<Arguments> dateOnlyTypesProvider() {
//         return Stream.of(Arguments.of("A LocalDate should be converted to a LocalDateTime at the start of the day (midnight).", LocalDate.of(2021, 12, 31), LocalDateTime.of(2021, 12, 31, 0, 0)), Arguments.of("A YearMonth is converted to the first day of that month at midnight.", YearMonth.of(2020, 2), LocalDateTime.of(2020, 2, 1, 0, 0)), Arguments.of("A Year is converted to January 1st of that year at midnight.", Year.of(1999), LocalDateTime.of(1999, 1, 1, 0, 0)));
//     }

//     static Stream<Arguments> stringParsingVariationsProvider() {
//         return Stream.of(Arguments.of("ISO‑8601 string that includes a zone offset; the offset is ignored after conversion to LocalDateTime.", "2023-08-15T12:34:56+02:00", LocalDateTime.of(2023, 8, 15, 12, 34, 56)), Arguments.of("Date‑only ISO string is parsed and interpreted as midnight of that date.", "2023-08-15", LocalDateTime.of(2023, 8, 15, 0, 0)));
//     }

//     static Stream<Arguments> invalidStringFormatsProvider() {
//         return Stream.of(Arguments.of("String with an impossible date (Feb 30) should cause a DateTimeParseException.", "2023-02-30T12:00:00"), Arguments.of("Completely non‑date string should cause a DateTimeParseException.", "not-a-date"), Arguments.of("Time‑only ISO string cannot be parsed to a LocalDateTime and should throw DateTimeParseException.", "12:34:56"));
//     }

//     static Stream<Arguments> unsupportedTemporalTypesProvider() {
//         return Stream.of(Arguments.of("LocalTime cannot be converted to LocalDateTime; method should throw IllegalArgumentException.", LocalTime.of(12, 34, 56)), Arguments.of("OffsetTime is not supported for conversion to LocalDateTime and should raise IllegalArgumentException.", OffsetTime.of(12, 34, 56, 0, ZoneOffset.UTC)), Arguments.of("MonthDay lacks a year component; conversion to LocalDateTime is undefined and should throw IllegalArgumentException.", MonthDay.of(2, 29)));
//     }

//     static Stream<Arguments> unsupportedNonTemporalTypesProvider() {
//         return Stream.of(Arguments.of("A generic Map cannot be converted to LocalDateTime; method should throw IllegalArgumentException.", new HashMap<>()), Arguments.of("BigDecimal is not a supported source type for LocalDateTime conversion; expect IllegalArgumentException.", new BigDecimal("123.45")));
//     }

    // -----------------------------------------------------------------
    @Test
    void toLocalDateTime_givenOffsetDateTime_returnsSameLocalDateTime() {
        OffsetDateTime odt = OffsetDateTime.of(2023, 8, 15, 12, 34, 56, 0, ZoneOffset.ofHours(2));
        LocalDateTime result = OffsetDateTimeConversions.toLocalDateTime(odt, converter);
        assertEquals(odt.toLocalDateTime(), result);
    }

    @Test
    void toLocalDateTime_givenStringWithOffset_returnsParsedLocalDateTime() {
        String isoString = "2023-08-15T12:34:56+02:00";
        LocalDateTime result = OffsetDateTimeConversions.toLocalDateTime(isoString, converter);
        LocalDateTime expected = LocalDateTime.of(2023, 8, 15, 12, 34, 56);
        assertEquals(expected, result);
    }

    @Test
    void toLocalDateTime_givenZonedDateTime_returnsCorrespondingLocalDateTime() {
        ZonedDateTime zdt = ZonedDateTime.of(2023, 8, 15, 12, 34, 56, 0, ZoneOffset.ofHours(2));
        LocalDateTime result = OffsetDateTimeConversions.toLocalDateTime(zdt, converter);
        assertEquals(zdt.toLocalDateTime(), result);
    }

    @Test
    void toLocalDateTime_givenInstant_returnsLocalDateTimeInSystemDefaultZone() {
        Instant instant = Instant.parse("2023-08-15T10:34:56Z");
        LocalDateTime result = OffsetDateTimeConversions.toLocalDateTime(instant, converter);
        OffsetDateTime odt = instant.atOffset(ZoneOffset.systemDefault().getRules().getOffset(instant));
        assertEquals(odt.toLocalDateTime(), result);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("successfulConversionsProvider")
    void successfulConversions(String description, Object from, LocalDateTime expected) {
        LocalDateTime actual = OffsetDateTimeConversions.toLocalDateTime(from, null);
        assertEquals(expected, actual, description);
    }

    @Test
    void nullHandling_returnsNullWhenSourceIsNull() {
        assertNull(OffsetDateTimeConversions.toLocalDateTime(null, null), "When the source object is null the conversion should return null.");
    }

    @Test
    void calendarConversion_returnsEquivalentLocalDateTime() {
        Calendar cal = new GregorianCalendar(2022, Calendar.MARCH, 15, 10, 20, 30);
        cal.setTimeZone(TimeZone.getDefault());
        LocalDateTime expected = LocalDateTime.ofInstant(cal.toInstant(), ZoneId.systemDefault());
        LocalDateTime actual = OffsetDateTimeConversions.toLocalDateTime(cal, null);
        assertEquals(expected, actual, "Converts a java.util.Calendar (with explicit fields) to the equivalent LocalDateTime using the calendar's instant and the system default zone.");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("dateOnlyTypesProvider")
    void dateOnlyTypes(String description, Object from, LocalDateTime expected) {
        LocalDateTime actual = OffsetDateTimeConversions.toLocalDateTime(from, null);
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("stringParsingVariationsProvider")
    void stringParsingVariations(String description, String from, LocalDateTime expected) {
        LocalDateTime actual = OffsetDateTimeConversions.toLocalDateTime(from, null);
        assertEquals(expected, actual, description);
    }

    @Test
    void unsupportedSourceType_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> OffsetDateTimeConversions.toLocalDateTime(Boolean.TRUE, null), "Passing a type that cannot be converted (e.g., Boolean) should result in an IllegalArgumentException.");
    }

    @Test
    void nonNullConverterArgument_sourceIsLocalDateTime_returnsSameInstance() {
        LocalDateTime source = LocalDateTime.of(2022, 5, 20, 9, 15, 0);
        Converter customConverter = new Converter(new ConverterOptions() {
        });
        LocalDateTime result = OffsetDateTimeConversions.toLocalDateTime(source, customConverter);
        assertEquals(source, result, "When a non‑null Converter is supplied but the source is already a LocalDateTime, the method should simply return the original value.");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("invalidStringFormatsProvider")
    void invalidStringFormats(String description, String from) {
        assertThrows(DateTimeParseException.class, () -> OffsetDateTimeConversions.toLocalDateTime(from, null), description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("unsupportedTemporalTypesProvider")
    void unsupportedTemporalTypes(String description, Object from) {
        assertThrows(IllegalArgumentException.class, () -> OffsetDateTimeConversions.toLocalDateTime(from, null), description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("unsupportedNonTemporalTypesProvider")
    void unsupportedNonTemporalTypes(String description, Object from) {
        assertThrows(IllegalArgumentException.class, () -> OffsetDateTimeConversions.toLocalDateTime(from, null), description);
    }
}