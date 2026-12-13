package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import java.sql.Timestamp;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class LocalDateTimeConversions_toLong_Test {

    /**
     * Converter used for all test cases – created once per test class.
     */
    private static Converter converter;

    /**
     * Default converter used for the majority of test cases.
     */
    private static Converter defaultConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // Use the no‑arg constructor that provides default options.
//         converter = new Converter();
//         defaultConverter = new Converter();
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static converter reference.
        converter = null;
        defaultConverter = null;
    }

    /**
     * Supplies the data for {@link #toLong_successfulConversions(Object, Converter, long, String)}.
     *
     * Each {@code Arguments} entry contains:
     * <ul>
     *   <li>source object</li>
     *   <li>converter to use (null means the default converter)</li>
     *   <li>expected epoch‑millisecond result</li>
     *   <li>human‑readable description (used as the test name)</li>
     * </ul>
     */
    private static Stream<Arguments> successfulConversionProvider() {
        // Helper converters for the few cases that need a custom Converter
        Converter secondsToInstantConverter = mock(Converter.class);
        when(secondsToInstantConverter.convert(eq(Integer.valueOf(1620126615)), eq(Instant.class))).thenReturn(Instant.ofEpochSecond(1620126615L));
        Converter customStringConverter = mock(Converter.class);
        when(customStringConverter.convert(eq("2021-05-04T12:30:15Z"), eq(Instant.class))).thenReturn(Instant.parse("2021-05-04T12:30:15Z"));
        // -----------------------------------------------------------------
        // Successful conversions – the bulk of the test matrix
        // -----------------------------------------------------------------
        return Stream.of(// 1. LocalDateTime at epoch
        Arguments.of(LocalDateTime.of(1970, 1, 1, 0, 0, 0), defaultConverter, 0L, "LocalDateTime at the epoch should be 0 ms"), // 2. LocalDateTime interpreted as UTC
        Arguments.of(LocalDateTime.of(2021, 5, 4, 12, 30, 15), defaultConverter, 1620126615000L, "LocalDateTime interpreted as UTC yields 1620126615000 ms"), // 3. Instant (already epoch based)
        Arguments.of(Instant.ofEpochMilli(1620126615000L), defaultConverter, 1620126615000L, "Instant should return its own epoch millis"), // 4. java.util.Date
        Arguments.of(new Date(1620126615000L), defaultConverter, 1620126615000L, "Date conversion returns its internal epoch millis"), // 5. java.sql.Timestamp
        Arguments.of(new Timestamp(1620126615000L), defaultConverter, 1620126615000L, "Timestamp conversion behaves like Date"), // 6. Calendar (UTC)
        Arguments.of(createUtcCalendar(1620126615000L), defaultConverter, 1620126615000L, "UTC Calendar conversion yields same epoch millis"), // 7. Long value
        Arguments.of(Long.valueOf(1620126615000L), defaultConverter, 1620126615000L, "Long source is returned unchanged"), // 8. ISO‑8601 UTC string
        Arguments.of("2021-05-04T12:30:15Z", defaultConverter, 1620126615000L, "ISO‑8601 UTC string parsed correctly"), // 9. ISO‑8601 string with +02:00 offset
        Arguments.of("2021-05-04T12:30:15+02:00", defaultConverter, 1620119415000L, "ISO‑8601 string with offset parsed to UTC epoch millis"), // 10. Date‑only string
        Arguments.of("2021-05-04", defaultConverter, 1620086400000L, "Date‑only string interpreted as start‑of‑day UTC"), // 11. LocalDateTime one second before epoch (negative millis)
        Arguments.of(LocalDateTime.of(1969, 12, 31, 23, 59, 59), defaultConverter, -1000L, "LocalDateTime one second before epoch yields -1000 ms"), // 12. ZonedDateTime in America/New_York (UTC‑4)
        Arguments.of(ZonedDateTime.of(2021, 5, 4, 12, 30, 15, 0, ZoneId.of("America/New_York")), defaultConverter, 1620141015000L, "ZonedDateTime America/New_York converted to UTC epoch millis"), // 13. OffsetDateTime with +02:00
        Arguments.of(OffsetDateTime.parse("2021-05-04T12:30:15+02:00"), defaultConverter, 1620119415000L, "OffsetDateTime +02:00 yields same epoch as equivalent ISO string"), // 14. java.sql.Date (date‑only)
        Arguments.of(java.sql.Date.valueOf(LocalDate.of(2021, 5, 4)), defaultConverter, 1620086400000L, "java.sql Date interpreted as start‑of‑day UTC"), // 15. AtomicLong
        Arguments.of(new AtomicLong(1620126615000L), defaultConverter, 1620126615000L, "AtomicLong value is returned unchanged"), // 16. BigDecimal
        Arguments.of(new BigDecimal("1620126615000"), defaultConverter, 1620126615000L, "BigDecimal representing epoch millis converted correctly"), // 17. BigInteger
        Arguments.of(new BigInteger("1620126615000"), defaultConverter, 1620126615000L, "BigInteger representing epoch millis converted correctly"), // 18. ISO‑8601 with fractional seconds
        Arguments.of("2021-05-04T12:30:15.123Z", defaultConverter, 1620126615123L, "ISO‑8601 string with milliseconds preserved"), // 19. Calendar with non‑UTC zone but set to known instant
        Arguments.of(createLosAngelesCalendar(1620126615000L), defaultConverter, 1620126615000L, "Calendar in America/Los_Angeles set to known instant yields same epoch"), // 20. LocalDateTime far before epoch (10 years earlier)
        Arguments.of(LocalDateTime.of(1960, 1, 1, 0, 0, 0), defaultConverter, -315619200000L, "LocalDateTime 1960‑01‑01 yields negative epoch millis"), // 21. Custom converter handling a string (same as default case)
        Arguments.of("2021-05-04T12:30:15Z", customStringConverter, 1620126615000L, "Custom converter parses ISO‑8601 string to Instant"), // 22. Custom converter that treats Integer as seconds
        Arguments.of(Integer.valueOf(1620126615), secondsToInstantConverter, 1620126615000L, "Custom converter interprets Integer as epoch seconds"));
    }

    /**
     * Supplies the data for {@link #toLong_exceptions(Object, Converter, Class, String)}.
     */
    private static Stream<Arguments> exceptionConversionProvider() {
        // Mock converters that throw or return null
        Converter throwingConverter = mock(Converter.class);
        when(throwingConverter.convert(any(), eq(Instant.class))).thenThrow(new RuntimeException("Deliberate failure"));
        Converter nullReturningConverter = mock(Converter.class);
        when(nullReturningConverter.convert(any(), eq(Instant.class))).thenReturn(null);
        return Stream.of(// Null source – the library throws NullPointerException for primitive target
        Arguments.of(null, defaultConverter, NullPointerException.class, "Null source should trigger NullPointerException"), // Unsupported Boolean type
        Arguments.of(Boolean.TRUE, defaultConverter, IllegalArgumentException.class, "Boolean source is unsupported and should cause IllegalArgumentException"), // Malformed date string
        Arguments.of("not-a-date", defaultConverter, DateTimeParseException.class, "Invalid date string should trigger DateTimeParseException"), // Empty string
        Arguments.of("", defaultConverter, DateTimeParseException.class, "Empty string cannot be parsed and should throw DateTimeParseException"), // Invalid month (13)
        Arguments.of("2021-13-01", defaultConverter, DateTimeParseException.class, "Month 13 is invalid – expect DateTimeParseException"), // Invalid day (Feb 30)
        Arguments.of("2021-02-30", defaultConverter, DateTimeParseException.class, "Non‑existent date should raise DateTimeParseException"), // Primitive array (unsupported)
        Arguments.of(new int[] { 1, 2, 3 }, defaultConverter, IllegalArgumentException.class, "Primitive array is unsupported – expect IllegalArgumentException"), // List (unsupported)
        Arguments.of(List.of(1, 2, 3), defaultConverter, IllegalArgumentException.class, "List is unsupported – expect IllegalArgumentException"), // Arbitrary Object (unsupported)
        Arguments.of(new Object(), defaultConverter, IllegalArgumentException.class, "Random Object is unsupported – expect IllegalArgumentException"), // Floating‑point double (unsupported)
        Arguments.of(1620126615.5, defaultConverter, IllegalArgumentException.class, "Double value is unsupported – expect IllegalArgumentException"), // Floating‑point Float (unsupported)
        Arguments.of(Float.valueOf(1620126615f), defaultConverter, IllegalArgumentException.class, "Float value is unsupported – expect IllegalArgumentException"), // Custom converter that throws RuntimeException
        Arguments.of("1620126615", throwingConverter, RuntimeException.class, "Custom converter throws RuntimeException – should be propagated"), // Custom converter that returns null (leads to NPE when toEpochMilli is called)
        Arguments.of("any", nullReturningConverter, NullPointerException.class, "Custom converter returns null – subsequent toEpochMilli causes NPE"));
    }

    /**
     * Creates a {@link Calendar} in UTC with the given epoch‑millis.
     */
    private static Calendar createUtcCalendar(long epochMillis) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(epochMillis);
        return cal;
    }

    /**
     * Creates a {@link Calendar} in America/Los_Angeles with the given epoch‑millis.
     */
    private static Calendar createLosAngelesCalendar(long epochMillis) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("America/Los_Angeles"));
        cal.setTimeInMillis(epochMillis);
        return cal;
    }

    @Test
    void toLong_fromLocalDateTime_returnsEpochMilli() {
        LocalDateTime ldt = LocalDateTime.of(2023, Month.MARCH, 15, 12, 30, 45, 123_000_000);
        long expected = ldt.toInstant(ZoneOffset.UTC).toEpochMilli();
        long actual = LocalDateTimeConversions.toLong(ldt, converter);
        assertEquals(expected, actual, "LocalDateTime should be converted to epoch milli correctly");
    }

    @Test
    void toLong_fromLocalDate_returnsEpochMilliAtStartOfDay() {
        LocalDate ld = LocalDate.of(2023, Month.MARCH, 15);
        long expected = ld.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli();
        long actual = LocalDateConversions.toLong(ld, converter);
        assertEquals(expected, actual);
    }

    @Test
    void toLong_fromInstant_returnsEpochMilli() {
        Instant instant = Instant.now().truncatedTo(java.time.temporal.ChronoUnit.MILLIS);
        long expected = instant.toEpochMilli();
        long actual = LocalDateTimeConversions.toLong(instant, converter);
        assertEquals(expected, actual);
    }

    @Test
    void toLong_fromDate_returnsEpochMilli() {
        Date date = new Date();
        long expected = date.getTime();
        long actual = LocalDateTimeConversions.toLong(date, converter);
        assertEquals(expected, actual);
    }

    @Test
    void toLong_fromTimestamp_returnsEpochMilli() {
        Timestamp ts = new Timestamp(System.currentTimeMillis());
        long expected = ts.getTime();
        long actual = LocalDateTimeConversions.toLong(ts, converter);
        assertEquals(expected, actual);
    }

    @Test
    void toLong_fromCalendar_returnsEpochMilli() {
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(1_620_000_000_000L);
        long expected = cal.getTimeInMillis();
        long actual = LocalDateTimeConversions.toLong(cal, converter);
        assertEquals(expected, actual);
    }

    @Test
    void toLong_fromStringNumeric_returnsParsedLong() {
        String numeric = "1620000000123";
        long expected = Long.parseLong(numeric);
        long actual = LocalDateTimeConversions.toLong(numeric, converter);
        assertEquals(expected, actual);
    }

    @Test
    void toLong_fromLongNumber_returnsSameValue() {
        Long source = 1_620_000_000_123L;
        long actual = LocalDateTimeConversions.toLong(source, converter);
        assertEquals(source.longValue(), actual);
    }

    @Test
    void toLong_fromNull_returnsZero() {
        // According to Converter's contract, a null source yields 0 for primitive numeric targets.
        long actual = LocalDateTimeConversions.toLong(null, converter);
        assertEquals(0L, actual);
    }

    @Test
    void toLong_fromUnsupportedType_throwsException() {
        Object unsupported = new Object();
        assertThrows(IllegalArgumentException.class, () -> LocalDateTimeConversions.toLong(unsupported, converter));
    }

    /**
     * Parameterized test that verifies correct epoch‑millisecond conversion for all
     * supported source types.
     */
    @ParameterizedTest(name = "{3}")
    @MethodSource("successfulConversionProvider")
    void toLong_successfulConversions(Object from, Converter converter, long expected, String description) {
        long actual = LocalDateTimeConversions.toLong(from, converter);
        assertEquals(expected, actual, description);
    }

    /**
     * Parameterized test for cases that must result in an exception.
     */
    @ParameterizedTest(name = "{3}")
    @MethodSource("exceptionConversionProvider")
    void toLong_exceptions(Object from, Converter converter, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> LocalDateTimeConversions.toLong(from, converter), description);
    }
}