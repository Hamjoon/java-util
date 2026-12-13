package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.sql.Timestamp;
import java.util.*;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class LocalDateConversions_toInstant_Test {

    /**
     * Shared {@link Converter} used by all test methods.
     */
    private static Converter converter;

    /**
     * Original default time‑zone – restored after the test suite finishes.
     */
    private static TimeZone originalDefaultZone;

    /**
     * Shared {@link Converter} used for the “normal” conversion tests (null means “use default”).
     */
    private static Converter defaultConverter;

    /* --------------------------------------------------------------------- */
    @Mock
    Converter // parses a string with offset
    mockConverterParsingISOOffsetDateTime;

    @Mock
    Converter // returns an Instant directly
    mockConverterReturningInstant;

    @Mock
    Converter // throws RuntimeException
    mockConverterThrowingRuntimeException;

    @Mock
    Converter // returns null
    mockConverterReturningNull;

    @Mock
    Converter // returns a wrong type (e.g., Boolean)
    mockConverterReturningWrongType;

    @BeforeAll
    static void setupBeforeAll() {
        // Force a known default zone (UTC) – many conversions fall back to the
        // system default zone when no explicit zone is supplied.
        originalDefaultZone = TimeZone.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        // Initialise a Converter with default options (no explicit ConverterOptions needed).
//         converter = new Converter(new ConverterOptions());
    }

    @BeforeEach
    void resetMocks() {
        // Ensure each test starts with a clean mock state.
        Mockito.reset(mockConverterParsingISOOffsetDateTime, mockConverterReturningInstant, mockConverterThrowingRuntimeException, mockConverterReturningNull, mockConverterReturningWrongType);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Restore the original default zone to avoid side‑effects on other tests.
        TimeZone.setDefault(originalDefaultZone);
    }

    private static Stream<Arguments> failureScenarios() {
        return Stream.of(// null source → NPE
        Arguments.of(null, null, NullPointerException.class, "Passing a null source object must result in a NullPointerException"), // unsupported object type
        Arguments.of(new Object(), null, IllegalArgumentException.class, "An unsupported source type should cause an IllegalArgumentException"), // malformed string without a converter
        Arguments.of("not-a-date-time", null, IllegalArgumentException.class, "A malformed date‑time string with no Converter should cause an IllegalArgumentException"), // Integer (numeric but not supported)
        Arguments.of(Integer.valueOf(1234567890), null, IllegalArgumentException.class, "An Integer (epoch milliseconds) is not a supported numeric type"), // LocalTime – lacks date component
        Arguments.of(LocalTime.of(12, 34, 56), null, IllegalArgumentException.class, "A LocalTime lacks a date component; converting it to a ZonedDateTime is impossible"), // MonthDay – lacks year
        Arguments.of(MonthDay.of(3, 15), null, IllegalArgumentException.class, "MonthDay does not contain a year; conversion to an Instant cannot be performed"));
    }

    @Test
    void toInstant_fromDate_returnsCorrectInstant() {
        // GIVEN
        // 2022‑01‑01T00:00:00Z
        long epochMilli = 1_640_995_200_000L;
        Date date = new Date(epochMilli);
        // WHEN
        Instant result = LocalDateConversions.toInstant(date, converter);
        // THEN
        assertEquals(Instant.ofEpochMilli(epochMilli), result, "Instant derived from java.util.Date should match its epoch milli value");
    }

    @Test
    void toInstant_fromTimestamp_returnsCorrectInstant() {
        // GIVEN
        // 2022‑01‑01T00:00:00Z
        long epochMilli = 1_640_995_200_000L;
        Timestamp ts = new Timestamp(epochMilli);
        // add sub‑millisecond part
        ts.setNanos(123_456_789);
        // WHEN
        Instant result = LocalDateConversions.toInstant(ts, converter);
        // THEN
        Instant expected = Instant.ofEpochSecond(1_640_995_200L, 123_456_789);
        assertEquals(expected, result, "Instant derived from java.sql.Timestamp must include nanos component");
    }

    @Test
    void toInstant_fromZonedDateTime_returnsSameInstant() {
        // GIVEN
        ZonedDateTime zdt = ZonedDateTime.of(2022, 3, 15, 12, 30, 45, 987_654_321, ZoneId.of("America/New_York"));
        // WHEN
        Instant result = LocalDateConversions.toInstant(zdt, converter);
        // THEN
        assertEquals(zdt.toInstant(), result, "Instant derived from ZonedDateTime must be identical to its own instant");
    }

    @Test
    void toInstant_fromLocalDateTime_usesDefaultZoneUtc() {
        // GIVEN
        // LocalDateTime has no zone – conversion falls back to the default zone (UTC in our setup)
        LocalDateTime ldt = LocalDateTime.of(2022, 5, 20, 8, 15, 30, 555_000_000);
        ZonedDateTime expectedZdt = ldt.atZone(ZoneOffset.UTC);
        Instant expected = expectedZdt.toInstant();
        // WHEN
        Instant result = LocalDateConversions.toInstant(ldt, converter);
        // THEN
        assertEquals(expected, result, "LocalDateTime should be interpreted in the default UTC zone");
    }

    @Test
    void toInstant_fromLongEpochMilli_returnsCorrectInstant() {
        // GIVEN
        // 2022‑01‑01T00:00:00Z
        long epochMilli = 1_640_995_200_000L;
        // WHEN
        Instant result = LocalDateConversions.toInstant(epochMilli, converter);
        // THEN
        assertEquals(Instant.ofEpochMilli(epochMilli), result, "Instant derived from a Long epoch‑millis value must match that instant");
    }

    @Test
    void toInstant_fromStringIso8601_returnsCorrectInstant() {
        // GIVEN
        // The Converter supports ISO‑8601 strings for date‑time types.
        String iso = "2022-12-31T23:59:59.123Z";
        // WHEN
        Instant result = LocalDateConversions.toInstant(iso, converter);
        // THEN
        assertEquals(Instant.parse(iso), result, "String in ISO‑8601 format should be converted to the matching Instant");
    }

    @Test
    void toInstant_fromInstant_returnsSameInstance() {
        Instant source = Instant.parse("2023-03-15T12:34:56Z");
        Instant result = LocalDateConversions.toInstant(source, null);
        assertSame(source, result, "When the source is already an Instant it must be returned unchanged");
    }

    @Test
    void toInstant_fromTimestamp_preservesNanos() {
        long epochMilli = 1_640_995_200_000L;
        Timestamp ts = new Timestamp(epochMilli);
        ts.setNanos(123_456_789);
        Instant result = LocalDateConversions.toInstant(ts, null);
        Instant expected = Instant.ofEpochSecond(1_640_995_200L, 123_456_789);
        assertEquals(expected, result);
    }

    @Test
    void toInstant_fromStringIsoOffset_usingCustomConverter() {
        // Input string with a +02:00 offset.
        String input = "2023-03-15T12:34:56+02:00";
        // The mock converter pretends to parse the string into a ZonedDateTime.
        ZonedDateTime parsed = ZonedDateTime.parse(input);
        Mockito.when(mockConverterParsingISOOffsetDateTime.convert(eq(input), eq(ZonedDateTime.class))).thenReturn(parsed);
        Instant result = LocalDateConversions.toInstant(input, mockConverterParsingISOOffsetDateTime);
        assertEquals(parsed.toInstant(), result);
    }

    @Test
    void toInstant_fromLocalDateTime_usesSystemDefaultZone() {
        LocalDateTime ldt = LocalDateTime.of(2023, 3, 15, 12, 34, 56);
        // System default zone is UTC (forced in @BeforeAll)
        ZonedDateTime expected = ldt.atZone(ZoneId.systemDefault());
        Instant result = LocalDateConversions.toInstant(ldt, null);
        assertEquals(expected.toInstant(), result);
    }

    @Test
    void toInstant_fromOffsetDateTime_convertsCorrectly() {
        OffsetDateTime odt = OffsetDateTime.of(2023, 3, 15, 12, 34, 56, 0, ZoneOffset.ofHours(2));
        Instant result = LocalDateConversions.toInstant(odt, null);
        assertEquals(odt.toInstant(), result);
    }

    @Test
    void toInstant_fromCalendar_usesEpochMillis() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(1_640_995_200_000L);
        Instant result = LocalDateConversions.toInstant(cal, null);
        assertEquals(Instant.ofEpochMilli(cal.getTimeInMillis()), result);
    }

    @Test
    void toInstant_fromLocalDate_interpretedAsMidnight() {
        LocalDate ld = LocalDate.of(2023, 3, 15);
        ZonedDateTime expected = ld.atStartOfDay(ZoneId.systemDefault());
        Instant result = LocalDateConversions.toInstant(ld, null);
        assertEquals(expected.toInstant(), result);
    }

    @Test
    void toInstant_fromYearMonth_firstDayMidnight() {
        YearMonth ym = YearMonth.of(2023, 3);
        LocalDate first = ym.atDay(1);
        ZonedDateTime expected = first.atStartOfDay(ZoneId.systemDefault());
        Instant result = LocalDateConversions.toInstant(ym, null);
        assertEquals(expected.toInstant(), result);
    }

    @Test
    void toInstant_fromYear_januaryFirstMidnight() {
        Year y = Year.of(2023);
        LocalDate first = y.atMonth(1).atDay(1);
        ZonedDateTime expected = first.atStartOfDay(ZoneId.systemDefault());
        Instant result = LocalDateConversions.toInstant(y, null);
        assertEquals(expected.toInstant(), result);
    }

    @Test
    void toInstant_fromSqlDate_interpretedAsMidnight() {
        java.sql.Date sqlDate = java.sql.Date.valueOf("2023-03-15");
        LocalDate ld = sqlDate.toLocalDate();
        ZonedDateTime expected = ld.atStartOfDay(ZoneId.systemDefault());
        Instant result = LocalDateConversions.toInstant(sqlDate, null);
        assertEquals(expected.toInstant(), result);
    }

    @Test
    void toInstant_fromCalendarWithNonUtcZone_usesAbsoluteMillis() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("America/New_York"));
        // same epoch milli as UTC test
        cal.setTimeInMillis(1_640_995_200_000L);
        Instant result = LocalDateConversions.toInstant(cal, null);
        assertEquals(Instant.ofEpochMilli(1_640_995_200_000L), result);
    }

    @Test
    void toInstant_fromLongMaxValue_isHandled() {
        Instant result = LocalDateConversions.toInstant(Long.MAX_VALUE, null);
        assertEquals(Instant.ofEpochMilli(Long.MAX_VALUE), result);
    }

    @Test
    void toInstant_fromNegativeLong_isHandled() {
        Instant result = LocalDateConversions.toInstant(-1L, null);
        assertEquals(Instant.ofEpochMilli(-1L), result);
    }

    @Test
    void toInstant_customConverterReturnsInstant_isForwarded() {
        String iso = "2023-03-15T12:34:56Z";
        Instant instant = Instant.parse(iso);
        Mockito.when(mockConverterReturningInstant.convert(eq(iso), eq(Instant.class))).thenReturn(instant);
        Instant result = LocalDateConversions.toInstant(iso, mockConverterReturningInstant);
        assertEquals(instant, result);
    }

    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("failureScenarios")
    void toInstant_failureScenarios(Object from, Converter conv, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> LocalDateConversions.toInstant(from, conv), description);
    }

    @Test
    void toInstant_converterThrowsRuntimeException_propagates() {
        String input = "2023-03-15T12:34:56Z";
        Mockito.when(mockConverterThrowingRuntimeException.convert(eq(input), any())).thenThrow(new RuntimeException("boom"));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> LocalDateConversions.toInstant(input, mockConverterThrowingRuntimeException), "If the supplied Converter throws a RuntimeException, it must propagate");
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void toInstant_converterReturnsNull_resultsInNPE() {
        String input = "2023-03-15T12:34:56Z";
        Mockito.when(mockConverterReturningNull.convert(eq(input), any())).thenReturn(null);
        assertThrows(NullPointerException.class, () -> LocalDateConversions.toInstant(input, mockConverterReturningNull), "When the Converter returns null, a NullPointerException should be thrown");
    }

    @Test
    void toInstant_converterReturnsWrongType_causesClassCastException() {
        String input = "2023-03-15T12:34:56Z";
        Mockito.when(mockConverterReturningWrongType.convert(eq(input), any())).thenReturn(// wrong type on purpose
        Boolean.TRUE);
        assertThrows(ClassCastException.class, () -> LocalDateConversions.toInstant(input, mockConverterReturningWrongType), "If the Converter returns an object that is not a ZonedDateTime/Instant, a ClassCastException should be thrown");
    }
}