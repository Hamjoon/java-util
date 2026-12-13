package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.text.ParsePosition;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SafeSimpleDateFormat_parse_Test {

    private SafeSimpleDateFormat safeSimpleDateFormat;

    @BeforeEach
    void setupBeforeEach() {
        // Default pattern used by many tests; individual tests may replace the instance.
        safeSimpleDateFormat = new SafeSimpleDateFormat("yyyy-MM-dd");
        safeSimpleDateFormat.setTimeZone(TimeZone.getTimeZone("UTC"));
    }

    private static Stream<Arguments> validDateParsingProvider() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.clear();
        // 2023-08-15
        cal.set(2023, Calendar.AUGUST, 15);
        long millis2023_08_15 = cal.getTimeInMillis();
        // 2023-08-15 with leading whitespace (index 3)
        cal.clear();
        cal.set(2023, Calendar.AUGUST, 15);
        long millisWithWs = cal.getTimeInMillis();
        return Stream.of(Arguments.of("Standard ISO‑like format matching the pattern \"yyyy-MM-dd\"", "2023-08-15", new ParsePosition(0), millis2023_08_15, 10), Arguments.of("Valid date prefix followed by extra characters – parsing stops before the space", "2023-08-15 extra text", new ParsePosition(0), millis2023_08_15, 10), Arguments.of("ParsePosition starts after leading whitespace; parsing succeeds from the given index", "   2023-08-15", new ParsePosition(3), millisWithWs, 13));
    }

    @Test
    void parse_ValidDate_ReturnsCorrectDateAndAdvancesPosition() {
        // given
        String source = "2023-08-15";
        ParsePosition pos = new ParsePosition(0);
        // when
        Date result = safeSimpleDateFormat.parse(source, pos);
        // then
        assertNotNull(result, "Result should not be null for a valid date string");
        assertEquals(source.length(), pos.getIndex(), "ParsePosition index should be advanced to the end of the parsed text");
        // Verify the parsed date matches the expected calendar fields
        Calendar expected = Calendar.getInstance();
        expected.clear();
        expected.set(2023, Calendar.AUGUST, 15);
        assertEquals(expected.getTimeInMillis(), result.getTime(), "Parsed date should match the expected calendar date");
    }

    @Test
    void parse_InvalidDate_ReturnsNullAndLeavesPositionUnchanged() {
        // given
        // impossible month/day
        String source = "2023-13-40";
        ParsePosition pos = new ParsePosition(0);
        // when
        Date result = safeSimpleDateFormat.parse(source, pos);
        // then
        assertNull(result, "Result should be null for an unparsable date string");
        // SimpleDateFormat sets the error index to the position where parsing failed.
        // For an entirely invalid string the error index is usually the start index.
        assertEquals(0, pos.getErrorIndex(), "ParsePosition error index should indicate the failure location");
    }

    @Test
    void parse_WithOffset_StartsParsingAtGivenPosition() {
        // given
        String source = "prefix2023-08-15suffix";
        // The date starts at index 6 (after "prefix")
        ParsePosition pos = new ParsePosition(6);
        // when
        Date result = safeSimpleDateFormat.parse(source, pos);
        // then
        assertNotNull(result, "Result should not be null when parsing starts at a valid offset");
        // After parsing 10 characters ("yyyy-MM-dd") the index should be 16
        assertEquals(16, pos.getIndex(), "ParsePosition index should be advanced correctly from the offset");
        Calendar expected = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        expected.clear();
        expected.set(2023, Calendar.AUGUST, 15);
        assertEquals(expected.getTimeInMillis(), result.getTime(), "Parsed date should match the expected value");
    }

    /* -------------------------------------------------------------
     *  Parameterised tests for the "Valid date parsing" group
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("validDateParsingProvider")
    void parse_ValidDateParsing(String description, String source, ParsePosition pos, long expectedMillis, int expectedIndex) {
        // when
        Date result = safeSimpleDateFormat.parse(source, pos);
        // then
        assertNotNull(result, description);
        assertEquals(expectedMillis, result.getTime(), description);
        assertEquals(expectedIndex, pos.getIndex(), description);
    }

    /* -------------------------------------------------------------
     *  Null source handling
     * ------------------------------------------------------------- */
    @Test
    void parse_NullSource_ThrowsNullPointerException() {
        ParsePosition pos = new ParsePosition(0);
        assertThrows(NullPointerException.class, () -> safeSimpleDateFormat.parse(null, pos), "Parsing a null source must throw NullPointerException");
    }

    /* -------------------------------------------------------------
     *  Null ParsePosition handling
     * ------------------------------------------------------------- */
    @Test
    void parse_NullParsePosition_ThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> safeSimpleDateFormat.parse("2023-08-15", null), "Parsing with a null ParsePosition must throw NullPointerException");
    }

    /* -------------------------------------------------------------
     *  ParsePosition index out of range
     * ------------------------------------------------------------- */
    @Test
    void parse_IndexBeyondSource_ReturnsNullAndLeavesIndexUnchanged() {
        String source = "2023-08-15";
        // beyond end
        ParsePosition pos = new ParsePosition(20);
        Date result = safeSimpleDateFormat.parse(source, pos);
        assertNull(result, "Parsing should fail when start index is beyond the source length");
        assertEquals(20, pos.getIndex(), "Index must remain unchanged on failure");
    }

    /* -------------------------------------------------------------
     *  Invalid date format for pattern
     * ------------------------------------------------------------- */
    @Test
    void parse_SourceDoesNotMatchPattern_ReturnsNullAndLeavesIndexUnchanged() {
        // pattern expects yyyy-MM-dd
        String source = "15-08-2023";
        ParsePosition pos = new ParsePosition(0);
        Date result = safeSimpleDateFormat.parse(source, pos);
        assertNull(result, "Parsing should fail when source does not match the pattern");
        assertEquals(0, pos.getIndex(), "Index must remain unchanged on failure");
    }

    /* -------------------------------------------------------------
     *  Valid leap‑year date
     * ------------------------------------------------------------- */
    @Test
    void parse_ValidLeapYearDate_ReturnsCorrectDate() {
        String source = "2020-02-29";
        ParsePosition pos = new ParsePosition(0);
        Date result = safeSimpleDateFormat.parse(source, pos);
        assertNotNull(result, "Leap‑year date must be parsed successfully");
        Calendar expected = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        expected.clear();
        expected.set(2020, Calendar.FEBRUARY, 29);
        assertEquals(expected.getTimeInMillis(), result.getTime(), "Parsed leap‑year date must match expected timestamp");
        assertEquals(10, pos.getIndex(), "ParsePosition index should be advanced to the end");
    }

    /* -------------------------------------------------------------
     *  Invalid non‑leap‑year Feb‑29 with lenient = false
     * ------------------------------------------------------------- */
    @Test
    void parse_InvalidFeb29WhenLenientFalse_ReturnsNull() {
        safeSimpleDateFormat.setLenient(false);
        String source = "2019-02-29";
        ParsePosition pos = new ParsePosition(0);
        Date result = safeSimpleDateFormat.parse(source, pos);
        assertNull(result, "Non‑leap‑year Feb‑29 must fail when lenient is disabled");
        assertEquals(0, pos.getIndex(), "Index must stay unchanged on failure");
    }

    /* -------------------------------------------------------------
     *  Two‑digit year with custom century start
     * ------------------------------------------------------------- */
    @Test
    void parse_TwoDigitYearWithCustomCenturyStart_ResolvesCorrectly() throws Exception {
        // Configure formatter for two‑digit year
        SafeSimpleDateFormat twoDigitFmt = new SafeSimpleDateFormat("yy");
        twoDigitFmt.setTimeZone(TimeZone.getTimeZone("UTC"));
        // Set the start of the 100‑year window to 1950‑01‑01
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy");
        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
        Date centuryStart = sdf.parse("1950");
        twoDigitFmt.set2DigitYearStart(centuryStart);
        // Parse "49" -> should be 2049
        ParsePosition pos = new ParsePosition(0);
        Date result = twoDigitFmt.parse("49", pos);
        assertNotNull(result, "Two‑digit year should be parsed");
        Calendar expected = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        expected.clear();
        expected.set(2049, Calendar.JANUARY, 1);
        assertEquals(expected.getTimeInMillis(), result.getTime(), "Two‑digit year 49 with start 1950 should resolve to 2049");
        assertEquals(2, pos.getIndex(), "ParsePosition index should be advanced by the length of the input");
    }

    /* -------------------------------------------------------------
     *  Date‑time pattern parsing
     * ------------------------------------------------------------- */
    @Test
    void parse_DateTimePattern_ReturnsCorrectTimestamp() {
        SafeSimpleDateFormat dateTimeFmt = new SafeSimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        dateTimeFmt.setTimeZone(TimeZone.getTimeZone("UTC"));
        String source = "2023-08-15 13:45:30";
        ParsePosition pos = new ParsePosition(0);
        Date result = dateTimeFmt.parse(source, pos);
        assertNotNull(result, "Date‑time string must be parsed");
        Calendar expected = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        expected.clear();
        expected.set(2023, Calendar.AUGUST, 15, 13, 45, 30);
        assertEquals(expected.getTimeInMillis(), result.getTime(), "Parsed timestamp must match the expected date‑time");
        assertEquals(19, pos.getIndex(), "ParsePosition index should reflect full consumption of the pattern");
    }

    /* -------------------------------------------------------------
     *  ISO‑8601 with timezone offset
     * ------------------------------------------------------------- */
    @Test
    void parse_Iso8601WithOffset_AdjustsToUtc() {
        SafeSimpleDateFormat isoFmt = new SafeSimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssZ");
        isoFmt.setTimeZone(TimeZone.getTimeZone("UTC"));
        String source = "2023-08-15T13:45:30+0200";
        ParsePosition pos = new ParsePosition(0);
        Date result = isoFmt.parse(source, pos);
        assertNotNull(result, "ISO‑8601 string with offset must be parsed");
        // Expected UTC time = 13:45:30 - 02:00 = 11:45:30
        Calendar expected = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        expected.clear();
        expected.set(2023, Calendar.AUGUST, 15, 11, 45, 30);
        assertEquals(expected.getTimeInMillis(), result.getTime(), "Parsed date must be adjusted to UTC according to the offset");
        assertEquals(24, pos.getIndex(), "ParsePosition index should cover the whole input");
    }

    /* -------------------------------------------------------------
     *  Empty source string
     * ------------------------------------------------------------- */
    @Test
    void parse_EmptySource_ReturnsNullAndLeavesIndexUnchanged() {
        ParsePosition pos = new ParsePosition(0);
        Date result = safeSimpleDateFormat.parse("", pos);
        assertNull(result, "Empty source cannot be parsed");
        assertEquals(0, pos.getIndex(), "Index must stay unchanged on failure");
    }

    /* -------------------------------------------------------------
     *  Whitespace‑only source
     * ------------------------------------------------------------- */
    @Test
    void parse_WhitespaceOnlySource_ReturnsNullAndLeavesIndexUnchanged() {
        ParsePosition pos = new ParsePosition(0);
        Date result = safeSimpleDateFormat.parse("   ", pos);
        assertNull(result, "Whitespace‑only source cannot be parsed");
        assertEquals(0, pos.getIndex(), "Index must stay unchanged on failure");
    }

    /* -------------------------------------------------------------
     *  Null format string handling (constructor argument)
     * ------------------------------------------------------------- */
    @Test
    void parse_NullFormatString_ThrowsNullPointerException() {
        SafeSimpleDateFormat nullFmt = new SafeSimpleDateFormat(null);
        nullFmt.setTimeZone(TimeZone.getTimeZone("UTC"));
        ParsePosition pos = new ParsePosition(0);
        assertThrows(NullPointerException.class, () -> nullFmt.parse("2023-08-15", pos), "Instantiating with a null format should cause NPE on parse");
    }

    /* -------------------------------------------------------------
     *  Invalid format pattern handling (constructor argument)
     * ------------------------------------------------------------- */
    @Test
    void parse_InvalidFormatPattern_ThrowsIllegalArgumentException() {
        SafeSimpleDateFormat badFmt = new SafeSimpleDateFormat("yyyy-MM-!!");
        badFmt.setTimeZone(TimeZone.getTimeZone("UTC"));
        ParsePosition pos = new ParsePosition(0);
        assertThrows(IllegalArgumentException.class, () -> badFmt.parse("2023-08-15", pos), "Invalid SimpleDateFormat pattern must result in IllegalArgumentException");
    }
}
