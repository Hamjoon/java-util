package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.*;
import java.util.*;
import java.sql.Timestamp;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.format.DateTimeParseException;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DateConversions_toLocalDate_Test {

    /**
     * Converter used for all test cases.
     */
    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // The Converter now requires a ConverterOptions instance.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up between tests.
        converter = null;
    }

    private static Stream<Arguments> validConversionsProvider() {
        return Stream.of(// LocalDate
        Arguments.of(LocalDate.of(2023, 8, 15), LocalDate.of(2023, 8, 15), "Pass a LocalDate instance; the method should return the same date unchanged."), // LocalDateTime
        Arguments.of(LocalDateTime.of(2023, 8, 15, 13, 45, 30), LocalDate.of(2023, 8, 15), "Pass a LocalDateTime; the date part should be extracted correctly."), // java.util.Date (UTC midnight)
        Arguments.of(Date.from(Instant.parse("2023-08-15T00:00:00Z")), LocalDate.of(2023, 8, 15), "Pass a java.util.Date representing midnight UTC; the resulting LocalDate should match the UTC date."), // java.sql.Timestamp
        Arguments.of(Timestamp.valueOf("2023-08-15 13:45:30"), LocalDate.of(2023, 8, 15), "Pass a java.sql.Timestamp; the date component should be extracted."), // Instant
        Arguments.of(Instant.parse("2023-08-15T23:59:59Z"), LocalDateTime.ofInstant(Instant.parse("2023-08-15T23:59:59Z"), ZoneId.systemDefault()).toLocalDate(), "Pass an Instant; the UTC date of the instant should be returned."), // ISO‑8601 date string
        Arguments.of("2023-08-15", LocalDate.of(2023, 8, 15), "Pass an ISO‑8601 date string; the method should parse it to a LocalDate."), // ISO‑8601 date‑time string with zone
        Arguments.of("2023-08-15T13:45:30Z", LocalDate.of(2023, 8, 15), "Pass an ISO‑8601 date‑time string with zone; the date part in UTC should be extracted."), // Calendar in UTC
        Arguments.of(createUtcCalendar(2023, Calendar.AUGUST, 15, 0, 0, 0), LocalDate.of(2023, 8, 15), "Pass a Calendar set to a specific UTC date; the conversion should yield the same LocalDate."));
    }

    private static Stream<Arguments> additionalValidConversionsProvider() {
        return Stream.of(// ZonedDateTime with non‑UTC zone
        Arguments.of(ZonedDateTime.of(2023, 8, 15, 23, 0, 0, 0, ZoneId.of("America/New_York")), LocalDate.of(2023, 8, 15), "Pass a ZonedDateTime with a non‑UTC zone; the method should keep the original local date (2023‑08‑15)."), // OffsetDateTime
        Arguments.of(OffsetDateTime.of(2023, 8, 15, 22, 0, 0, 0, ZoneOffset.ofHours(-5)), LocalDate.of(2023, 8, 15), "Pass an OffsetDateTime; the local date part of the offset date‑time should be returned."), // YearMonth
        Arguments.of(YearMonth.of(2023, 8), LocalDate.of(2023, 8, 1), "Pass a YearMonth; conversion should yield the first day of that month."), // Year
        Arguments.of(Year.of(2023), LocalDate.of(2023, 1, 1), "Pass a Year; conversion should yield the first day of that year."), // Long epoch millis
        Arguments.of(1692057600000L, LocalDate.of(2023, 8, 15), "Pass a long representing epoch milliseconds for 2023‑08‑15T00:00:00Z; should be converted to the corresponding LocalDate."), // BigDecimal epoch millis
        Arguments.of(new BigDecimal("1692057600000"), LocalDate.of(2023, 8, 15), "Pass a BigDecimal containing epoch milliseconds; conversion should produce the correct LocalDate."), // BigInteger epoch millis
        Arguments.of(new BigInteger("1692057600000"), LocalDate.of(2023, 8, 15), "Pass a BigInteger with epoch milliseconds; conversion should yield the expected LocalDate."), // AtomicLong epoch millis
        Arguments.of(new AtomicLong(1692057600000L), LocalDate.of(2023, 8, 15), "Pass an AtomicLong holding epoch milliseconds; conversion should return the correct LocalDate."), // Calendar in America/New_York
        Arguments.of(createCalendarInZone(2023, Calendar.AUGUST, 15, 0, 0, 0, "America/New_York"), LocalDate.of(2023, 8, 15), "Pass a Calendar set to 2023‑08‑15 in a non‑UTC zone; the conversion should respect the calendar's zone and return the same local date."));
    }

