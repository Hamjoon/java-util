package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import org.junit.jupiter.params.provider.Arguments;
import java.sql.Timestamp;

@ExtendWith(MockitoExtension.class)
class DateConversions_toCalendar_Test {

    /**
     * Shared Converter instance used by all tests.
     */
    private static Converter converter;

    /* --------------------------------------------------------------
     *  Custom converter behaviour – using Mockito mock
     * -------------------------------------------------------------- */
    @Mock
    Converter // injected by MockitoExtension
    mockConverter;

    /**
     * Set up once for the whole test class.
     */
    @BeforeAll
    static void setupBeforeAll() {
        // The Converter requires a ConverterOptions instance.
//         converter = new Converter(new ConverterOptions());
    }

    /**
     * Dispose of shared resources after all tests have run.
     */
    @AfterAll
    static void teardownAfterAll() {
        converter = null;
    }

    /* --------------------------------------------------------------
     *  Successful conversions – parameterised
     * -------------------------------------------------------------- */
    private static Stream<Arguments> successfulConversionsProvider() {
        ZoneId systemZone = ZoneId.systemDefault();
        // Helper to convert a LocalDateTime to epoch millis using the system default zone.
        long ldtToMillis = LocalDateTime.of(2021, 1, 1, 0, 0, 0).atZone(systemZone).toInstant().toEpochMilli();
        // Helper for YearMonth (first day of month at midnight)
        long ymToMillis = YearMonth.of(2021, 1).atDay(1).atStartOfDay(systemZone).toInstant().toEpochMilli();
        // Helper for Year (January 1st)
        long yearToMillis = Year.of(2021).atDay(1).atStartOfDay(systemZone).toInstant().toEpochMilli();
        // Helper for MonthDay – choose the most recent leap year (2020) for Feb 29.
        long monthDayToMillis = MonthDay.of(2, 29).atYear(2020).atStartOfDay(systemZone).toInstant().toEpochMilli();
        return Stream.of(// direct long
        arguments(1609459200000L, 1609459200000L, "Direct long value"), // integer (auto‑widened)
        arguments(12345, 12345L, "Integer widened to long"), // numeric string
        arguments("1609459200000", 1609459200000L, "String parsed as long"), // java.util.Date
        arguments(new Date(1609459200000L), 1609459200000L, "Date instance"), // java.time.Instant
        arguments(Instant.ofEpochMilli(1609459200000L), 1609459200000L, "Instant instance"), // java.time.LocalDateTime (system default zone)
        arguments(LocalDateTime.of(2021, 1, 1, 0, 0, 0), ldtToMillis, "LocalDateTime interpreted in system default zone"), // java.time.ZonedDateTime (UTC)
        arguments(ZonedDateTime.of(2021, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC), 1609459200000L, "ZonedDateTime with explicit UTC zone"), // java.time.OffsetDateTime (UTC)
        arguments(OffsetDateTime.of(2021, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC), 1609459200000L, "OffsetDateTime with UTC offset"), // java.time.YearMonth
        arguments(YearMonth.of(2021, 1), ymToMillis, "YearMonth interpreted as first day of month at midnight"), // java.time.Year
        arguments(Year.of(2021), yearToMillis, "Year interpreted as Jan 1st at midnight"), // java.time.MonthDay (leap‑year handling)
        arguments(MonthDay.of(2, 29), monthDayToMillis, "MonthDay without year defaults to most recent leap year"));
    }

    /* --------------------------------------------------------------
     *  Boundary & edge cases – parameterised
     * -------------------------------------------------------------- */
    private static Stream<Arguments> boundaryCasesProvider() {
        ZoneId systemZone = ZoneId.systemDefault();
        long localTimeMillis = LocalTime.of(12, 34, 56, 789_000_000).toNanoOfDay() / // milliseconds since start of day
        1_000_000L;
        return Stream.of(arguments(new BigDecimal("1609459200000"), 1609459200000L, "BigDecimal containing epoch millis"), arguments(new BigInteger("1609459200000"), 1609459200000L, "BigInteger containing epoch millis"), arguments(new AtomicLong(1609459200000L), 1609459200000L, "AtomicLong unwrapped to long"), arguments(Timestamp.valueOf("2021-01-01 00:00:00.123"), 1609459200123L, "Timestamp preserving millisecond fraction"), arguments(LocalTime.of(12, 34, 56, 789_000_000), localTimeMillis, "LocalTime interpreted as time‑of‑day on epoch date"));
    }

    /**
     * Verify that a {@code Long} representing epoch milliseconds is converted
     * to a {@link Calendar} whose {@code getTimeInMillis()} matches the original value.
     */
    @Test
    void toCalendar_fromLong() {
        // given
        long epochMillis = Instant.now().toEpochMilli();
        Long source = Long.valueOf(epochMillis);
        // when
        Calendar cal = DateConversions.toCalendar(source, converter);
        // then
        assertNotNull(cal, "Calendar should not be null");
        assertEquals(epochMillis, cal.getTimeInMillis(), "Calendar time should equal the original epoch milliseconds");
    }

    /**
     * Verify that a {@link Date} instance is converted correctly.
     */
    @Test
    void toCalendar_fromDate() {
        // given
        Date date = new Date();
        long expected = date.getTime();
        // when
        Calendar cal = DateConversions.toCalendar(date, converter);
        // then
        assertNotNull(cal, "Calendar should not be null");
        assertEquals(expected, cal.getTimeInMillis(), "Calendar time should equal the Date's epoch milliseconds");
    }

