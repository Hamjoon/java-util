package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class BigDecimalConversions_toLocalDate_Test {

    /**
     * Shared Converter instance used for all tests.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter requires a ConverterOptions instance; use the default options.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the shared Converter reference.
        converter = null;
    }

    private static Stream<Arguments> sourceVarious() {
        return // java.util.Date (UTC)
        Stream.// java.util.Date (UTC)
        of(// java.time.LocalDateTime (date+time, no zone)
        Arguments.of(Date.from(Instant.parse("2023-05-15T00:00:00Z")), LocalDate.of(2023, 5, 15), "Convert java.util.Date (UTC) to LocalDate"), // java.time.ZonedDateTime (UTC)
        Arguments.of(LocalDateTime.of(2023, 5, 15, 10, 20, 30), LocalDate.of(2023, 5, 15), "Convert LocalDateTime to LocalDate, discarding time"), // java.time.Instant 2023‑05‑15T00:00:00Z
        Arguments.of(ZonedDateTime.of(2023, 5, 15, 23, 59, 59, 0, ZoneId.of("UTC")), LocalDate.of(2023, 5, 15), "Convert ZonedDateTime (UTC) to LocalDate"), // java.util.Calendar (GMT)
        Arguments.of(Instant.ofEpochSecond(1684108800L), LocalDate.of(2023, 5, 15), "Convert Instant to LocalDate"), // java.sql.Timestamp
        Arguments.of(createCalendarUTC(2023, Calendar.MAY, 15, 12, 0, 0), LocalDate.of(2023, 5, 15), "Convert Calendar (GMT) to LocalDate"), // java.time.OffsetDateTime with -04:00 offset
        Arguments.of(Timestamp.valueOf("2023-05-15 08:30:00"), LocalDate.of(2023, 5, 15), "Convert Timestamp to LocalDate"), // java.time.LocalDate (already a date)
        Arguments.of(OffsetDateTime.of(2023, 5, 15, 14, 0, 0, 0, ZoneOffset.ofHours(-4)), LocalDate.of(2023, 5, 15), "Convert OffsetDateTime (‑04:00) to LocalDate"), // ISO‑8601 date string
        Arguments.of(LocalDate.of(2023, 5, 15), LocalDate.of(2023, 5, 15), "Pass LocalDate directly"), Arguments.of("2023-05-15", LocalDate.of(2023, 5, 15), "Convert ISO‑8601 date string to LocalDate"));
    }

    private static Stream<Arguments> sourceTimezoneEdge() {
        return // OffsetDateTime +02:00 (midnight) should map to previous UTC day
        Stream.// OffsetDateTime +02:00 (midnight) should map to previous UTC day
        of(// ZonedDateTime in UTC+14 (Kiritimati) corresponds to previous UTC day
        Arguments.of(OffsetDateTime.of(2023, 5, 16, 0, 0, 0, 0, ZoneOffset.ofHours(2)), LocalDate.of(2023, 5, 15), "OffsetDateTime +02:00 shifts back one day"), Arguments.of(ZonedDateTime.of(2023, 5, 15, 0, 30, 0, 0, ZoneId.of("Pacific/Kiritimati")), LocalDate.of(2023, 5, 14), "ZonedDateTime UTC+14 maps to previous UTC date"));
    }

    private static Stream<Arguments> sourceDateEdge() {
        return // java.sql.Date
        Stream.// java.sql.Date
        of(// java.util.Date with negative epoch (1969‑12‑31)
        Arguments.of(java.sql.Date.valueOf("2023-05-15"), LocalDate.of(2023, 5, 15), "Convert java.sql.Date to LocalDate"), // Leap day LocalDate
        Arguments.of(new Date(-86_400_000L), LocalDate.of(1969, 12, 31), "Convert negative epoch Date to LocalDate"), // ISO‑8601 datetime string with UTC zone
        Arguments.of(LocalDate.of(2020, 2, 29), LocalDate.of(2020, 2, 29), "Leap‑day LocalDate should be unchanged"), // ISO‑8601 datetime string with +02:00 offset (shifts back a day)
        Arguments.of("2020-02-29T23:59:59Z", LocalDate.of(2020, 2, 29), "ISO‑8601 datetime string with Z should map to same date"), Arguments.of("2023-05-15T00:00:00+02:00", LocalDate.of(2023, 5, 14), "ISO‑8601 datetime with +02:00 offset shifts date back"));
    }

    private static Stream<Arguments> sourceUnsupportedTypes() {
        return Stream.of(Arguments.of(Boolean.TRUE, "Boolean source should cause IllegalArgumentException"), Arguments.of(Double.valueOf(3.14), "Double source should cause IllegalArgumentException"), Arguments.of(UUID.randomUUID(), "UUID source should cause IllegalArgumentException"), Arguments.of(ZoneId.of("UTC"), "ZoneId source should cause IllegalArgumentException"), Arguments.of(LocalTime.of(12, 30), "LocalTime source should cause IllegalArgumentException"), Arguments.of(Duration.ofHours(5), "Duration source should cause IllegalArgumentException"));
    }

    private static Stream<Arguments> sourceMalformedStrings() {
        return Stream.of(Arguments.of("not-a-date", "Non‑date string should cause DateTimeParseException"), Arguments.of("2023-13-01", "Invalid month should cause DateTimeParseException"), Arguments.of("2023-02-30T10:00:00Z", "Non‑existent calendar date should cause DateTimeParseException"));
    }

    private static Stream<Arguments> sourceNumericOverflow() {
        return Stream.of(Arguments.of(new BigDecimal(Long.MAX_VALUE).add(BigDecimal.ONE), "BigDecimal > Long.MAX_VALUE should cause IllegalArgumentException"), Arguments.of(BigDecimal.valueOf(Long.MIN_VALUE).subtract(BigDecimal.ONE), "BigDecimal < Long.MIN_VALUE should cause IllegalArgumentException"));
    }

    /**
     * Creates a {@link Calendar} set to the given UTC date‑time.
     */
    private static Calendar createCalendarUTC(int year, int month, int day, int hour, int minute, int second) {
        Calendar cal = GregorianCalendar.from(ZonedDateTime.of(year, month + 1, day, hour, minute, second, 0, ZoneOffset.UTC));
        cal.setTimeZone(TimeZone.getTimeZone("UTC"));
        return cal;
    }

    /**
     * Verify that a {@link BigDecimal} representing epoch seconds is correctly converted
     * to a {@link LocalDate}. The epoch value 1622505600 corresponds to 2021‑06‑01.
     */
    @Test
    void testToLocalDateFromBigDecimal() {
        // given
        // 2021-06-01T00:00:00Z
        BigDecimal epochSeconds = new BigDecimal("1622505600");
        // when
        LocalDate result = BigDecimalConversions.toLocalDate(epochSeconds, converter);
        // then
        assertNotNull(result, "Resulting LocalDate should not be null");
        assertEquals(LocalDate.of(2021, 6, 1), result, "BigDecimal epoch seconds should map to 2021-06-01");
    }

    /**
     * Verify that passing {@code null} as the source returns {@code null}.
     */
    @Test
    void testToLocalDateFromNull() {
        // when
        LocalDate result = BigDecimalConversions.toLocalDate(null, converter);
        // then
        assertNull(result, "Converting null should return null");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("sourceVarious")
    void testToLocalDateVariousSupportedTypes(Object from, LocalDate expected, String description) {
        LocalDate result = BigDecimalConversions.toLocalDate(from, converter);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("sourceTimezoneEdge")
    void testToLocalDateTimezoneEdgeCases(Object from, LocalDate expected, String description) {
        LocalDate result = BigDecimalConversions.toLocalDate(from, converter);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("sourceDateEdge")
    void testToLocalDateDateEdgeCases(Object from, LocalDate expected, String description) {
        LocalDate result = BigDecimalConversions.toLocalDate(from, converter);
        assertEquals(expected, result, description);
    }

    @Test
    void testToLocalDateNullConverter() {
        LocalDate input = LocalDate.of(2023, 5, 15);
        assertThrows(NullPointerException.class, () -> BigDecimalConversions.toLocalDate(input, null), "Passing a null Converter should throw NullPointerException");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("sourceUnsupportedTypes")
    void testToLocalDateUnsupportedTypes(Object from, String description) {
        assertThrows(IllegalArgumentException.class, () -> BigDecimalConversions.toLocalDate(from, converter), description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("sourceMalformedStrings")
    void testToLocalDateMalformedStrings(String input, String description) {
        assertThrows(DateTimeParseException.class, () -> BigDecimalConversions.toLocalDate(input, converter), description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("sourceNumericOverflow")
    void testToLocalDateNumericOverflow(BigDecimal from, String description) {
        assertThrows(IllegalArgumentException.class, () -> BigDecimalConversions.toLocalDate(from, converter), description);
    }
}