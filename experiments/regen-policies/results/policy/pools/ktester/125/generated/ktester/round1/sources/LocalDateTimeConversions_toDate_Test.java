package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.*;
import java.util.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class LocalDateTimeConversions_toDate_Test {

    /**
     * Shared Converter used for all tests
     */
    private static Converter converter;

    // Simple holder used only for the custom‑converter tests
    static class CustomDateHolder {

        final int year, month, day;

        CustomDateHolder(int year, int month, int day) {
            this.year = year;
            this.month = month;
            this.day = day;
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // ConverterOptions is abstract; we instantiate it via an anonymous subclass.
        converter = new Converter(new ConverterOptions() {
        });
    }

    @AfterAll
    static void teardownAfterAll() {
        // Nothing to clean up for the static Converter
        converter = null;
    }

    private static Stream<Arguments> happyPathProvider() {
        // Helper values
        long epoch2021_06_01_00_00_00Z = Instant.parse("2021-06-01T00:00:00Z").toEpochMilli();
        long epoch2021_06_01_12_34_56Z = Instant.parse("2021-06-01T12:34:56Z").toEpochMilli();
        long epoch2020_02_29_00_00_00Z = LocalDate.of(2020, 2, 29).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli();
        long epoch2021_02_28_00_00_00Z = LocalDate.of(2021, 2, 28).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli();
        // Current date (system default zone) – used for LocalTime cases
        LocalDate today = LocalDate.now();
        ZoneId systemZone = ZoneId.systemDefault();
        return Stream.of(// null → IllegalArgumentException (handled in a separate test)
        // java.util.Date (new instance)
        Arguments.of("java.util.Date instance", new Date(1622548800000L), 1622548800000L), // Calendar instance set to 2021‑06‑01T00:00:00Z (UTC)
        Arguments.of("java.util.Calendar (UTC) instance", utcCalendar(epoch2021_06_01_00_00_00Z), epoch2021_06_01_00_00_00Z), // java.sql.Timestamp with nanoseconds
        Arguments.of("java.sql.Timestamp with nanoseconds", Timestamp.valueOf("2021-06-01 12:34:56.789123456"), epoch2021_06_01_12_34_56Z + 789L), // Long epoch millis
        Arguments.of("Long epoch millis", Long.valueOf(1622548800000L), 1622548800000L), // Integer interpreted as milliseconds
        Arguments.of("Integer epoch seconds (treated as millis)", Integer.valueOf(1622548800), 1622548800L), // Numeric String
        Arguments.of("Numeric String", "1622548800000", 1622548800000L), // ISO‑8601 instant string
        Arguments.of("ISO‑8601 instant string", "2021-06-01T12:34:56Z", epoch2021_06_01_12_34_56Z), // LocalDateTime (interpreted as UTC)
        Arguments.of("LocalDateTime (UTC)", LocalDateTime.of(2021, 6, 1, 12, 34, 56), epoch2021_06_01_12_34_56Z), // LocalDate (start of day UTC)
        Arguments.of("LocalDate (UTC start of day)", LocalDate.of(2021, 6, 1), epoch2021_06_01_00_00_00Z), // LocalTime (combined with today’s date, system zone)
        Arguments.of("LocalTime (midday today)", LocalTime.of(12, 34, 56), today.atTime(12, 34, 56).atZone(systemZone).toInstant().toEpochMilli()), // Instant
        Arguments.of("Instant", Instant.ofEpochMilli(1622548800000L), 1622548800000L), // ZonedDateTime (UTC)
        Arguments.of("ZonedDateTime (UTC)", ZonedDateTime.of(2021, 6, 1, 12, 34, 56, 0, ZoneId.of("UTC")), epoch2021_06_01_12_34_56Z), // OffsetDateTime (+02:00)
        Arguments.of("OffsetDateTime (+02:00)", OffsetDateTime.of(2021, 6, 1, 12, 34, 56, 0, ZoneOffset.ofHours(2)), Instant.parse("2021-06-01T10:34:56Z").toEpochMilli()), // java.sql.Date (treated like java.util.Date)
        Arguments.of("java.sql.Date", new java.sql.Date(1622548800000L), 1622548800000L), // BigDecimal
        Arguments.of("BigDecimal", new BigDecimal("1622548800000"), 1622548800000L), // BigInteger
        Arguments.of("BigInteger", new BigInteger("1622548800000"), 1622548800000L), // AtomicLong
        Arguments.of("AtomicLong", new AtomicLong(1622548800000L), 1622548800000L), // Negative Instant (before epoch)
        Arguments.of("Negative Instant", Instant.ofEpochMilli(-86_400_000L), -86_400_000L), // ZonedDateTime (America/New_York, UTC‑4)
        Arguments.of("ZonedDateTime (America/New_York)", ZonedDateTime.of(2021, 6, 1, 12, 34, 56, 0, ZoneId.of("America/New_York")), Instant.parse("2021-06-01T16:34:56Z").toEpochMilli()), // OffsetDateTime (-05:00)
        Arguments.of("OffsetDateTime (-05:00)", OffsetDateTime.of(2021, 6, 1, 12, 34, 56, 0, ZoneOffset.ofHours(-5)), Instant.parse("2021-06-01T17:34:56Z").toEpochMilli()), // LocalDateTime with nanoseconds (truncated to millis)
        Arguments.of("LocalDateTime with nanoseconds", LocalDateTime.of(2021, 6, 1, 12, 34, 56, 123_456_789), epoch2021_06_01_12_34_56Z + 123L), // Timestamp with nanoseconds (truncated to millis)
        Arguments.of("Timestamp with nanoseconds", Timestamp.valueOf("2021-06-01 12:34:56.789123456"), epoch2021_06_01_12_34_56Z + 789L), // Leap‑day ISO‑8601 date string
        Arguments.of("ISO‑8601 date string (leap day)", "2020-02-29", epoch2020_02_29_00_00_00Z), // Non‑leap‑year February 28
        Arguments.of("ISO‑8601 date string (Feb 28)", "2021-02-28", epoch2021_02_28_00_00_00Z), // Numeric string with surrounding whitespace
        Arguments.of("Whitespace‑padded numeric string", "   1622548800000   ", 1622548800000L), // LocalTime midnight (today)
        Arguments.of("LocalTime midnight today", LocalTime.of(0, 0, 0), today.atStartOfDay(systemZone).toInstant().toEpochMilli()), // LocalTime just before midnight with milliseconds
        Arguments.of("LocalTime 23:59:59.999 today", LocalTime.of(23, 59, 59, 999_000_000), today.atTime(23, 59, 59, 999_000_000).atZone(systemZone).toInstant().toEpochMilli()));
    }

//     private static Stream<Arguments> exceptionProvider() {
//         return Stream.of(Arguments.of("Unsupported Boolean", Boolean.TRUE, ConversionException.class), Arguments.of("Unsupported collection (ArrayList)", List.of(1, 2, 3), ConversionException.class), Arguments.of("Malformed ISO‑8601 date‑time", "2021-02-30T25:61:61Z", ConversionException.class), Arguments.of("Numeric string overflow", "9223372036854775808", ConversionException.class), Arguments.of("Non‑numeric string", "notANumber", ConversionException.class), Arguments.of("Empty string", "", ConversionException.class), Arguments.of("LocalDateTime out of range", LocalDateTime.of(10_000, 1, 1, 0, 0), ConversionException.class));
//     }

    /**
     * Helper to create a UTC Calendar set to the supplied epoch millis
     */
    private static Calendar utcCalendar(long epochMillis) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(epochMillis);
        return cal;
    }

    @Test
    void toDate_fromDate_returnsSameInstant() {
        // 2021‑05‑01T00:00:00Z
        Date source = new Date(1_620_548_800_000L);
        Date result = LocalDateTimeConversions.toDate(source, converter);
        assertNotNull(result);
        assertEquals(source.getTime(), result.getTime(), "Date source should be converted to an equal Date");
    }

    @Test
    void toDate_fromLong_returnsCorrespondingDate() {
        // 2020‑10‑31T00:00:00Z
        Long epochMillis = 1_603_459_200_000L;
        Date result = LocalDateTimeConversions.toDate(epochMillis, converter);
        assertNotNull(result);
        assertEquals(epochMillis.longValue(), result.getTime(), "Long epoch milliseconds should be converted to a Date with the same instant");
    }

    @Test
    void toDate_fromStringNumber_returnsCorrespondingDate() {
        // 2021‑01‑01T00:00:00Z
        String epochString = "1609459200000";
        Date result = LocalDateTimeConversions.toDate(epochString, converter);
        assertNotNull(result);
        assertEquals(1_609_459_200_000L, result.getTime(), "String containing a numeric epoch should be parsed to the correct Date");
    }

    @Test
    void toDate_fromLocalDateTime_usesUTCZone() {
        // LocalDateTime interpreted as UTC (the Converter follows the same rule)
        LocalDateTime ldt = LocalDateTime.of(2021, Month.JANUARY, 1, 0, 0, 0);
        long expectedMillis = ldt.toInstant(ZoneOffset.UTC).toEpochMilli();
        Date result = LocalDateTimeConversions.toDate(ldt, converter);
        assertNotNull(result);
        assertEquals(expectedMillis, result.getTime(), "LocalDateTime should be converted to Date assuming UTC zone");
    }

    @Test
    void toDate_fromInstant_returnsCorrespondingDate() {
        Instant instant = Instant.parse("2022-03-15T12:34:56.789Z");
        Date result = LocalDateTimeConversions.toDate(instant, converter);
        assertNotNull(result);
        assertEquals(instant.toEpochMilli(), result.getTime(), "Instant should be converted to a Date with the same epoch milliseconds");
    }

    @Test
    void toDate_fromCalendar_returnsCorrespondingDate() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        // 2022‑01‑01T00:00:00Z
        cal.setTimeInMillis(1_640_995_200_000L);
        Date result = LocalDateTimeConversions.toDate(cal, converter);
        assertNotNull(result);
        assertEquals(cal.getTimeInMillis(), result.getTime(), "Calendar should be converted to a Date with the same epoch milliseconds");
    }

    @Test
    void toDate_fromTimestamp_returnsCorrespondingDate() {
        // 2022‑03‑08T01:20:00Z
        Timestamp ts = new Timestamp(1_647_000_000_000L);
        Date result = LocalDateTimeConversions.toDate(ts, converter);
        assertNotNull(result);
        assertEquals(ts.getTime(), result.getTime(), "Timestamp should be converted to a Date with the same epoch milliseconds");
    }

    @Test
    void toDate_fromNull_returnsEpochZeroDate() {
        Date result = LocalDateTimeConversions.toDate(null, converter);
        assertNotNull(result);
        assertEquals(0L, result.getTime(), "Null source should be converted to Date representing epoch start (0 ms)");
    }

