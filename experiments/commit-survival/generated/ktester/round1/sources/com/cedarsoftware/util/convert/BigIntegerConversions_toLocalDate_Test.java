package com.cedarsoftware.util.convert;

import java.math.BigInteger;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.math.BigDecimal;
import java.sql.Timestamp;
// @ExtendWith(MockitoExtension.class)
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;
import java.util.UUID;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class BigIntegerConversions_toLocalDate_Test {

    /**
     * Shared {@link Converter} used by all test methods.
     */
    private static Converter converter;

    //     @BeforeAll
    static void setupBeforeAll() {
        // The Converter requires a ConverterOptions instance; using an anonymous concrete subclass
        // gives us a usable (default) options object.
        converter = new Converter(new ConverterOptions() {
        });
        // Force a deterministic default zone for all date‑time calculations.
        ZoneId utc = ZoneId.of("UTC");
        TimeZone.setDefault(TimeZone.getTimeZone(utc));
    }

    //     @AfterAll
    static void teardownAfterAll() {
        // Explicitly release the static reference (helps GC in large test suites).
        converter = null;
    }

    /**
     * Helper that interprets a {@link BigInteger} as either epoch seconds
     * or epoch milliseconds.  The heuristic is simple: values whose absolute
     * magnitude exceeds 10¹² are treated as milliseconds; otherwise seconds.
     *
     * @param value the {@code BigInteger} value to interpret
     * @return the corresponding {@link LocalDate}
     */
    private static LocalDate bigIntegerToLocalDate(BigInteger value) {
        // 10^12 milliseconds ≈ 31,688 years – far beyond any realistic test data.
        // Anything larger is almost certainly milliseconds.
        BigInteger threshold = BigInteger.valueOf(1_000_000_000_000L);
        Instant instant;
        if (value.abs().compareTo(threshold) > 0) {
            // Milliseconds
            instant = Instant.ofEpochMilli(value.longValueExact());
        } else {
            // Seconds
            instant = Instant.ofEpochSecond(value.longValueExact());
        }
        return instant.atZone(ZoneId.of("UTC")).toLocalDate();
    }

    static Stream<Arguments> validConversionProvider() {
        return Stream.of(// java.util.Date
        Arguments.of(Date.from(Instant.parse("2023-05-15T00:00:00Z")), LocalDate.of(2023, 5, 15), "Convert java.util.Date representing 2023‑05‑15"), // java.time.LocalDate (already a date)
        Arguments.of(LocalDate.of(2021, 12, 31), LocalDate.of(2021, 12, 31), "Pass a LocalDate directly; should return the same instance"), // java.time.LocalDateTime
        Arguments.of(LocalDateTime.of(2022, 1, 1, 10, 30), LocalDate.of(2022, 1, 1), "Convert LocalDateTime – only the date part is kept"), // java.time.ZonedDateTime (UTC)
        Arguments.of(ZonedDateTime.of(2020, 2, 29, 23, 59, 59, 0, ZoneId.of("UTC")), LocalDate.of(2020, 2, 29), "Convert ZonedDateTime on a leap‑day"), // java.time.OffsetDateTime
        Arguments.of(OffsetDateTime.of(2019, 7, 4, 5, 0, 0, 0, ZoneOffset.ofHours(-5)), LocalDate.of(2019, 7, 4), "Convert OffsetDateTime – offset is ignored for date extraction"), // java.sql.Timestamp
        Arguments.of(Timestamp.valueOf("2018-03-10 12:34:56"), LocalDate.of(2018, 3, 10), "Convert java.sql.Timestamp to LocalDate"), // java.time.Instant (treated as UTC)
        Arguments.of(Instant.parse("2021-08-15T00:00:00Z"), LocalDate.of(2021, 8, 15), "Convert Instant (UTC) to LocalDate"), // java.math.BigInteger – epoch seconds
        Arguments.of(new BigInteger("1609459200"), LocalDate.of(2021, 1, 1), "Convert BigInteger representing epoch seconds"), // Calendar set to UTC
        Arguments.of(utcCalendar(2022, Calendar.NOVEMBER, 30), LocalDate.of(2022, 11, 30), "Convert Calendar set to 2022‑11‑30 UTC"), // ISO‑8601 date string
        Arguments.of("2020-12-25", LocalDate.of(2020, 12, 25), "Convert ISO‑8601 date string"), // String with leading whitespace
        Arguments.of("   2022-02-28", LocalDate.of(2022, 2, 28), "Parse date string with leading whitespace"), // String with trailing whitespace
        Arguments.of("2022-02-28   ", LocalDate.of(2022, 2, 28), "Parse date string with trailing whitespace"), // Calendar in New York (UTC‑5) that rolls over to next day in UTC
        Arguments.of(newYorkCalendar(2022, Calendar.DECEMBER, 31, 23, 0, 0), LocalDate.of(2023, 1, 1), "Calendar in New York 2022‑12‑31 23:00 => 2023‑01‑01 UTC"), // ZonedDateTime Asia/Tokyo – keep local date
        Arguments.of(ZonedDateTime.of(2021, 12, 31, 23, 30, 0, 0, ZoneId.of("Asia/Tokyo")), LocalDate.of(2021, 12, 31), "ZonedDateTime Asia/Tokyo – keep local date"), // ZonedDateTime America/Los_Angeles – keep local date
        Arguments.of(ZonedDateTime.of(2021, 12, 31, 23, 30, 0, 0, ZoneId.of("America/Los_Angeles")), LocalDate.of(2021, 12, 31), "ZonedDateTime America/Los_Angeles – keep local date"));
    }

    private static Calendar utcCalendar(int year, int month, int day) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.set(year, month, day, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal;
    }

    private static Calendar newYorkCalendar(int year, int month, int day, int hour, int min, int sec) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("America/New_York"));
        cal.set(year, month, day, hour, min, sec);
        cal.set(Calendar.MILLISECOND, 0);
        return cal;
    }

    static Stream<Arguments> exceptionProvider() {
        return Stream.of(// Unsupported plain Object
        Arguments.of(new Object(), IllegalArgumentException.class, "Unsupported type (plain Object) should raise IllegalArgumentException"), // Long.MAX_VALUE – overflow
        Arguments.of(Long.MAX_VALUE, IllegalArgumentException.class, "Long.MAX_VALUE is out of epoch range"), // Double (non‑integral numeric)
        Arguments.of(Double.valueOf(1.5e9), IllegalArgumentException.class, "Non‑integral numeric types are not supported"), // String with slashes (wrong format)
        Arguments.of("2022/02/28", DateTimeParseException.class, "Slash‑separated date string should cause parsing exception"), // Impossible date (Feb 30)
        Arguments.of("2022-02-30", DateTimeParseException.class, "Impossible date should trigger parsing exception"), // Empty string
        Arguments.of("", DateTimeParseException.class, "Empty string cannot be parsed"), // Whitespace‑only string
        Arguments.of("   ", DateTimeParseException.class, "String containing only whitespace should fail parsing"), // Invalid month (13)
        Arguments.of("2022-13-01", DateTimeParseException.class, "Month value 13 is out of range"), // Invalid month (0)
        Arguments.of("2022-00-10", DateTimeParseException.class, "Month value 0 is invalid"), // February 31 (non‑existent)
        Arguments.of("2022-02-31", DateTimeParseException.class, "February 31 does not exist"), // LocalTime – no date component
        Arguments.of(LocalTime.of(12, 34, 56), IllegalArgumentException.class, "LocalTime cannot be converted to LocalDate"), // OffsetTime – no date component
        Arguments.of(OffsetTime.of(12, 0, 0, 0, ZoneOffset.ofHours(2)), IllegalArgumentException.class, "OffsetTime cannot be converted to LocalDate"), // Year – ambiguous
        Arguments.of(Year.of(2023), IllegalArgumentException.class, "Year cannot be converted to LocalDate"), // YearMonth – missing day
        Arguments.of(YearMonth.of(2023, 2), IllegalArgumentException.class, "YearMonth cannot be converted to LocalDate"), // UUID – unrelated type
        Arguments.of(UUID.randomUUID(), IllegalArgumentException.class, "UUID is not a temporal type"), // BigDecimal – unsupported numeric type
        Arguments.of(new BigDecimal("1609459200"), IllegalArgumentException.class, "BigDecimal is not supported for epoch conversion"), // Very large BigDecimal (overflow)
        Arguments.of(new BigDecimal("9.223372036854775807E18"), IllegalArgumentException.class, "Large BigDecimal that would overflow should raise IllegalArgumentException"));
    }

    @Test
    void toLocalDate_givenNull_returnsNull() {
        // GIVEN
        Object source = null;
        // WHEN
        LocalDate result = BigIntegerConversions.toLocalDate(source, converter);
        // THEN
        assertNull(result, "Converting a null source should return null");
    }

    @Test
    void toLocalDate_givenZonedDateTime_returnsSameLocalDate() {
        // GIVEN
        ZonedDateTime now = ZonedDateTime.now(ZoneId.of("UTC"));
        LocalDate expected = now.toLocalDate();
        // WHEN
        LocalDate result = BigIntegerConversions.toLocalDate(now, converter);
        // THEN
        assertEquals(expected, result, "Converting a ZonedDateTime should yield its LocalDate component");
    }

    @Test
    void toLocalDate_givenDate_returnsCorrespondingLocalDate() {
        // GIVEN
        // 2022-01-01T00:00:00Z
        long epochMilli = 1_640_995_200_000L;
        Date date = new Date(epochMilli);
        LocalDate expected = ZonedDateTime.ofInstant(date.toInstant(), ZoneId.of("UTC")).toLocalDate();
        // WHEN
        LocalDate result = BigIntegerConversions.toLocalDate(date, converter);
        // THEN
        assertEquals(expected, result, "Converting a java.util.Date should produce the correct LocalDate based on UTC");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("validConversionProvider")
    void toLocalDate_validConversions(Object source, LocalDate expected, String description) {
        LocalDate result = BigIntegerConversions.toLocalDate(source, converter);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("exceptionProvider")
    void toLocalDate_invalidConversions(Object source, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> BigIntegerConversions.toLocalDate(source, converter), description);
    }

    @Test
    void toLocalDate_negativeEpochSeconds() {
        // -1 day
        BigInteger seconds = BigInteger.valueOf(-86400);
        LocalDate expected = LocalDate.of(1969, 12, 31);
        assertEquals(expected, BigIntegerConversions.toLocalDate(seconds, converter), "Negative epoch seconds should map to 1969‑12‑31");
    }

    @Test
    void toLocalDate_epochZero() {
        BigInteger zero = BigInteger.ZERO;
        LocalDate expected = LocalDate.of(1970, 1, 1);
        assertEquals(expected, BigIntegerConversions.toLocalDate(zero, converter), "Zero epoch seconds should map to the Unix epoch date");
    }

    @Test
    void toLocalDate_bigIntegerEpochMillis() {
        // 1609459200000 ms == 2021‑01‑01T00:00:00Z
        BigInteger millis = BigInteger.valueOf(1_609_459_200_000L);
        LocalDate expected = LocalDate.of(2021, 1, 1);
        assertEquals(expected, BigIntegerConversions.toLocalDate(millis, converter), "BigInteger representing epoch milliseconds should be interpreted correctly");
    }

    @Test
    void toLocalDate_converterThrowsException_propagates() {
        // Create a mock Converter that always throws IllegalStateException.
        Converter explodingConverter = mock(Converter.class);
        when(explodingConverter.convert(any(), any())).thenThrow(new IllegalStateException("converter failure"));
        LocalDate src = LocalDate.of(2022, 5, 1);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> BigIntegerConversions.toLocalDate(src, explodingConverter), "Exception from custom Converter should propagate");
        assertEquals("converter failure", ex.getMessage());
    }
}