//     private static Stream<Arguments> invalidConversionsProvider() {
//         return Stream.of(// null source
//         Arguments.of(null, new Converter(new ConverterOptions()), NullPointerException.class, "Passing a null source object should result in a NullPointerException."), // unparsable string
//         Arguments.of("not-a-date", new Converter(new ConverterOptions()), DateTimeParseException.class, "An unparsable string should cause a DateTimeParseException during conversion."), // LocalTime (no date)
//         Arguments.of(LocalTime.of(13, 45, 30), new Converter(new ConverterOptions()), IllegalArgumentException.class, "A LocalTime does not contain a date component; conversion should fail with IllegalArgumentException."), // Unsupported object type
//         Arguments.of(new Object(), new Converter(new ConverterOptions()), IllegalArgumentException.class, "An unsupported object type should trigger an IllegalArgumentException."), // MonthDay (no year)
//         Arguments.of(MonthDay.of(8, 15), new Converter(new ConverterOptions()), IllegalArgumentException.class, "MonthDay lacks a year; conversion to LocalDate is ambiguous and should throw IllegalArgumentException."));
//     }

//     private static Stream<Arguments> additionalInvalidConversionsProvider() {
//         return Stream.of(// null converter
//         Arguments.of("2023-08-15", null, NullPointerException.class, "The converter argument is null; the method should throw a NullPointerException before attempting conversion."), // empty string
//         Arguments.of("", new Converter(new ConverterOptions()), DateTimeParseException.class, "An empty string cannot be parsed as a date; conversion should fail with DateTimeParseException."), // whitespace‑only string
//         Arguments.of("   ", new Converter(new ConverterOptions()), DateTimeParseException.class, "A whitespace‑only string is not a valid ISO‑8601 date and should cause DateTimeParseException."), // non‑ISO format string
//         Arguments.of("15-08-2023", new Converter(new ConverterOptions()), DateTimeParseException.class, "String in a non‑ISO format (dd‑MM‑yyyy) cannot be parsed; the conversion should throw DateTimeParseException."), // UUID (unsupported)
//         Arguments.of(UUID.randomUUID(), new Converter(new ConverterOptions()), IllegalArgumentException.class, "An unsupported type (UUID) should trigger an IllegalArgumentException."), // fractional milliseconds (double)
//         Arguments.of(1692057600000.5D, new Converter(new ConverterOptions()), IllegalArgumentException.class, "A floating‑point number with fractional milliseconds cannot be cleanly converted to a LocalDate; the method should reject it with IllegalArgumentException."));
//     }

    /**
     * Creates a {@link Calendar} in UTC with the supplied date‑time fields.
     */
    private static Calendar createUtcCalendar(int year, int month, int day, int hour, int minute, int second) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.set(year, month, day, hour, minute, second);
        cal.set(Calendar.MILLISECOND, 0);
        return cal;
    }

    /**
     * Creates a {@link Calendar} in the supplied time‑zone with the given fields.
     *
     * @param year   the year
     * @param month  the {@link Calendar} month constant (e.g. {@link Calendar#AUGUST})
     * @param day    the day of month
     * @param hour   hour of day
     * @param minute minute
     * @param second second
     * @param zoneId the IANA zone id string
     */
    private static Calendar createCalendarInZone(int year, int month, int day, int hour, int minute, int second, String zoneId) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone(zoneId));
        cal.set(year, month, day, hour, minute, second);
        cal.set(Calendar.MILLISECOND, 0);
        return cal;
    }

    @Test
    void shouldReturnSameLocalDateWhenSourceIsLocalDate() {
        LocalDate source = LocalDate.of(2023, Month.MARCH, 15);
        LocalDate result = DateConversions.toLocalDate(source, converter);
        assertEquals(source, result);
    }

    @Test
    void shouldConvertLocalDateTimeToLocalDate() {
        LocalDateTime source = LocalDateTime.of(2023, Month.APRIL, 10, 14, 30, 45);
        LocalDate expected = source.toLocalDate();
        LocalDate result = DateConversions.toLocalDate(source, converter);
        assertEquals(expected, result);
    }

    @Test
    void shouldConvertZonedDateTimeToLocalDate() {
        ZonedDateTime source = ZonedDateTime.of(2022, 12, 5, 9, 0, 0, 0, ZoneId.of("UTC"));
        LocalDate expected = source.toLocalDate();
        LocalDate result = DateConversions.toLocalDate(source, converter);
        assertEquals(expected, result);
    }

    @Test
    void shouldConvertInstantToLocalDate() {
        // Instant at epoch + 10 days
        Instant source = Instant.ofEpochSecond(10L * 24 * 60 * 60);
        LocalDate expected = LocalDateTime.ofInstant(source, ZoneId.systemDefault()).toLocalDate();
        LocalDate result = DateConversions.toLocalDate(source, converter);
        assertEquals(expected, result);
    }

    @Test
    void shouldConvertUtilDateToLocalDate() {
        Date source = Date.from(Instant.parse("2021-07-20T12:34:56Z"));
        LocalDate expected = source.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate result = DateConversions.toLocalDate(source, converter);
        assertEquals(expected, result);
    }

    @Test
    void shouldConvertSqlTimestampToLocalDate() {
        Timestamp source = Timestamp.valueOf("2020-02-29 23:59:59");
        LocalDate expected = source.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate result = DateConversions.toLocalDate(source, converter);
        assertEquals(expected, result);
    }

    @Test
    void shouldConvertCalendarToLocalDate() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("America/New_York"));
        cal.set(2019, Calendar.NOVEMBER, 30, 8, 15, 0);
        cal.set(Calendar.MILLISECOND, 0);
        LocalDate expected = cal.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate result = DateConversions.toLocalDate(cal, converter);
        assertEquals(expected, result);
    }

    @Test
    void shouldConvertStringToLocalDate() {
        String source = "2024-01-02";
        LocalDate expected = LocalDate.parse(source);
        LocalDate result = DateConversions.toLocalDate(source, converter);
        assertEquals(expected, result);
    }

    @Test
    void shouldConvertMapWithTimeKeyToLocalDate() {
        // The Converter recognises a map with a "time" entry (epoch millis)
        // 2022-06-01T00:00:00Z
        long epochMillis = 1654041600000L;
        Map<String, Object> source = new LinkedHashMap<>();
        source.put("time", epochMillis);
        LocalDate expected = Instant.ofEpochMilli(epochMillis).atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate result = DateConversions.toLocalDate(source, converter);
        assertEquals(expected, result);
    }

    @Test
    void shouldReturnNullWhenSourceIsNull() {
        assertNull(DateConversions.toLocalDate(null, converter));
    }

    /**
     * Valid conversions – first group from the JSON matrix.
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("validConversionsProvider")
    void shouldConvertValidInputs(Object from, LocalDate expected, String description) {
        LocalDate result = DateConversions.toLocalDate(from, converter);
        assertEquals(expected, result, description);
    }

    /**
     * Additional valid conversions – second group from the JSON matrix.
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("additionalValidConversionsProvider")
    void shouldConvertAdditionalValidInputs(Object from, LocalDate expected, String description) {
        LocalDate result = DateConversions.toLocalDate(from, converter);
        assertEquals(expected, result, description);
    }

    /**
     * Invalid conversions – first group from the JSON matrix.
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("invalidConversionsProvider")
    void shouldThrowForInvalidInputs(Object from, Converter conv, Class<? extends Throwable> exception, String description) {
        assertThrows(exception, () -> DateConversions.toLocalDate(from, conv), description);
    }

    /**
     * Additional invalid conversions – second group from the JSON matrix.
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("additionalInvalidConversionsProvider")
    void shouldThrowForAdditionalInvalidInputs(Object from, Converter conv, Class<? extends Throwable> exception, String description) {
        assertThrows(exception, () -> DateConversions.toLocalDate(from, conv), description);
    }
}