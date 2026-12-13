package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import java.sql.Timestamp;
import java.sql.Date;                 // java.sql.Date imported without alias
import java.time.*;
import java.util.*;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link Converter#convertToSqlDate(Object)} covering the exhaustive
 * test matrix supplied in the JSON description.
 *
 * The test class follows the pre‑defined framework – the @Before/@After methods are left untouched.
 * Each test scenario is documented with a comment and uses either a simple @Test or a
 * @ParameterizedTest with a MethodSource for readability and maintainability.
 */
@ExtendWith(MockitoExtension.class)
class Converter_convertToSqlDate_Test {

    @BeforeAll
    static void setupBeforeAll() {
        // No global resources required for the Converter static instance
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure a clean state before each test – the static Converter instance is
        // already initialized by the class under test, and we do not add/remove
        // conversions in these tests.
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up after each test
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global teardown needed
    }

    /* -------------------------------------------------------------------------
     * Existing tests from the original framework (kept unchanged)
     * ------------------------------------------------------------------------- */

    @Test
    void convertNullReturnsNull() {
        // GIVEN a null input
        Object input = null;

        // WHEN converting to a SQL‑compatible Date
        java.util.Date result = Converter.convertToSqlDate(input);

        // THEN the result should be null
        assertNull(result, "Converting null should return null");
    }

    @Test
    void convertDateReturnsSameInstance() {
        // GIVEN a java.util.Date instance
        java.util.Date now = new java.util.Date();

        // WHEN converting
        java.util.Date result = Converter.convertToSqlDate(now);

        // THEN the result should be equal (the conversion is a no‑op for Date)
        assertEquals(now, result, "Converting a Date should return an equal Date");
    }

    @Test
    void convertTimestampToDate() {
        // GIVEN a java.sql.Timestamp
        long nowMillis = System.currentTimeMillis();
        Timestamp ts = new Timestamp(nowMillis);

        // WHEN converting
        java.util.Date result = Converter.convertToSqlDate(ts);

        // THEN the result should be a java.util.Date with the same epoch milliseconds
        assertNotNull(result);
        assertEquals(new java.util.Date(nowMillis), result);
    }

    @Test
    void convertLocalDateToSqlDate() {
        // GIVEN a java.time.LocalDate (2023‑05‑10)
        LocalDate localDate = LocalDate.of(2023, 5, 10);

        // WHEN converting
        java.util.Date result = Converter.convertToSqlDate(localDate);

        // THEN the result should be a java.sql.Date representing the same day
        assertNotNull(result);
        assertTrue(result instanceof java.sql.Date, "Result should be a java.sql.Date");
        java.sql.Date sqlDate = (java.sql.Date) result;
        assertEquals(java.sql.Date.valueOf(localDate), sqlDate);
    }

    @Test
    void convertLocalDateTimeToTimestamp() {
        // GIVEN a java.time.LocalDateTime (2023‑05‑10T15:30:45)
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 10, 15, 30, 45);

        // WHEN converting
        java.util.Date result = Converter.convertToSqlDate(ldt);

        // THEN the result should be a java.sql.Timestamp with matching epoch milliseconds
        assertNotNull(result);
        assertTrue(result instanceof Timestamp, "Result should be a java.sql.Timestamp");
        Timestamp ts = (Timestamp) result;

        // Build the expected epoch milliseconds using the default system time‑zone
        long expectedMillis = java.util.Date.from(
                ldt.atZone(ZoneId.systemDefault()).toInstant()
        ).getTime();