    /**
     * Verify that a numeric {@link String} is interpreted as epoch milliseconds.
     */
    @Test
    void toCalendar_fromString() {
        // given
        long epochMillis = Instant.now().toEpochMilli();
        String source = Long.toString(epochMillis);
        // when
        Calendar cal = DateConversions.toCalendar(source, converter);
        // then
        assertNotNull(cal, "Calendar should not be null");
        assertEquals(epochMillis, cal.getTimeInMillis(), "Calendar time should equal the parsed long value from the string");
    }

    /**
     * Verify that a {@link java.util.Map} containing a {@code "time"} key
     * is converted to a Calendar with the matching epoch milliseconds.
     */
    @Test
    void toCalendar_fromMap() {
        // given
        long epochMillis = Instant.now().toEpochMilli();
        java.util.Map<String, Object> map = java.util.Collections.singletonMap("time", epochMillis);
        // when
        Calendar cal = DateConversions.toCalendar(map, converter);
        // then
        assertNotNull(cal, "Calendar should not be null");
        assertEquals(epochMillis, cal.getTimeInMillis(), "Calendar time should equal the value stored under the 'time' key");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("successfulConversionsProvider")
    void toCalendar_successful(Object source, long expectedMillis, String description) {
        Calendar cal = DateConversions.toCalendar(source, converter);
        assertNotNull(cal, "Calendar should never be null");
        assertEquals(expectedMillis, cal.getTimeInMillis(), "Calendar epoch millis should match expected value");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("boundaryCasesProvider")
    void toCalendar_boundary(Object source, long expectedMillis, String description) {
        Calendar cal = DateConversions.toCalendar(source, converter);
        assertNotNull(cal);
        assertEquals(expectedMillis, cal.getTimeInMillis(), "Boundary case: " + description);
    }

    /* --------------------------------------------------------------
     *  Error handling – individual tests
     * -------------------------------------------------------------- */
    @Test
    void toCalendar_nullSource_throwsNPE() {
        assertThrows(NullPointerException.class, () -> DateConversions.toCalendar(null, converter), "Null source should cause NullPointerException");
    }

    @Test
    void toCalendar_emptyString_throwsNumberFormatException() {
        assertThrows(NumberFormatException.class, () -> DateConversions.toCalendar("", converter), "Empty string cannot be parsed as a number");
    }

    @Test
    void toCalendar_nonNumericString_throwsNumberFormatException() {
        assertThrows(NumberFormatException.class, () -> DateConversions.toCalendar("not a number", converter));
    }

    @Test
    void toCalendar_booleanSource_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> DateConversions.toCalendar(Boolean.TRUE, converter));
    }

    @Test
    void toCalendar_overflowString_throwsNumberFormatException() {
        // value larger than Long.MAX_VALUE
        String tooBig = "9223372036854775808";
        assertThrows(NumberFormatException.class, () -> DateConversions.toCalendar(tooBig, converter));
    }

    @Test
    void toCalendar_bigDecimalOverflow_throwsArithmeticException() {
        BigDecimal overflow = new BigDecimal("9223372036854775808");
        assertThrows(ArithmeticException.class, () -> DateConversions.toCalendar(overflow, converter));
    }

    @Test
    void toCalendar_nan_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> DateConversions.toCalendar(Double.NaN, converter));
    }

    @Test
    void toCalendar_infiniteFloat_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> DateConversions.toCalendar(Float.POSITIVE_INFINITY, converter));
    }

    @Test
    void toCalendar_arbitraryObject_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> DateConversions.toCalendar(new Object(), converter));
    }

    @Test
    void toCalendar_malformedNumericString_throwsNumberFormatException() {
        assertThrows(NumberFormatException.class, () -> DateConversions.toCalendar("12345abc", converter));
    }

    @Test
    void toCalendar_decimalStringWithoutIntegral_throwsNumberFormatException() {
        assertThrows(NumberFormatException.class, () -> DateConversions.toCalendar("123.0", converter));
    }

    @Test
    void toCalendar_atomicInteger_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> DateConversions.toCalendar(new java.util.concurrent.atomic.AtomicInteger(42), converter));
    }

    @Test
    void toCalendar_customNowStringConverter() {
        // Simulate a converter that maps the literal "now" to the current system time.
        long now = System.currentTimeMillis();
        when(mockConverter.convert(eq("now"), eq(Long.class))).thenReturn(now);
        Calendar cal = DateConversions.toCalendar("now", mockConverter);
        assertNotNull(cal);
        long diff = Math.abs(cal.getTimeInMillis() - now);
        assertTrue(diff <= 1000, "Calendar should represent 'now' within ±1 s");
    }

    @Test
    void toCalendar_customIsoDateStringConverter() {
        // Simulate a converter that parses ISO‑8601 dates (without time) as UTC midnight.
        String isoDate = "2021-02-28";
        long expected = LocalDate.parse(isoDate).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli();
        when(mockConverter.convert(eq(isoDate), eq(Long.class))).thenReturn(expected);
        Calendar cal = DateConversions.toCalendar(isoDate, mockConverter);
        assertNotNull(cal);
        assertEquals(expected, cal.getTimeInMillis(), "ISO‑date string should be converted to UTC midnight epoch millis");
    }
}