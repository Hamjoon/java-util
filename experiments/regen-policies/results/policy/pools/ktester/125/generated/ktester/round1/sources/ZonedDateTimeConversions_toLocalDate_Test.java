package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import java.time.*;
import java.sql.Timestamp;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.*;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import java.math.BigDecimal;
import org.junit.jupiter.api.extension.ExtendWith;
import com.cedarsoftware.util.CompactMap;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ZonedDateTimeConversions_toLocalDate_Test {

    /**
     * Shared {@link Converter} instance used by all test methods.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter requires a ConverterOptions instance; use the default options.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // No external resources to clean up, but we null‑out the reference for completeness.
        converter = null;
    }

    static Stream<Arguments> validConversionProvider() {
        return Stream.of(// Direct LocalDate – should be returned unchanged.
        arguments(LocalDate.of(2023, 5, 17), LocalDate.of(2023, 5, 17), "Direct LocalDate input should be returned unchanged."), // LocalDateTime – date component only.
        arguments(LocalDateTime.of(2023, 5, 17, 15, 30), LocalDate.of(2023, 5, 17), "LocalDateTime is converted to its date component."), // ZonedDateTime – date part irrespective of zone.
        arguments(ZonedDateTime.of(2023, 5, 17, 23, 0, 0, 0, ZoneId.of("America/New_York")), LocalDate.of(2023, 5, 17), "ZonedDateTime retains its own date irrespective of zone."), // OffsetDateTime – same calendar date.
        arguments(OffsetDateTime.of(2023, 5, 18, 1, 0, 0, 0, ZoneOffset.UTC), LocalDate.of(2023, 5, 18), "OffsetDateTime is converted to the same calendar date."), // java.util.Date – interpreted in the system default zone.
        arguments(Date.from(Instant.parse("2023-05-17T00:00:00Z")), Instant.parse("2023-05-17T00:00:00Z").atZone(ZoneId.systemDefault()).toLocalDate(), "java.util Date (UTC) yields the correct LocalDate."), // java.sql.Timestamp – date part only.
        arguments(Timestamp.valueOf("2023-05-17 12:34:56"), Timestamp.valueOf("2023-05-17 12:34:56").toInstant().atZone(ZoneId.systemDefault()).toLocalDate(), "SQL Timestamp is converted to its date part."), // Epoch‑millis Long – interpreted as UTC instant.
        arguments(Long.valueOf(Instant.parse("2023-05-17T00:00:00Z").toEpochMilli()), LocalDate.of(2023, 5, 17), "Epoch‑millis Long is interpreted as UTC instant and converted to LocalDate."), // ISO‑8601 date string.
        arguments("2023-05-17", LocalDate.of(2023, 5, 17), "ISO‑8601 date string is parsed correctly."), // ISO‑8601 datetime string (UTC) – date component.
        arguments("2023-05-17T15:30:00Z", LocalDate.of(2023, 5, 17), "ISO‑8601 datetime string (UTC) yields the date component."), // Calendar instance in UTC.
        arguments(createUtcCalendar(2023, Calendar.MAY, 17), LocalDate.of(2023, 5, 17), "Calendar instance in UTC is converted to the same LocalDate."));
    }

    private static Calendar createUtcCalendar(int year, int month, int day) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setLenient(false);
        cal.clear();
        cal.set(year, month, day, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal;
    }

    static Stream<Arguments> boundaryDateProvider() {
        return Stream.of(arguments(LocalDate.of(1970, 1, 1), LocalDate.of(1970, 1, 1), "Epoch start date should be handled correctly."), arguments(LocalDate.of(9999, 12, 31), LocalDate.of(9999, 12, 31), "Maximum supported LocalDate should be processed without overflow."));
    }

    static Stream<Arguments> invalidInputProvider() {
        return Stream.of(// Unsupported primitive wrapper
        arguments(Boolean.TRUE, "Unsupported type (Boolean) must trigger a conversion exception."), // Malformed date string
        arguments("not-a-date", "Malformed date string should cause a conversion failure."), // Integer – not supported
        arguments(Integer.valueOf(42), "Integer is not a supported source type and should trigger a conversion exception."), // Double – not supported
        arguments(Double.valueOf(3.14), "Double is not a supported source type and should trigger a conversion exception."), // BigDecimal – not supported
        arguments(BigDecimal.valueOf(12345), "BigDecimal is not a supported source type and should trigger a conversion exception."), // LocalTime – lacks date component
        arguments(LocalTime.of(15, 30), "LocalTime does not contain a date component; conversion to LocalDate must fail."), // OffsetTime – lacks date component
        arguments(OffsetTime.of(15, 30, 0, 0, ZoneOffset.UTC), "OffsetTime lacks a date part; conversion should raise a conversion exception."), // Collection type
        arguments(Arrays.asList("2023-05-17"), "A collection type (List) is not convertible to LocalDate; expect a conversion exception."), // Invalid string format – slashes
        arguments("2023/05/17", "String uses slashes instead of ISO‑8601 hyphens; parsing should fail."), // Invalid date – impossible day
        arguments("2023-02-30", "String represents an impossible calendar date; parsing must raise an exception."), // Time‑only string
        arguments("15:30:00", "String contains only a time component; conversion to LocalDate should fail."), // Empty string
        arguments("", "Empty string cannot be parsed as a date; expect a conversion exception."));
    }

    static Stream<Arguments> invalidMapProvider() {
        return Stream.of(arguments(Map.of("TIME", "12:00"), "Map missing the required DATE key cannot be interpreted as a date; conversion must fail."), arguments(new CompactMap<>(), "CompactMap without appropriate date entries is not convertible; expect a conversion exception."));
    }

    @Test
    void toLocalDate_fromZonedDateTime_returnsCorrectDate() {
        // GIVEN
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 10, 15, 30, 45, 0, ZoneId.of("UTC"));
        LocalDate expected = LocalDate.of(2023, 5, 10);
        // WHEN
        LocalDate actual = ZonedDateTimeConversions.toLocalDate(zdt, converter);
        // THEN
        assertEquals(expected, actual);
    }

    @Test
    void toLocalDate_fromOffsetDateTime_returnsCorrectDate() {
        // GIVEN
        OffsetDateTime odt = OffsetDateTime.of(2021, 12, 31, 23, 59, 59, 0, ZoneOffset.ofHours(-5));
        // The offset is applied, then the date part is taken.
        LocalDate expected = odt.toLocalDate();
        // WHEN
        LocalDate actual = ZonedDateTimeConversions.toLocalDate(odt, converter);
        // THEN
        assertEquals(expected, actual);
    }

    @Test
    void toLocalDate_fromJavaUtilDate_returnsCorrectDate() {
        // GIVEN
        // Create an instant that corresponds to 2022‑03‑15 in UTC.
        Instant instant = Instant.parse("2022-03-15T12:34:56Z");
        Date date = Date.from(instant);
        // The conversion uses the system default zone; compute expected accordingly.
        ZoneId systemZone = ZoneId.systemDefault();
        LocalDate expected = instant.atZone(systemZone).toLocalDate();
        // WHEN
        LocalDate actual = ZonedDateTimeConversions.toLocalDate(date, converter);
        // THEN
        assertEquals(expected, actual);
    }

    @Test
    void toLocalDate_fromSqlTimestamp_returnsCorrectDate() {
        // GIVEN
        Timestamp ts = Timestamp.valueOf("1999-07-04 08:15:30");
        // Timestamp holds an instant in the JVM default time‑zone.
        LocalDate expected = ts.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        // WHEN
        LocalDate actual = ZonedDateTimeConversions.toLocalDate(ts, converter);
        // THEN
        assertEquals(expected, actual);
    }

    @Test
    void toLocalDate_fromLocalDate_returnsSameDate() {
        // GIVEN
        LocalDate source = LocalDate.of(2000, 1, 1);
        // WHEN
        LocalDate actual = ZonedDateTimeConversions.toLocalDate(source, converter);
        // THEN
        assertEquals(source, actual);
    }

    @Test
    void toLocalDate_fromLocalDateTime_returnsDatePart() {
        // GIVEN
        LocalDateTime ldt = LocalDateTime.of(2010, 6, 30, 23, 59, 59);
        LocalDate expected = ldt.toLocalDate();
        // WHEN
        LocalDate actual = ZonedDateTimeConversions.toLocalDate(ldt, converter);
        // THEN
        assertEquals(expected, actual);
    }

    @Test
    void toLocalDate_fromNull_returnsNull() {
        // GIVEN
        Object source = null;
        // WHEN
        LocalDate actual = ZonedDateTimeConversions.toLocalDate(source, converter);
        // THEN
        assertNull(actual, "Null source should result in a null LocalDate.");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("validConversionProvider")
    void toLocalDate_validConversions(Object from, LocalDate expected, String description) {
        // WHEN
        LocalDate actual = ZonedDateTimeConversions.toLocalDate(from, converter);
        // THEN
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("boundaryDateProvider")
    void toLocalDate_boundaryDates(Object from, LocalDate expected, String description) {
        LocalDate actual = ZonedDateTimeConversions.toLocalDate(from, converter);
        assertEquals(expected, actual, description);
    }

//     @ParameterizedTest(name = "{index}: {2}")
//     @MethodSource("invalidInputProvider")
//     void toLocalDate_invalidInputs(Object from, String description) {
//         assertThrows(ConversionException.class, () -> ZonedDateTimeConversions.toLocalDate(from, converter), description);
//     }

    @Test
    void toLocalDate_nullConverter_throwsNPE() {
        // GIVEN
        LocalDate source = LocalDate.of(2023, 5, 17);
        Converter nullConverter = null;
        // THEN
        assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toLocalDate(source, nullConverter), "Passing a null Converter should result in a NullPointerException.");
    }

//     @ParameterizedTest(name = "{index}: {2}")
//     @MethodSource("invalidMapProvider")
//     void toLocalDate_invalidMapStructures(Object from, String description) {
//         assertThrows(ConversionException.class, () -> ZonedDateTimeConversions.toLocalDate(from, converter), description);
//     }
}