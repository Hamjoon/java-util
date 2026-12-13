package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StringConversions_toLocalDate_Test {

    /**
     * shared Converter instance used by all tests
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter class requires a non‑null ConverterOptions argument.
        // A default instance is adequate for the conversion methods used in these tests.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference – not strictly necessary but keeps the pattern tidy.
        converter = null;
    }

    private static Stream<Arguments> stringInputProvider() {
        return Stream.of(Arguments.of("ISO‑8601 instant string with UTC zone", "2023-05-17T15:30:00Z", "2023-05-17"), Arguments.of("ISO‑8601 date‑only string (treated as start of day)", "2023-05-17", "2023-05-17"), Arguments.of("String with offset that crosses midnight when normalized to UTC", "2023-02-28T23:59:59-05:00", // Compute expected using system default zone to avoid hard‑coding a zone
        ZonedDateTime.parse("2023-02-28T23:59:59-05:00").withZoneSameInstant(ZoneId.systemDefault()).toLocalDate().toString()));
    }

    private static Stream<Arguments> javaTimeObjectProvider() {
        return Stream.of(Arguments.of("Direct LocalDate instance", LocalDate.of(2021, 12, 31), "2021-12-31"), Arguments.of("LocalDateTime without zone (system default zone)", LocalDateTime.of(2022, 1, 1, 0, 0), "2022-01-01"), Arguments.of("ZonedDateTime on a leap‑day", ZonedDateTime.of(2020, 2, 29, 12, 0, 0, 0, ZoneId.of("UTC")), "2020-02-29"), Arguments.of("Instant representing a moment in time", Instant.parse("2024-03-10T02:30:00Z"), Instant.parse("2024-03-10T02:30:00Z").atZone(ZoneId.systemDefault()).toLocalDate().toString()), Arguments.of("YearMonth interpreted as first day of month", YearMonth.of(2025, 7), "2025-07-01"), Arguments.of("MonthDay defaults to epoch year (1970)", MonthDay.of(12, 25), "1970-12-25"));
    }

    private static Stream<Arguments> legacyDateProvider() {
        // java.util.Date at epoch
        Date epochDate = new Date(0L);
        // Timestamp just before midnight UTC on 2023‑01‑01 (i.e., 2022‑12‑31 23:59:59 UTC)
        Timestamp ts = new Timestamp(1672531199000L);
        // Calendar in America/New_York set to 2021‑03‑14 02:30:00 (DST transition)
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("America/New_York"));
        cal.set(2021, Calendar.MARCH, 14, 2, 30, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return Stream.of(Arguments.of("java.util.Date at epoch", epochDate, "1970-01-01"), Arguments.of("Timestamp just before midnight UTC on 2023‑01‑01", ts, "2022-12-31"), Arguments.of("Calendar during DST transition", cal, "2021-03-14"));
    }

    private static Stream<Arguments> invalidInputProvider() {
        return Stream.of(// parsing failures
        Arguments.of("Non‑parseable string", "not-a-date", DateTimeParseException.class), // numeric type not recognized
        Arguments.of("Numeric type not recognized as temporal", 12345, DateTimeParseException.class), // unsupported types that should raise DateTimeException
        Arguments.of("Boolean cannot be interpreted as temporal", Boolean.TRUE, DateTimeException.class), Arguments.of("LocalTime lacks a date component", LocalTime.of(23, 59, 59), DateTimeException.class), Arguments.of("OffsetTime without a date", OffsetTime.of(12, 0, 0, 0, ZoneOffset.UTC), DateTimeException.class), Arguments.of("Duration is not an instant", Duration.ofHours(5), DateTimeException.class), Arguments.of("Period is not a concrete instant", Period.ofMonths(2), DateTimeException.class), // invalid zone identifier
        Arguments.of("Invalid zone identifier in string", "2023-05-17T15:30:00[Invalid/Zone]", DateTimeException.class), // malformed offset
        Arguments.of("Offset outside valid range", "2023-05-17T15:30:00+25:00", DateTimeParseException.class));
    }

    private static Stream<Arguments> boundaryDateProvider() {
        return Stream.of(Arguments.of("Minimum supported LocalDate", LocalDate.MIN, "-999999999-01-01"), Arguments.of("Maximum supported LocalDate", LocalDate.MAX, "+999999999-12-31"), Arguments.of("String representing the maximum ISO‑8601 date‑time", "+999999999-12-31T23:59:59Z", "+999999999-12-31"));
    }

    @Test
    void toLocalDate_givenLocalDate_returnsSameDate() {
        // given
        LocalDate input = LocalDate.of(2022, Month.MAY, 10);
        // when
        LocalDate result = StringConversions.toLocalDate(input, converter);
        // then
        assertEquals(input, result, "Conversion from LocalDate should return the same date");
    }

    @Test
    void toLocalDate_givenUtilDate_returnsCorrespondingLocalDate() {
        // given – a java.util.Date representing 2022‑03‑03 at midnight in the default zone
        Calendar cal = Calendar.getInstance();
        cal.set(2022, Calendar.MARCH, 3, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Date date = cal.getTime();
        LocalDate expected = date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        // when
        LocalDate result = StringConversions.toLocalDate(date, converter);
        // then
        assertEquals(expected, result, "Conversion from java.util.Date should yield the same LocalDate in the system default zone");
    }

    @Test
    void toLocalDate_givenZonedDateTime_returnsLocalDatePart() {
        // given – a ZonedDateTime with a known date component
        ZonedDateTime zdt = ZonedDateTime.of(2021, 12, 25, 15, 30, 45, 0, ZoneId.of("Europe/Paris"));
        LocalDate expected = zdt.toLocalDate();
        // when
        LocalDate result = StringConversions.toLocalDate(zdt, converter);
        // then
        assertEquals(expected, result, "Conversion from ZonedDateTime should return its LocalDate component");
    }

    @Test
    void toLocalDate_givenNull_returnsNull() {
        // given
        Object from = null;
        // when
        LocalDate result = StringConversions.toLocalDate(from, converter);
        // then
        assertNull(result, "Conversion of null should produce null");
    }

    @Test
    void toLocalDate_givenUnsupportedType_returnsNull() {
        // given – an object that the internal toZonedDateTime cannot handle (e.g., a plain Integer)
        Integer unsupported = 42;
        // when
        LocalDate result = StringConversions.toLocalDate(unsupported, converter);
        // then
        // The contract of toZonedDateTime is to return null for unsupported inputs,
        // therefore toLocalDate should also return null.
        assertNull(result, "Unsupported source types should result in null");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("stringInputProvider")
    void toLocalDate_givenStringInputs(String description, Object input, String expectedIso) {
        LocalDate expected = LocalDate.parse(expectedIso);
        LocalDate result = StringConversions.toLocalDate(input, converter);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("javaTimeObjectProvider")
    void toLocalDate_givenJavaTimeObjects(String description, Object input, String expectedIso) {
        LocalDate expected = LocalDate.parse(expectedIso);
        LocalDate result = StringConversions.toLocalDate(input, converter);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("legacyDateProvider")
    void toLocalDate_givenLegacyDates(String description, Object input, String expectedIso) {
        LocalDate expected = LocalDate.parse(expectedIso);
        LocalDate result = StringConversions.toLocalDate(input, converter);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("invalidInputProvider")
    void toLocalDate_givenInvalidInputs_throwsException(String description, Object input, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> StringConversions.toLocalDate(input, converter), description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("boundaryDateProvider")
    void toLocalDate_givenBoundaryDates(String description, Object input, String expectedIso) {
        LocalDate expected = LocalDate.parse(expectedIso);
        LocalDate result = StringConversions.toLocalDate(input, converter);
        assertEquals(expected, result, description);
    }
}