//     @Test
//     void toDate_fromUnsupportedObject_throwsConversionException() {
//         // The built‑in Converter throws a ConversionException for unsupported types.
//         // We verify that the exception propagates (the test expects it).
//         Object unsupported = new Object();
//         assertThrows(ConversionException.class, () -> LocalDateTimeConversions.toDate(unsupported, converter), "Unsupported source type should cause a ConversionException");
//     }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("happyPathProvider")
    void toDate_happyPath(String description, Object source, long expectedEpochMilli) {
        Date result = LocalDateTimeConversions.toDate(source, converter);
        assertNotNull(result, "Resulting Date must not be null");
        assertEquals(expectedEpochMilli, result.getTime(), () -> "Unexpected epoch millis for source: " + description);
    }

    @Test
    void toDate_nullInput_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> LocalDateTimeConversions.toDate(null, converter), "Null source should cause IllegalArgumentException");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("exceptionProvider")
    void toDate_unsupportedOrMalformed(String description, Object source, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> LocalDateTimeConversions.toDate(source, converter), () -> "Expected " + expectedException.getSimpleName() + " for: " + description);
    }

    @Test
    void toDate_customConverter_successfulConversion() {
        // Arrange – a holder representing 2021‑06‑01
        CustomDateHolder holder = new CustomDateHolder(2021, 6, 1);
        long expected = LocalDate.of(2021, 6, 1).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli();
        // Mock a Converter that knows how to turn CustomDateHolder into a Long epoch
        Converter customConverter = Mockito.mock(Converter.class);
        Mockito.when(customConverter.convert(eq(holder), eq(Long.class))).thenReturn(expected);
        Date result = LocalDateTimeConversions.toDate(holder, customConverter);
        assertNotNull(result);
        assertEquals(expected, result.getTime(), "Custom converter should produce the expected epoch millis");
    }

//     @Test
//     void toDate_customConverter_throwsConversionException() {
//         CustomDateHolder holder = new CustomDateHolder(2021, 6, 1);
//         Converter throwingConverter = Mockito.mock(Converter.class);
//         Mockito.when(throwingConverter.convert(eq(holder), eq(Long.class))).thenThrow(new ConversionException("forced failure"));
//         assertThrows(ConversionException.class, () -> LocalDateTimeConversions.toDate(holder, throwingConverter), "A Converter that throws should cause ConversionException to propagate");
//     }

//     @Test
//     void toDate_customConverter_returnsNull() {
//         CustomDateHolder holder = new CustomDateHolder(2021, 6, 1);
//         Converter nullReturningConverter = Mockito.mock(Converter.class);
//         Mockito.when(nullReturningConverter.convert(eq(holder), eq(Long.class))).thenReturn(null);
//         assertThrows(ConversionException.class, () -> LocalDateTimeConversions.toDate(holder, nullReturningConverter), "A Converter returning null should result in ConversionException");
//     }
}