        assertEquals(expectedMillis, ts.getTime(), "Timestamp epoch millis should match the LocalDateTime");
    }

    @Test
    void convertCalendarToDate() {
        // GIVEN a Calendar set to a known instant (2022‑01‑01 12:00:00.000 UTC)
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.set(2022, Calendar.JANUARY, 1, 12, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        java.util.Date expected = cal.getTime();

        // WHEN converting
        java.util.Date result = Converter.convertToSqlDate(cal);

        // THEN the result should equal the Calendar's time
        assertNotNull(result);
        assertEquals(expected, result);
    }

    @Test
    void convertStringToDate() {
        // GIVEN a parsable date string (ISO‑8601)
        String isoDate = "2023-07-15T10:20:30";

        // WHEN converting
        java.util.Date result = Converter.convertToSqlDate(isoDate);

        // THEN the result should be a java.sql.Timestamp representing the same instant
        assertNotNull(result);
        assertTrue(result instanceof Timestamp, "Result should be a java.sql.Timestamp");

        long expectedMillis = java.util.Date.from(
                LocalDateTime.parse(isoDate).atZone(ZoneId.systemDefault()).toInstant()
        ).getTime();

        assertEquals(expectedMillis, result.getTime(),
                "Converted timestamp should match the parsed ISO‑8601 string");
    }

    /* -------------------------------------------------------------------------
     * Parameterized tests for the exhaustive JSON matrix
     * ------------------------------------------------------------------------- */

    /*** Supported source types that should yield a java.sql.Date ***/
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("supportedConversionProvider")
    void testSupportedConversions(String description, Object input, Date expected) {
        java.util.Date result = Converter.convertToSqlDate(input);
        assertNotNull(result, description + " – result should not be null");
        assertTrue(result instanceof Date, description + " – result type");
        assertEquals(expected, result, description + " – value");
    }

    /*** Unsupported source types that must throw IllegalArgumentException ***/
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("unsupportedConversionProvider")
    void testUnsupportedConversions(String description, Object input) {
        assertThrows(IllegalArgumentException.class,
                () -> Converter.convertToSqlDate(input),
                description + " – expected IllegalArgumentException");
    }

    /*** Special cases that should also throw IllegalArgumentException ***/
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("exceptionConversionProvider")
    void testExceptionConversions(String description, Object input) {
        assertThrows(IllegalArgumentException.class,
                () -> Converter.convertToSqlDate(input),
                description + " – expected IllegalArgumentException");
    }

    /* -------------------------------------------------------------------------
     * Method sources
     * ------------------------------------------------------------------------- */

    /** Provider for all successful conversions defined in the JSON spec. */
    private static Stream<Arguments> supportedConversionProvider() {
        return Stream.of(
                // java.util.Date -> java.sql.Date (time truncated)
                Arguments.of("java.util.Date input",
                        java.util.Date.from(Instant.parse("2023-03-15T12:34:56Z")),
                        Date.valueOf(LocalDate.of(2023, 3, 15))),

                // java.sql.Timestamp -> java.sql.Date (time truncated)
                Arguments.of("java.sql.Timestamp input",
                        Timestamp.valueOf("2022-12-31 23:59:59.123"),
                        Date.valueOf(LocalDate.of(2022, 12, 31))),

                // java.time.LocalDate -> java.sql.Date (direct mapping)
                Arguments.of("java.time.LocalDate input",
                        LocalDate.of(2021, 2, 28),
                        Date.valueOf(LocalDate.of(2021, 2, 28))),

                // java.time.LocalDateTime -> java.sql.Date (date part only)
                Arguments.of("java.time.LocalDateTime input (leap day)",
                        LocalDateTime.of(2020, 2, 29, 15, 45, 30),
                        Date.valueOf(LocalDate.of(2020, 2, 29))),

                // java.time.ZonedDateTime -> java.sql.Date (converted to UTC first)
                Arguments.of("java.time.ZonedDateTime input (UTC‑2 offset)",
                        ZonedDateTime.of(
                                LocalDateTime.of(2024, 1, 1, 0, 0, 0),
                                ZoneId.of("Europe/Paris")), // +01:00 (or +02:00 DST) – will be handled by library
                        // Expected UTC date is 2023‑12‑31 because Paris is +01/02 at that moment
                        Date.valueOf(LocalDate.of(2023, 12, 31))),

                // java.util.Calendar -> java.sql.Date (time truncated)
                Arguments.of("java.util.Calendar input",
                        calendarFromInstant(Instant.parse("2022-07-04T08:00:00Z")),
                        Date.valueOf(LocalDate.of(2022, 7, 4))),

                // String "2021-11-30" -> java.sql.Date
                Arguments.of("String date input (date only)",
                        "2021-11-30",
                        Date.valueOf(LocalDate.of(2021, 11, 30))),

                // String "2021-11-30T23:59:59" -> java.sql.Date (time ignored)
                Arguments.of("String date‑time input",
                        "2021-11-30T23:59:59",
                        Date.valueOf(LocalDate.of(2021, 11, 30))),

                // Long epoch millis 1638316800000L -> 2021‑12‑01
                Arguments.of("Long epoch milliseconds input (positive)",
                        1638316800000L,
                        Date.valueOf(LocalDate.of(2021, 12, 1))),

                // Long epoch millis -86400000L -> 1969‑12‑31
                Arguments.of("Long epoch milliseconds input (negative)",
                        -86400000L,
                        Date.valueOf(LocalDate.of(1969, 12, 31))),

                // Boundary epoch zero -> 1970‑01‑01
                Arguments.of("Boundary epoch zero",
                        0L,
                        Date.valueOf(LocalDate.of(1970, 1, 1)))
        );
    }

    /** Provider for inputs that are unsupported and must raise IllegalArgumentException. */
    private static Stream<Arguments> unsupportedConversionProvider() {
        return Stream.of(
                Arguments.of("Unsupported type: java.lang.Object",
                        new Object()),

                Arguments.of("Unsupported numeric type: Double",
                        12345.67d),

                Arguments.of("Unsupported numeric type: Float",
                        12.34f),

                Arguments.of("Unsupported type: java.time.OffsetDateTime",
                        OffsetDateTime.parse("2021-11-30T10:15:30+01:00")),

                Arguments.of("Unsupported type: java.time.Instant",
                        Instant.ofEpochMilli(1638316800000L)),

                Arguments.of("Unsupported type: java.sql.Time",
                        java.sql.Time.valueOf("12:34:56")),

                Arguments.of("Unsupported collection type: List",
                        Arrays.asList("2021-01-01"))
        );
    }

    /** Provider for inputs that are syntactically valid but should cause parsing failures. */
    private static Stream<Arguments> exceptionConversionProvider() {
        return Stream.of(
                Arguments.of("Invalid string format (non‑ISO)",
                        "31-12-2021"),

                Arguments.of("Empty String",
                        ""),

                Arguments.of("Whitespace only String",
                        "   "),

                Arguments.of("Non‑existent calendar date",
                        "2021-02-30"),

                Arguments.of("Overflow epoch milliseconds (Long.MAX_VALUE)",
                        Long.MAX_VALUE)
        );
    }

    /* -------------------------------------------------------------------------
     * Helper utilities
     * ------------------------------------------------------------------------- */

    /** Creates a Calendar instance from an {@link Instant} using UTC time‑zone. */
    private static Calendar calendarFromInstant(Instant instant) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTime(java.util.Date.from(instant));
        return cal;
    }
}