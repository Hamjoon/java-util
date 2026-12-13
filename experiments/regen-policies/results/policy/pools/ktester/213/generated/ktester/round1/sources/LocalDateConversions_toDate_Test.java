package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.sql.Timestamp;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class LocalDateConversions_toDate_Test {

    /**
     * Shared {@link Converter} instance used by all test methods.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter class requires a ConverterOptions instance.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // No external resources to clean up, but we null‑out the reference for completeness.
        converter = null;
    }

    private static Stream<Arguments> validNumberAndStringConversions() {
        return Stream.of(// Long value interpreted as epoch‑millis
        arguments(123456789L, "1970-01-02T10:17:36.789Z", "Long value should be interpreted as epoch milliseconds"), // Integer (Number) interpreted as epoch‑millis
        arguments(12345, "1970-01-01T00:00:12.345Z", "Integer value should be interpreted as epoch milliseconds"), // Numeric String parsed to long
        arguments("1609459200000", "2021-01-01T00:00:00.000Z", "String containing a numeric epoch‑millis value"));
    }

    private static Stream<Arguments> validDateAndTimestampConversions() {
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(1_550_000_000_000L);
        return Stream.of(arguments(new Date(0L), "1970-01-01T00:00:00.000Z", "Date with epoch‑millis 0"), arguments(new Timestamp(1_570_000_000_123L), "2020-01-12T04:13:20.123Z", "Timestamp should map to the same instant"), arguments(cal, "2019-02-13T23:33:20.000Z", "Calendar's timeInMillis should be reflected"));
    }

    private static Stream<Arguments> validJavaTimeConversions() {
        return Stream.of(arguments(Instant.ofEpochMilli(1625097600000L), "2021-07-01T00:00:00.000Z", "Instant maps directly to epoch‑millis"), arguments(LocalDate.of(2022, 5, 10), "2022-05-10T00:00:00.000Z", "LocalDate interpreted as start of day UTC"), arguments(LocalDateTime.of(2022, 5, 10, 15, 30, 45, 123_000_000), "2022-05-10T15:30:45.123Z", "LocalDateTime treated as UTC date‑time"), arguments(ZonedDateTime.of(2022, 12, 31, 23, 59, 59, 0, ZoneId.of("America/New_York")), "2023-01-01T04:59:59.000Z", "ZonedDateTime with EST offset converted to UTC"), arguments(OffsetDateTime.of(2022, 12, 31, 23, 0, 0, 0, ZoneOffset.ofHours(-2)), "2023-01-01T01:00:00.000Z", "OffsetDateTime with -02:00 offset normalized to UTC"), arguments(YearMonth.of(2023, 2), "2023-02-01T00:00:00.000Z", "YearMonth interpreted as first day of month UTC"), arguments(Year.of(2020), "2020-01-01T00:00:00.000Z", "Year interpreted as Jan‑01 UTC"));
    }

    private static Stream<Arguments> validStringRepresentations() {
        return Stream.of(arguments("2022-03-15T12:34:56Z", "2022-03-15T12:34:56.000Z", "ISO‑8601 instant string"), arguments("2022-03-15", "2022-03-15T00:00:00.000Z", "Date‑only string interpreted as midnight UTC"));
    }

    private static Stream<Arguments> boundaryEpochValues() {
        return Stream.of(arguments(Long.MAX_VALUE, "292278994-08-17T07:12:55.807Z", "Maximum long epoch‑millis"), arguments(-1L, "1969-12-31T23:59:59.999Z", "Negative epoch‑millis (-1) maps to last ms before epoch"));
    }

    private static Stream<Arguments> invalidUnsupportedTypes() {
        return Stream.of(arguments(MonthDay.of(12, 25), IllegalArgumentException.class, "MonthDay lacks a year and cannot be mapped to an instant"), arguments(new Object(), IllegalArgumentException.class, "Arbitrary object should cause IllegalArgumentException"));
    }

    /**
     * Verify that a {@link Long} representing epoch‑millis is converted unchanged.
     */
    @Test
    void toDate_fromLong_returnsSameInstant() {
        long epochMillis = 1_623_456_789_012L;
        Date result = LocalDateConversions.toDate(epochMillis, converter);
        assertNotNull(result);
        assertEquals(epochMillis, result.getTime(), "Date created from a Long should preserve the exact epoch milliseconds");
    }

    /**
     * Verify that a {@link Date} source yields an equal {@link Date} (same instant).
     */
    @Test
    void toDate_fromDate_returnsEqualDate() {
        Date source = new Date(1_600_000_000_000L);
        Date result = LocalDateConversions.toDate(source, converter);
        assertNotNull(result);
        assertEquals(source.getTime(), result.getTime(), "Converting a Date should produce a Date with the same epoch milliseconds");
    }

    /**
     * Verify that a {@link Calendar} source is converted based on its time in millis.
     */
    @Test
    void toDate_fromCalendar_returnsCorrespondingDate() {
        Calendar cal = new GregorianCalendar();
        cal.setTimeInMillis(1_550_000_000_000L);
        Date result = LocalDateConversions.toDate(cal, converter);
        assertNotNull(result);
        assertEquals(cal.getTimeInMillis(), result.getTime(), "Calendar's timeInMillis should be reflected in the resulting Date");
    }

    /**
     * Verify that a {@link Timestamp} source is converted correctly.
     */
    @Test
    void toDate_fromTimestamp_returnsCorrespondingDate() {
        Timestamp ts = new Timestamp(1_570_000_000_123L);
        Date result = LocalDateConversions.toDate(ts, converter);
        assertNotNull(result);
        assertEquals(ts.getTime(), result.getTime(), "Timestamp's epoch millis should be used for the resulting Date");
    }

    /**
     * Verify that a {@code null} source yields a Date representing epoch 0 (per Converter contract).
     */
    @Test
    void toDate_fromNull_returnsEpochZeroDate() {
        Date result = LocalDateConversions.toDate(null, converter);
        assertNotNull(result);
        assertEquals(0L, result.getTime(), "Null source should be converted to a Date at epoch 0 (1970‑01‑01T00:00:00Z)");
    }

    /* --------------------------------------------------------------
     *  Valid conversion tests – primitive and wrapper numbers / strings
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("validNumberAndStringConversions")
    void toDate_validNumbersAndStrings(Object from, String expectedIso, String description) {
        Date result = LocalDateConversions.toDate(from, converter);
        assertNotNull(result, "Resulting Date must not be null");
        Instant expected = Instant.parse(expectedIso);
        assertEquals(expected, result.toInstant(), () -> "Conversion of " + description + " did not produce the expected instant");
    }

    /* --------------------------------------------------------------
     *  Valid conversion tests – java.util.Date, java.sql.Timestamp,
     *  java.util.Calendar
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("validDateAndTimestampConversions")
    void toDate_validDateTypes(Object from, String expectedIso, String description) {
        Date result = LocalDateConversions.toDate(from, converter);
        assertNotNull(result);
        assertEquals(Instant.parse(expectedIso), result.toInstant(), () -> "Conversion of " + description + " failed");
    }

    /* --------------------------------------------------------------
     *  Valid conversion tests – java.time types
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("validJavaTimeConversions")
    void toDate_validJavaTimeTypes(Object from, String expectedIso, String description) {
        Date result = LocalDateConversions.toDate(from, converter);
        assertNotNull(result);
        assertEquals(Instant.parse(expectedIso), result.toInstant(), () -> "Conversion of " + description + " failed");
    }

    /* --------------------------------------------------------------
     *  Valid conversion tests – ISO‑8601 strings
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("validStringRepresentations")
    void toDate_validStringRepresentations(String from, String expectedIso, String description) {
        Date result = LocalDateConversions.toDate(from, converter);
        assertNotNull(result);
        assertEquals(Instant.parse(expectedIso), result.toInstant(), () -> "Conversion of " + description + " failed");
    }

    /* --------------------------------------------------------------
     *  Boundary condition tests – extreme epoch values
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("boundaryEpochValues")
    void toDate_boundaryEpochValues(Object from, String expectedIso, String description) {
        Date result = LocalDateConversions.toDate(from, converter);
        assertNotNull(result);
        assertEquals(Instant.parse(expectedIso), result.toInstant(), () -> "Boundary test failed for " + description);
    }

    /* --------------------------------------------------------------
     *  Invalid conversion tests – unsupported types
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("invalidUnsupportedTypes")
    void toDate_invalidUnsupportedTypes(Object from, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> LocalDateConversions.toDate(from, converter), () -> "Expected " + expectedException.getSimpleName() + " for " + description);
    }

    /* --------------------------------------------------------------
     *  Invalid conversion tests – malformed numeric string
     * -------------------------------------------------------------- */
    @Test
    void toDate_malformedNumericString_throwsNumberFormatException() {
        String malformed = "notANumber";
        assertThrows(NumberFormatException.class, () -> LocalDateConversions.toDate(malformed, converter), "Non‑numeric string should trigger NumberFormatException");
    }

    /* --------------------------------------------------------------
     *  Null source handling – according to JSON spec it should throw NPE
     * -------------------------------------------------------------- */
    @Test
    void toDate_nullSource_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> LocalDateConversions.toDate(null, converter), "Null source must result in NullPointerException");
    }
}