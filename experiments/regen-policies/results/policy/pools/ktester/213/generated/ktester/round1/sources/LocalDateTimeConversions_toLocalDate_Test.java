package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.*;
import java.util.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigInteger;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import java.sql.Timestamp;
import java.time.format.DateTimeParseException;

@ExtendWith(MockitoExtension.class)
class LocalDateTimeConversions_toLocalDate_Test {

    /**
     * Shared Converter instance used by all tests
     */
    private static Converter converter;

    /**
     * Set up a Converter once for the whole test suite.
     */
    @BeforeAll
    static void setupBeforeAll() {
        // The Converter class requires a ConverterOptions instance.
        // Using the default options provides the same behaviour as the no‑arg constructor used in older versions.
//         converter = new Converter(new ConverterOptions());
    }

    /**
     * Dispose of the shared Converter after all tests have run.
     */
    @AfterAll
    static void teardownAfterAll() {
        converter = null;
    }

    private static Stream<Arguments> directDateTypeProvider() {
        return Stream.of(// LocalDate – should be returned unchanged
        Arguments.of(LocalDate.of(2023, 5, 1), LocalDate.of(2023, 5, 1)), // LocalDateTime – only the date part is kept
        Arguments.of(LocalDateTime.of(2022, 12, 31, 23, 59, 59), LocalDate.of(2022, 12, 31)), // java.util.Date – interpreted in the system default zone (make test deterministic by forcing UTC)
        Arguments.of(createDateUtc(2021, Calendar.JULY, 15, 10, 20, 30), LocalDate.of(2021, 7, 15)), // java.sql.Timestamp – same handling as Date, UTC is used by the implementation
        Arguments.of(Timestamp.valueOf("2020-02-29 00:00:00.000"), LocalDate.of(2020, 2, 29)), // Calendar set to UTC
        Arguments.of(createUtcCalendar(2019, Calendar.MARCH, 10, 5, 30, 0), LocalDate.of(2019, 3, 10)));
    }

