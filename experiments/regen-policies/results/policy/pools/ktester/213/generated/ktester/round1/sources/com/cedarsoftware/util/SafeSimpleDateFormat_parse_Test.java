package com.cedarsoftware.util;

import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.text.FieldPosition;
import java.util.Calendar;
import java.util.Map;
import java.util.HashMap;
import java.util.TimeZone;
import java.util.Date;
import java.util.Locale;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SafeSimpleDateFormat_parse_Test {

    private static final String DEFAULT_FORMAT = "yyyy-MM-dd";

    // Preserve the original default time‑zone so we can restore it after the suite.
    private static TimeZone originalDefaultTZ;

    private SafeSimpleDateFormat safeSdf;

    /**
     * -----------------------------------------------------------------
     *  Lifecycle methods
     *  -----------------------------------------------------------------
     */
    @BeforeAll
    static void setupBeforeAll() {
        originalDefaultTZ = TimeZone.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    }

    @BeforeEach
    void setupBeforeEach() {
        // Most tests will replace this instance with a format‑specific one.
        safeSdf = new SafeSimpleDateFormat(DEFAULT_FORMAT);
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test; the instance will be GC‑ed
        safeSdf = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        TimeZone.setDefault(originalDefaultTZ);
    }

    private static Stream<Arguments> validParsingProvider() {
        Calendar cal1 = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal1.clear();
        cal1.set(2023, Calendar.AUGUST, 15, 14, 30, 0);
        cal1.set(Calendar.MILLISECOND, 0);
        Calendar cal2 = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal2.clear();
        cal2.set(2020, Calendar.JANUARY, 2, 0, 0, 0);
        cal2.set(Calendar.MILLISECOND, 0);
        return Stream.of(
                Arguments.of("Standard parsing with yyyy-MM-dd HH:mm:ss", "yyyy-MM-dd HH:mm:ss",
                        "2023-08-15 14:30:00", 0, cal1, 19),
                Arguments.of("Parsing short date format MM/dd/yyyy", "MM/dd/yyyy",
                        "01/02/2020", 0, cal2, 10)
        );
    }

    private static Stream<Arguments> invalidParsingProvider() {
        return Stream.of(
                Arguments.of("Slash separators do not match yyyy-MM-dd HH:mm:ss",
                        "yyyy-MM-dd HH:mm:ss", "2023/08/15", 0, 0, 0),
                Arguments.of("Empty string cannot be parsed", "yyyy-MM-dd", "", 0, 0, 0)
        );
    }

    private static Stream<Arguments> partialParsingProvider() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.clear();
        cal.set(2020, Calendar.DECEMBER, 31, 23, 59, 59);
        cal.set(Calendar.MILLISECOND, 0);
        Calendar cal2 = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal2.clear();
        cal2.set(2023, Calendar.AUGUST, 15, 14, 30, 0);
        cal2.set(Calendar.MILLISECOND, 0);
        return Stream.of(
                // leading noise (3 chars) + 19 chars parsed = index 22
                Arguments.of("Parsing with leading noise and trailing noise",
                        "yyyy-MM-dd HH:mm:ss",
                        "xxx2020-12-31 23:59:59zzz",
                        3, cal, 22),
                // extra characters after a valid date
                Arguments.of("Extra characters after a valid date",
                        "yyyy-MM-dd HH:mm:ss",
                        "2023-08-15 14:30:00 extra",
                        0, cal2, 19)
        );
    }

    private static Stream<Arguments> whitespaceParsingProvider() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.clear();
        cal.set(2023, Calendar.AUGUST, 15, 14, 30, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return Stream.of(
                // 3 spaces + 19 chars parsed = index 22
                Arguments.of("Leading whitespace is ignored",
                        "yyyy-MM-dd HH:mm:ss",
                        "   2023-08-15 14:30:00", cal, 22),
                Arguments.of("Trailing whitespace is not part of pattern",
                        "yyyy-MM-dd HH:mm:ss",
                        "2023-08-15 14:30:00   ", cal, 19)
        );
    }

    @Test
    void parse_ValidDateString_ReturnsCorrectDateAndAdvancesPosition() {
        // given
        String source = "2023-08-15";
        ParsePosition pos = new ParsePosition(0);
        // when
        Date result = safeSdf.parse(source, pos);
        // then
        assertNotNull(result, "Resulting Date should not be null for a valid input");
        assertEquals(source.length(), pos.getIndex(),
                "ParsePosition index should be advanced to the end of the parsed text");
        Calendar expected = Calendar.getInstance();
        expected.clear();
        expected.set(2023, Calendar.AUGUST, 15);
        assertEquals(expected.getTimeInMillis(), result.getTime(),
                "Parsed date should represent 2023‑08‑15");
    }

    @Test
    void parse_InvalidDateString_ReturnsNullAndSetsErrorIndex() {
        // given
        String source = "not-a-date";
        ParsePosition pos = new ParsePosition(0);
        // when
        Date result = safeSdf.parse(source, pos);
        // then
        assertNull(result, "Result should be null for an unparsable string");
        assertEquals(0, pos.getErrorIndex(),
                "ParsePosition error index should be set to the position where parsing failed");
        assertEquals(0, pos.getIndex(),
                "ParsePosition index should remain at the start when parsing fails");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validParsingProvider")
    void parse_ValidScenarios(String description, String format, String source,
                              int startIndex, Calendar expectedCalendar, int expectedPosIndex) {
        // Arrange
        safeSdf = new SafeSimpleDateFormat(format);
        ParsePosition pos = new ParsePosition(startIndex);
        // Act
        Date result = safeSdf.parse(source, pos);
        // Assert
        assertNotNull(result, "Resulting Date should not be null for a valid input");
        assertEquals(expectedPosIndex, pos.getIndex(),
                "ParsePosition index should point after the parsed segment");
        assertEquals(expectedCalendar.getTimeInMillis(), result.getTime(),
                "Parsed instant does not match the expected value");
    }

    @Test
    void parse_NullSource_ThrowsNullPointerException() {
        safeSdf = new SafeSimpleDateFormat("yyyy-MM-dd");
        ParsePosition pos = new ParsePosition(0);
        assertThrows(NullPointerException.class,
                () -> safeSdf.parse(null, pos),
                "Passing a null source should throw NPE");
    }

    @Test
    void parse_NullParsePosition_ThrowsNullPointerException() {
        safeSdf = new SafeSimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        assertThrows(NullPointerException.class,
                () -> safeSdf.parse("2023-08-15 14:30:00", null),
                "Passing a null ParsePosition should throw NPE");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("invalidParsingProvider")
    void parse_InvalidInput_ReturnsNullAndSetsErrorIndex(String description, String format,
                                                         String source, int startIndex,
                                                         int expectedErrorIdx, int expectedPosIdx) {
        safeSdf = new SafeSimpleDateFormat(format);
        ParsePosition pos = new ParsePosition(startIndex);
        Date result = safeSdf.parse(source, pos);
        assertNull(result, "Result should be null for unparsable input");
        assertEquals(expectedErrorIdx, pos.getErrorIndex(),
                "Error index should be set to the start of failure");
        assertEquals(expectedPosIdx, pos.getIndex(),
                "ParsePosition index should remain unchanged on failure");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("partialParsingProvider")
    void parse_PartialWithOffset(String description, String format, String source,
                                 int startIdx, Calendar expectedCalendar, int expectedPosIdx) {
        safeSdf = new SafeSimpleDateFormat(format);
        ParsePosition pos = new ParsePosition(startIdx);
        Date result = safeSdf.parse(source, pos);
        assertNotNull(result);
        assertEquals(expectedPosIdx, pos.getIndex(),
                "ParsePosition should point after the parsed fragment");
        assertEquals(expectedCalendar.getTimeInMillis(), result.getTime(),
                "Parsed instant does not match expected value");
    }

    @Test
    void parse_LenientDefault_RollsOverInvalidDay() {
        safeSdf = new SafeSimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        // default lenient = true
        ParsePosition pos = new ParsePosition(0);
        Date result = safeSdf.parse("2023-02-30 10:00:00", pos);
        assertNotNull(result);
        assertEquals(19, pos.getIndex());
        Calendar expected = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        expected.clear();
        // 2023-02-30 rolls to 2023-03-02
        expected.set(2023, Calendar.MARCH, 2, 10, 0, 0);
        expected.set(Calendar.MILLISECOND, 0);
        assertEquals(expected.getTimeInMillis(), result.getTime(),
                "Lenient parsing should roll over invalid day");
    }

    @Test
    void parse_NonLenient_InvalidDay_ReturnsNull() {
        safeSdf = new SafeSimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        safeSdf.setLenient(false);
        ParsePosition pos = new ParsePosition(0);
        Date result = safeSdf.parse("2023-02-30 10:00:00", pos);
        assertNull(result);
        assertEquals(0, pos.getErrorIndex());
        assertEquals(0, pos.getIndex());
    }

    @Test
    void parse_TimeZoneOffset_ProducesCorrectInstantInUTC() {
        // ISO‑8601 like pattern with literal 'T' and timezone offset Z
        safeSdf = new SafeSimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssZ");
        ParsePosition pos = new ParsePosition(0);
        Date result = safeSdf.parse("2023-08-15T14:30:00+0200", pos);
        assertNotNull(result);
        assertEquals(24, pos.getIndex());
        // Expected instant: 2023‑08‑15 12:30:00 UTC
        Calendar expected = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        expected.clear();
        expected.set(2023, Calendar.AUGUST, 15, 12, 30, 0);
        expected.set(Calendar.MILLISECOND, 0);
        assertEquals(expected.getTimeInMillis(), result.getTime(),
                "Parsed instant should be adjusted for the +02:00 offset");
    }

    @Test
    void parse_TwoDigitYear_DefaultStart_MapsTo1900s() {
        safeSdf = new SafeSimpleDateFormat("yy/MM/dd");
        ParsePosition pos = new ParsePosition(0);
        Date result = safeSdf.parse("99/12/31", pos);
        assertNotNull(result);
        assertEquals(8, pos.getIndex());
        Calendar expected = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        expected.clear();
        expected.set(1999, Calendar.DECEMBER, 31, 0, 0, 0);
        expected.set(Calendar.MILLISECOND, 0);
        assertEquals(expected.getTimeInMillis(), result.getTime(),
                "Two‑digit year 99 should map to 1999 with default start (1900)");
    }

    @Test
    void parse_TwoDigitYear_CustomStart_MapsTo2000s() {
        safeSdf = new SafeSimpleDateFormat("yy/MM/dd");
        // Set the two‑digit year start to 2000‑01‑01
        Calendar start = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        start.clear();
        start.set(2000, Calendar.JANUARY, 1, 0, 0, 0);
        safeSdf.set2DigitYearStart(start.getTime());
        ParsePosition pos = new ParsePosition(0);
        Date result = safeSdf.parse("00/01/01", pos);
        assertNotNull(result);
        assertEquals(8, pos.getIndex());
        Calendar expected = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        expected.clear();
        expected.set(2000, Calendar.JANUARY, 1, 0, 0, 0);
        expected.set(Calendar.MILLISECOND, 0);
        assertEquals(expected.getTimeInMillis(), result.getTime(),
                "Two‑digit year 00 should map to 2000 after adjusting the start year");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("whitespaceParsingProvider")
    void parse_WhitespaceHandling(String description, String format, String source,
                                 Calendar expectedCalendar, int expectedPosIdx) {
        safeSdf = new SafeSimpleDateFormat(format);
        ParsePosition pos = new ParsePosition(0);
        Date result = safeSdf.parse(source, pos);
        assertNotNull(result);
        assertEquals(expectedPosIdx, pos.getIndex(),
                "ParsePosition should point after the parsed date portion");
        assertEquals(expectedCalendar.getTimeInMillis(), result.getTime(),
                "Parsed instant does not match expected value");
    }

    @Test
    void parse_NullFormatInConstructor_ThrowsNullPointerExceptionOnParse() {
        NullPointerException thrown = assertThrows(NullPointerException.class,
                () -> new SafeSimpleDateFormat(null),
                "Constructor should throw NPE when format is null");
        // Optionally verify the exception message if needed:
        // assertNotNull(thrown.getMessage());
    }
}