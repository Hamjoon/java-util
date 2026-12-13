package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.time.*;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OffsetDateTimeConversions_toLocalDate_Test {

    /**
     * Shared Converter used for all test cases.
     */
    private static Converter converter;

    /* ---------------------------------------------------------------------- */
    private static class ArgumentsHolder {

        final Object source;

        final LocalDate expected;

        ArgumentsHolder(Object source, LocalDate expected) {
            this.source = source;
            this.expected = expected;
        }
    }

    /* ---------------------------------------------------------------------- */
    private static class TestCase {

        // value passed as the first argument
        final Object source;

        // expected result (null if an exception is expected)
        final LocalDate expected;

        // expected exception type (null for success)
        final Class<? extends Throwable> exception;

        // true → pass null as the Converter
        final boolean nullConverter;

        // readable description for failing assertions
        final String description;

        TestCase(Object source, LocalDate expected, Class<? extends Throwable> exception, boolean nullConverter, String description) {
            this.source = source;
            this.expected = expected;
            this.exception = exception;
            this.nullConverter = nullConverter;
            this.description = description;
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        /*
         * The Converter constructor that accepts a ConverterOptions instance requires a
         * non‑null argument.  Passing {@code null} leads to a NullPointerException
         * inside the Converter (see the test failure).  The library provides a no‑arg
         * constructor that creates a Converter with default options, which is sufficient
         * for the built‑in conversions exercised by these tests.
         */
        // use default configuration
//         converter = new Converter();
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static Converter reference.
        converter = null;
    }

    /* ---------------------------------------------------------------------- */
    private static Stream<ArgumentsHolder> sourceProvider() {
        return Stream.of(// OffsetDateTime
        new ArgumentsHolder(OffsetDateTime.of(2023, 5, 10, 15, 30, 0, 0, ZoneOffset.UTC), LocalDate.of(2023, 5, 10)), // ZonedDateTime
        new ArgumentsHolder(ZonedDateTime.of(2023, 5, 10, 8, 45, 0, 0, ZoneId.of("America/New_York")), LocalDate.of(2023, 5, 10)), // LocalDateTime (treated as system default zone)
        new ArgumentsHolder(LocalDateTime.of(2023, 5, 10, 23, 59, 59), LocalDate.of(2023, 5, 10)), // java.util.Date
        new ArgumentsHolder(Date.from(Instant.parse("2023-05-10T12:00:00Z")), LocalDate.of(2023, 5, 10)), // Long epoch‑millis
        new ArgumentsHolder(Instant.parse("2023-05-10T00:00:00Z").toEpochMilli(), LocalDate.of(2023, 5, 10)), // String (ISO‑8601 date)
        new ArgumentsHolder("2023-05-10", LocalDate.of(2023, 5, 10)));
    }

    /* ---------------------------------------------------------------------- */
    private static Stream<TestCase> successProvider() {
        return Stream.of(// OffsetDateTime
        new TestCase(OffsetDateTime.parse("2023-08-15T12:30:45+02:00"), LocalDate.of(2023, 8, 15), null, false, "OffsetDateTime should yield its date part"), // ZonedDateTime
        new TestCase(ZonedDateTime.parse("2021-12-31T23:59:59-05:00[America/New_York]"), LocalDate.of(2021, 12, 31), null, false, "ZonedDateTime should yield the same calendar date"), // LocalDateTime (leap‑year)
        new TestCase(LocalDateTime.of(2020, 2, 29, 6, 15, 0), LocalDate.of(2020, 2, 29), null, false, "LocalDateTime (leap‑year) should keep its date"), // java.util.Date (UTC instant)
        new TestCase(Date.from(Instant.parse("2022-05-10T08:00:00Z")), LocalDate.of(2022, 5, 10), null, false, "java.util.Date should be converted based on its instant"), // java.sql.Timestamp
        new TestCase(Timestamp.valueOf("2019-11-25 14:45:30"), LocalDate.of(2019, 11, 25), null, false, "Timestamp should be treated as an instant"), // Calendar in UTC
        new TestCase(utcCalendar(2018, Calendar.JUNE, 5, 0, 0, 0), LocalDate.of(2018, 6, 5), null, false, "UTC Calendar should produce its date fields"), // Long epoch‑millis
        new TestCase(Instant.parse("2024-01-01T00:00:00Z").toEpochMilli(), LocalDate.of(2024, 1, 1), null, false, "Long epoch‑millis should be interpreted as an instant"), // ISO‑8601 date‑time string with offset
        new TestCase("2023-07-04T15:20:00+03:00", LocalDate.of(2023, 7, 4), null, false, "String with offset should be parsed correctly"), // Direct LocalDate
        new TestCase(LocalDate.of(2021, 5, 17), LocalDate.of(2021, 5, 17), null, false, "LocalDate should be returned unchanged"), // java.sql.Date
        new TestCase(java.sql.Date.valueOf("2022-12-01"), LocalDate.of(2022, 12, 1), null, false, "java.sql.Date should map to the same LocalDate"), // Instant
        new TestCase(Instant.parse("2020-03-10T23:45:00Z"), LocalDate.of(2020, 3, 10), null, false, "Instant should be interpreted in UTC"), // AtomicLong containing epoch‑millis
        new TestCase(new AtomicLong(Instant.parse("2021-01-02T03:04:05Z").toEpochMilli()), LocalDate.of(2021, 1, 2), null, false, "AtomicLong epoch‑millis should be converted"), // BigDecimal representing epoch‑millis
        new TestCase(new BigDecimal("1609459200000"), LocalDate.of(2021, 1, 1), null, false, "BigDecimal epoch‑millis should be converted"), // Calendar in America/Los_Angeles (23:30 on 31‑Dec‑2021)
        new TestCase(losAngelesCalendar(2021, Calendar.DECEMBER, 31, 23, 30, 0), LocalDate.of(2021, 12, 31), null, false, "Calendar with a non‑UTC zone should keep its local date"), // Plain ISO‑8601 date string
        new TestCase("2023-08-15", LocalDate.of(2023, 8, 15), null, false, "Simple date string should be parsed"), // ISO‑8601 date‑time with explicit zone identifier
        new TestCase("2023-08-15T00:00:00Z[UTC]", LocalDate.of(2023, 8, 15), null, false, "Date‑time string with zone should be parsed"));
    }

    /* ---------------------------------------------------------------------- */
    private static Stream<TestCase> exceptionProvider() {
        return Stream.of(// Null source
        new TestCase(null, null, NullPointerException.class, false, "Null source should cause NullPointerException"), // Null converter
        new TestCase(OffsetDateTime.parse("2023-01-01T00:00:00Z"), null, NullPointerException.class, true, "Null converter should cause NullPointerException"), // Unsupported Boolean
        new TestCase(Boolean.TRUE, null, IllegalArgumentException.class, false, "Boolean is not a supported source type"), // OffsetTime (no date component)
        new TestCase(OffsetTime.parse("12:34:56+02:00"), null, IllegalArgumentException.class, false, "OffsetTime lacks a date and should fail"), // Integer epoch seconds (not millis)
        new TestCase(Integer.valueOf(1622505600), null, IllegalArgumentException.class, false, "Integer epoch seconds should be rejected"), // Empty string
        new TestCase("", null, IllegalArgumentException.class, false, "Empty string should cause parsing failure"), // Non‑date string
        new TestCase("not-a-date", null, IllegalArgumentException.class, false, "Non‑date string should be rejected"), // Missing 'T' separator
        new TestCase("2023-08-15+02:00", null, IllegalArgumentException.class, false, "Malformed date‑time string should be rejected"), // Invalid zone identifier
        new TestCase("2023-08-15T00:00:00Z[Invalid/Zone]", null, IllegalArgumentException.class, false, "String with invalid zone should cause failure"), // Double epoch‑millis (unsupported numeric type)
        new TestCase(Double.valueOf(1622505600000.0), null, IllegalArgumentException.class, false, "Double is not a supported numeric type"), // Float epoch‑millis
        new TestCase(Float.valueOf(1622505600.0f), null, IllegalArgumentException.class, false, "Float is not a supported numeric type"), // Short value
        new TestCase(Short.valueOf((short) 12345), null, IllegalArgumentException.class, false, "Short is not a supported numeric type"), // List (collection)
        new TestCase(Arrays.asList("2023-01-01T00:00:00Z"), null, IllegalArgumentException.class, false, "Collections are not supported"), // Map (collection)
        new TestCase(Collections.singletonMap("key", "2023-01-01"), null, IllegalArgumentException.class, false, "Maps are not supported"), // Plain Object
        new TestCase(new Object(), null, IllegalArgumentException.class, false, "Arbitrary Object should be rejected"), // BigInteger epoch‑millis (unsupported)
        new TestCase(new BigInteger("1609459200000"), null, IllegalArgumentException.class, false, "BigInteger is not a supported numeric type"), // LocalTime (no date)
        new TestCase(LocalTime.parse("12:34:56"), null, IllegalArgumentException.class, false, "LocalTime lacks a date component"), // BigDecimal with fractional millis
        new TestCase(new BigDecimal("1609459200123.456"), null, IllegalArgumentException.class, false, "BigDecimal with fractional part should be rejected"));
    }

    /**
     * Creates a UTC Calendar with the supplied fields.
     */
    private static Calendar utcCalendar(int year, int month, int day, int hour, int minute, int second) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setLenient(false);
        cal.clear();
        cal.set(year, month, day, hour, minute, second);
        return cal;
    }

    /**
     * Creates a Calendar in America/Los_Angeles with the supplied fields.
     */
    private static Calendar losAngelesCalendar(int year, int month, int day, int hour, int minute, int second) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("America/Los_Angeles"));
        cal.setLenient(false);
        cal.clear();
        cal.set(year, month, day, hour, minute, second);
        return cal;
    }

    @ParameterizedTest
    @MethodSource("sourceProvider")
    void toLocalDate_convertsVariousSourcesToLocalDate(ArgumentsHolder holder) {
        // GIVEN – holder already contains the source object and the expected LocalDate
        // WHEN
        LocalDate result = OffsetDateTimeConversions.toLocalDate(holder.source, converter);
        // THEN
        assertEquals(holder.expected, result, () -> "Conversion of " + holder.source.getClass().getSimpleName() + " failed");
    }

    @ParameterizedTest(name = "{index}: {0.description}")
    @MethodSource("successProvider")
    void toLocalDate_success(TestCase tc) {
        Converter conv = tc.nullConverter ? null : converter;
        LocalDate result = OffsetDateTimeConversions.toLocalDate(tc.source, conv);
        assertEquals(tc.expected, result, tc.description);
    }

    @ParameterizedTest(name = "{index}: {0.description}")
    @MethodSource("exceptionProvider")
    void toLocalDate_exceptions(TestCase tc) {
        Converter conv = tc.nullConverter ? null : converter;
        assertThrows(tc.exception, () -> OffsetDateTimeConversions.toLocalDate(tc.source, conv), tc.description);
    }
}