    /**
     * Helper that creates a java.util.Date in UTC for deterministic tests.
     */
    private static Date createDateUtc(int year, int monthZeroBased, int day, int hour, int minute, int second) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.set(year, monthZeroBased, day, hour, minute, second);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTime();
    }

    /**
     * Helper that creates a Calendar instance fixed to UTC.
     */
    private static Calendar createUtcCalendar(int year, int monthZeroBased, int day, int hour, int minute, int second) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.set(year, monthZeroBased, day, hour, minute, second);
        cal.set(Calendar.MILLISECOND, 0);
        return cal;
    }

    private static Stream<Arguments> textualNumericProvider() {
        return Stream.of(// ISO‑8601 date string
        Arguments.of("2024-01-25", LocalDate.of(2024, 1, 25)), // ISO‑8601 instant string – date part is extracted
        Arguments.of("2023-11-05T14:30:00Z", LocalDate.of(2023, 11, 5)), // Epoch‑millisecond Long
        Arguments.of(Long.valueOf(1672531200000L), LocalDate.of(2023, 1, 1)), // BigInteger holding epoch milliseconds
        Arguments.of(new BigInteger("1609459200000"), LocalDate.of(2021, 1, 1)));
    }

    @Test
    void toLocalDate_givenLocalDate_returnsSameDate() {
        LocalDate expected = LocalDate.of(2023, Month.MARCH, 15);
        LocalDate actual = LocalDateTimeConversions.toLocalDate(expected, converter);
        assertEquals(expected, actual, "Conversion of a LocalDate should return the same instance/value");
    }

    @Test
    void toLocalDate_givenLocalDateTime_returnsDatePart() {
        LocalDateTime ldt = LocalDateTime.of(2022, 12, 5, 14, 30, 45);
        LocalDate expected = ldt.toLocalDate();
        LocalDate actual = LocalDateTimeConversions.toLocalDate(ldt, converter);
        assertEquals(expected, actual, "Conversion of a LocalDateTime should yield its date component");
    }

    @Test
    void toLocalDate_givenZonedDateTime_returnsDatePart() {
        ZonedDateTime zdt = ZonedDateTime.of(2021, 7, 20, 8, 15, 0, 0, ZoneId.of("America/New_York"));
        LocalDate expected = zdt.toLocalDate();
        LocalDate actual = LocalDateTimeConversions.toLocalDate(zdt, converter);
        assertEquals(expected, actual, "Conversion of a ZonedDateTime should yield its date component");
    }

    @Test
    void toLocalDate_givenInstant_returnsDateInUTC() {
        // Instant represents an absolute point in time; we expect the conversion to use UTC.
        Instant instant = Instant.parse("2020-01-31T23:59:59Z");
        LocalDate expected = instant.atZone(ZoneOffset.UTC).toLocalDate();
        LocalDate actual = LocalDateTimeConversions.toLocalDate(instant, converter);
        assertEquals(expected, actual, "Conversion of an Instant should be interpreted in UTC");
    }

    @Test
    void toLocalDate_givenDate_returnsDateInSystemDefaultZone() {
        // java.util.Date is a wrapper around an instant; conversion uses the system default zone.
        // To make the test deterministic, we set the default zone to UTC for the duration of the test.
        ZoneId originalZone = ZoneId.systemDefault();
        try {
            // Force UTC so the result is predictable
            System.setProperty("user.timezone", "UTC");
            TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
            Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
            cal.set(2019, Calendar.AUGUST, 10, 0, 0, 0);
            cal.set(Calendar.MILLISECOND, 0);
            Date date = cal.getTime();
            LocalDate expected = date.toInstant().atZone(ZoneOffset.UTC).toLocalDate();
            LocalDate actual = LocalDateTimeConversions.toLocalDate(date, converter);
            assertEquals(expected, actual, "Conversion of java.util.Date should respect the system default zone");
        } finally {
            // Restore original timezone
            System.setProperty("user.timezone", originalZone.getId());
            TimeZone.setDefault(TimeZone.getTimeZone(originalZone));
        }
    }

    @Test
    void toLocalDate_givenTimestamp_returnsDatePart() {
        Timestamp ts = Timestamp.valueOf("2018-05-04 12:34:56.789");
        LocalDate expected = ts.toInstant().atZone(ZoneOffset.UTC).toLocalDate();
        LocalDate actual = LocalDateTimeConversions.toLocalDate(ts, converter);
        assertEquals(expected, actual, "Conversion of java.sql.Timestamp should yield its date component in UTC");
    }

    @Test
    void toLocalDate_givenNull_returnsNull() {
        assertNull(LocalDateTimeConversions.toLocalDate(null, converter), "Conversion of null should return null");
    }

    @Test
    void toLocalDate_givenMapWithTimeKey_returnsCorrespondingDate() {
        // The Converter can interpret a map with a "time" key (epoch milliseconds) as a date/time.
        // 2020-09-13T12:26:40Z
        long epochMilli = 1_600_000_000_000L;
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("time", epochMilli);
        LocalDate expected = Instant.ofEpochMilli(epochMilli).atZone(ZoneOffset.UTC).toLocalDate();
        LocalDate actual = LocalDateTimeConversions.toLocalDate(map, converter);
        assertEquals(expected, actual, "Conversion of a map with a 'time' key should produce the correct LocalDate");
    }

    @ParameterizedTest(name = "[{index}] from={0} → expected={1}")
    @MethodSource("directDateTypeProvider")
    void toLocalDate_directDateTypes(Object from, LocalDate expected) {
        LocalDate actual = LocalDateTimeConversions.toLocalDate(from, converter);
        assertEquals(expected, actual, () -> "Conversion of " + from.getClass().getSimpleName() + " should yield the expected LocalDate");
    }

    @ParameterizedTest(name = "[{index}] from=\"{0}\" → expected={1}")
    @MethodSource("textualNumericProvider")
    void toLocalDate_textualAndNumeric(Object from, LocalDate expected) {
        LocalDate actual = LocalDateTimeConversions.toLocalDate(from, converter);
        assertEquals(expected, actual, () -> "Conversion of " + from.getClass().getSimpleName() + " should produce the expected LocalDate");
    }

    @Test
    void toLocalDate_nullInput_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toLocalDate(null, converter), "Passing a null source object should result in NullPointerException");
    }

    @Test
    void toLocalDate_unsupportedType_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> LocalDateTimeConversions.toLocalDate(Boolean.TRUE, converter), "Unsupported source type (Boolean) should cause IllegalArgumentException");
    }

    @Test
    void toLocalDate_malformedString_throwsDateTimeParseException() {
        assertThrows(DateTimeParseException.class, () -> LocalDateTimeConversions.toLocalDate("not-a-date", converter), "A malformed date string should trigger DateTimeParseException");
    }

    @Test
    void toLocalDate_withNullConverter_stillWorksForDirectTypes() {
        // The method should not require a non‑null Converter for types it can handle directly.
        LocalDate source = LocalDate.of(2022, 2, 28);
        LocalDate result = LocalDateTimeConversions.toLocalDate(source, null);
        assertEquals(source, result, "Conversion of a LocalDate should succeed even when the Converter argument is null");
    }

    @Test
    void toLocalDate_converterNotInvokedWhenSourceIsLocalDate() {
        // Create a mock Converter that throws on any interaction.
        Converter explodingConverter = Mockito.mock(Converter.class, invocation -> {
            throw new RuntimeException("Converter should not be called");
        });
        LocalDate source = LocalDate.of(2022, 2, 28);
        // No exception should be thrown because the implementation returns early for LocalDate.
        LocalDate result = LocalDateTimeConversions.toLocalDate(source, explodingConverter);
        assertEquals(source, result, "Method should return the source LocalDate without invoking the Converter");
        // Verify that no method on the mock was called.
        Mockito.verifyNoInteractions(explodingConverter);
    }

    @Test
    void toLocalDate_mapWithTimeKey_isConvertedCorrectly() {
        // The Converter can interpret a map with a "time" key (epoch milliseconds) as a date/time.
        // 2020-09-13T12:26:40Z
        long epochMilli = 1_600_000_000_000L;
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("time", epochMilli);
        LocalDate expected = Instant.ofEpochMilli(epochMilli).atZone(ZoneOffset.UTC).toLocalDate();
        LocalDate actual = LocalDateTimeConversions.toLocalDate(map, converter);
        assertEquals(expected, actual, "Conversion of a map with a 'time' key should produce the correct LocalDate");
    }
}