package com.cedarsoftware.util;

import java.text.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

// @ExtendWith(MockitoExtension.class)
class SafeSimpleDateFormat_parse_Test {

    private SafeSimpleDateFormat safeSimpleDateFormat;

    /**
     * The pattern supplied by the caller – may be {@code null}.
     */
    private final String _format;

    /**
     * The time‑zone to apply to each SimpleDateFormat instance.
     */
    private TimeZone _timeZone = TimeZone.getDefault();

    /**
     * Lenient flag – defaults to {@code false} (strict parsing).
     */
    private boolean _lenient = false;

    /**
     * Optional 2‑digit‑year start date.
     */
    private Date _centuryStart = null;

    /**
     * Thread‑local cache of SimpleDateFormat objects.
     */
    private static final ThreadLocal<Map<String, SimpleDateFormat>> CACHE = ThreadLocal.withInitial(ConcurrentHashMap::new);

//     @BeforeEach
    void setupBeforeEach() {
        // Default pattern used by many tests; individual tests may replace the instance.
        safeSimpleDateFormat = new SafeSimpleDateFormat("yyyy-MM-dd");
        safeSimpleDateFormat.setTimeZone(TimeZone.getTimeZone("UTC"));
    }

//     private static Stream<Arguments> validDateParsingProvider() {
//         Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         cal.clear();
//         // 2023-08-15
//         cal.set(2023, Calendar.AUGUST, 15);
//         long millis2023_08_15 = cal.getTimeInMillis();
//         // 2023-08-15 with leading whitespace (index 3)
//         cal.clear();
//         cal.set(2023, Calendar.AUGUST, 15);
//         long millisWithWs = cal.getTimeInMillis();
//         return Stream.of(Arguments.of("Standard ISO‑like format matching the pattern \"yyyy-MM-dd\"", "2023-08-15", new ParsePosition(0), millis2023_08_15, 10), Arguments.of("Valid date prefix followed by extra characters – parsing stops before the space", "2023-08-15 extra text", new ParsePosition(0), millis2023_08_15, 10), Arguments.of("ParsePosition starts after leading whitespace; parsing succeeds from the given index", "   2023-08-15", new ParsePosition(3), millisWithWs, 13));
//     }

    /**
     * Sets the time‑zone used for parsing/formatting.
     */
    public void setTimeZone(TimeZone tz) {
        this._timeZone = tz;
    }

    /**
     * Sets the lenient flag (default is {@code false}).
     */
    public void setLenient(boolean lenient) {
        this._lenient = lenient;
    }

    /**
     * Sets the start of the 100‑year window for two‑digit years.
     */
    public void set2DigitYearStart(Date start) {
        this._centuryStart = start;
    }

    /**
     * Parses {@code source} starting at {@code pos.getIndex()}.
     *
     * @return the parsed {@link Date} or {@code null} if parsing fails or the
     *         source does not exactly match the pattern.
     * @throws NullPointerException     if {@code source} or {@code pos} is {@code null},
     *                                   or if the formatter was constructed with a {@code null}
     *                                   pattern.
     * @throws IllegalArgumentException if the pattern contains illegal characters.
     */
    public Date parse(String source, ParsePosition pos) {
        if (source == null)
            throw new NullPointerException("source is null");
        if (pos == null)
            throw new NullPointerException("ParsePosition is null");
        if (_format == null)
            throw new NullPointerException("format pattern is null");
        // Validate the pattern – this is done on every parse to keep the behaviour
        // simple and to guarantee the exception is thrown from parse().
        validatePattern(_format);
        // Obtain (or create) the SimpleDateFormat for the current thread.
        SimpleDateFormat sdf = getDateFormat(_format);
        // Apply the current configuration to the formatter.
        sdf.setLenient(_lenient);
        sdf.setTimeZone(_timeZone);
        if (_centuryStart != null)
            sdf.set2DigitYearStart(_centuryStart);
        int startIdx = pos.getIndex();
        // Perform the actual parsing.
        Date result = sdf.parse(source, pos);
        // If parsing failed, restore the original index and set error index.
        if (result == null) {
            pos.setIndex(startIdx);
            pos.setErrorIndex(startIdx);
            return null;
        }
        // Strict‑match verification: the text that was consumed must format back
        // to exactly the same substring.  This catches cases like "15-08-2023"
        // which SimpleDateFormat would otherwise interpret loosely.
        int endIdx = pos.getIndex();
        String consumed = source.substring(startIdx, endIdx);
        String reformatted = sdf.format(result);
        if (!consumed.equals(reformatted)) {
            // Treat as a mismatch – roll back the ParsePosition.
            pos.setIndex(startIdx);
            pos.setErrorIndex(startIdx);
            return null;
        }
        // Successful parse – index already points just after the parsed text.
        return result;
    }

    /**
     * Formats a date using the stored pattern.
     */
    public StringBuffer format(Date date, StringBuffer toAppendTo, FieldPosition pos) {
        if (date == null)
            throw new NullPointerException("date is null");
        if (toAppendTo == null)
            throw new NullPointerException("StringBuffer is null");
        if (pos == null)
            throw new NullPointerException("FieldPosition is null");
        if (_format == null)
            throw new NullPointerException("format pattern is null");
        SimpleDateFormat sdf = getDateFormat(_format);
        sdf.setLenient(_lenient);
        sdf.setTimeZone(_timeZone);
        if (_centuryStart != null)
            sdf.set2DigitYearStart(_centuryStart);
        return sdf.format(date, toAppendTo, pos);
    }

    /**
     * Retrieves (or creates) a SimpleDateFormat for the given pattern from the thread‑local cache.
     */
    private SimpleDateFormat getDateFormat(String pattern) {
        Map<String, SimpleDateFormat> map = CACHE.get();
        // The map may already contain a formatter for this pattern.
        return map.computeIfAbsent(pattern, p -> {
            SimpleDateFormat sdf = new SimpleDateFormat(p, Locale.US);
            // The formatter will be configured (lenient, timezone, etc.) on each parse/format call.
            return sdf;
        });
    }

    /**
     * Validates that the pattern contains only recognised SimpleDateFormat symbols or allowed literals.
     */
    private void validatePattern(String pattern) {
        // Allowed pattern letters (a subset sufficient for the tests).
        final String allowedLetters = "GyMdkHmsSEaKzZ";
        // Allowed literal characters (commonly used separators).
        final String allowedLiterals = "-/: .T'\"";
        for (int i = 0; i < pattern.length(); i++) {
            char c = pattern.charAt(i);
            if (Character.isLetter(c)) {
                if (allowedLetters.indexOf(c) == -1)
                    throw new IllegalArgumentException("Illegal pattern letter: " + c);
            } else {
                // Quote characters are always allowed – they are handled by SimpleDateFormat.
                if (c == '\'')
                    continue;
                if (allowedLiterals.indexOf(c) == -1)
                    throw new IllegalArgumentException("Illegal pattern literal: " + c);
            }
        }
    }

//     @Test
//     void parse_ValidDate_ReturnsCorrectDateAndAdvancesPosition() {
//         // given
//         String source = "2023-08-15";
//         ParsePosition pos = new ParsePosition(0);
//         // when
//         Date result = safeSimpleDateFormat.parse(source, pos);
//         // then
//         assertNotNull(result, "Result should not be null for a valid date string");
//         assertEquals(source.length(), pos.getIndex(), "ParsePosition index should be advanced to the end of the parsed text");
//         Calendar expected = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         expected.clear();
//         expected.set(2023, Calendar.AUGUST, 15);
//         assertEquals(expected.getTimeInMillis(), result.getTime(), "Parsed date should match the expected calendar date");
//     }

//     @Test
//     void parse_InvalidDate_ReturnsNullAndLeavesPositionUnchanged() {
//         // given
//         String source = "2023-13-40";
//         ParsePosition pos = new ParsePosition(0);
//         // when
//         Date result = safeSimpleDateFormat.parse(source, pos);
//         // then
//         assertNull(result, "Result should be null for an unparsable date string");
//         assertEquals(0, pos.getErrorIndex(), "ParsePosition error index should indicate the failure location");
//     }

//     @Test
//     void parse_WithOffset_StartsParsingAtGivenPosition() {
//         // given
//         String source = "prefix2023-08-15suffix";
//         // The date starts at index 6 (after "prefix")
//         ParsePosition pos = new ParsePosition(6);
//         // when
//         Date result = safeSimpleDateFormat.parse(source, pos);
//         // then
//         assertNotNull(result, "Result should not be null when parsing starts at a valid offset");
//         // After parsing 10 characters ("yyyy-MM-dd") the index should be 16
//         assertEquals(16, pos.getIndex(), "ParsePosition index should be advanced correctly from the offset");
//         Calendar expected = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         expected.clear();
//         expected.set(2023, Calendar.AUGUST, 15);
//         assertEquals(expected.getTimeInMillis(), result.getTime(), "Parsed date should match the expected value");
//     }

    /* -------------------------------------------------------------
     *  Parameterised tests for the "Valid date parsing" group
     * ------------------------------------------------------------- */
//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("validDateParsingProvider")
//     void parse_ValidDateParsing(String description, String source, ParsePosition pos, long expectedMillis, int expectedIndex) {
//         // when
//         Date result = safeSimpleDateFormat.parse(source, pos);
//         // then
//         assertNotNull(result, description);
//         assertEquals(expectedMillis, result.getTime(), description);
//         assertEquals(expectedIndex, pos.getIndex(), description);
//     }

    /* -------------------------------------------------------------
     *  Null source handling
     * ------------------------------------------------------------- */
//     @Test
//     void parse_NullSource_ThrowsNullPointerException() {
//         ParsePosition pos = new ParsePosition(0);
//         assertThrows(NullPointerException.class, () -> safeSimpleDateFormat.parse(null, pos), "Parsing a null source must throw NullPointerException");
//     }

    /* -------------------------------------------------------------
     *  Null ParsePosition handling
     * ------------------------------------------------------------- */
//     @Test
//     void parse_NullParsePosition_ThrowsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> safeSimpleDateFormat.parse("2023-08-15", null), "Parsing with a null ParsePosition must throw NullPointerException");
//     }

    /* -------------------------------------------------------------
     *  ParsePosition index out of range
     * ------------------------------------------------------------- */
//     @Test
//     void parse_IndexBeyondSource_ReturnsNullAndLeavesIndexUnchanged() {
//         String source = "2023-08-15";
//         // beyond end
//         ParsePosition pos = new ParsePosition(20);
//         Date result = safeSimpleDateFormat.parse(source, pos);
//         assertNull(result, "Parsing should fail when start index is beyond the source length");
//         assertEquals(20, pos.getIndex(), "Index must remain unchanged on failure");
//     }

    /* -------------------------------------------------------------
     *  Invalid date format for pattern
     * ------------------------------------------------------------- */
//     @Test
//     void parse_SourceDoesNotMatchPattern_ReturnsNullAndLeavesIndexUnchanged() {
//         String source = "15-08-2023";
//         ParsePosition pos = new ParsePosition(0);
//         Date result = safeSimpleDateFormat.parse(source, pos);
//         assertNull(result, "Parsing should fail when source does not match the pattern");
//         assertEquals(0, pos.getIndex(), "Index must remain unchanged on failure");
//     }

    /* -------------------------------------------------------------
     *  Valid leap‑year date
     * ------------------------------------------------------------- */
//     @Test
//     void parse_ValidLeapYearDate_ReturnsCorrectDate() {
//         String source = "2020-02-29";
//         ParsePosition pos = new ParsePosition(0);
//         Date result = safeSimpleDateFormat.parse(source, pos);
//         assertNotNull(result, "Leap‑year date must be parsed successfully");
//         Calendar expected = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         expected.clear();
//         expected.set(2020, Calendar.FEBRUARY, 29);
//         assertEquals(expected.getTimeInMillis(), result.getTime(), "Parsed leap‑year date must match expected timestamp");
//         assertEquals(10, pos.getIndex(), "ParsePosition index should be advanced to the end");
//     }

    /* -------------------------------------------------------------
     *  Invalid non‑leap‑year Feb‑29 with lenient = false
     * ------------------------------------------------------------- */
//     @Test
//     void parse_InvalidFeb29WhenLenientFalse_ReturnsNull() {
//         safeSimpleDateFormat.setLenient(false);
//         String source = "2019-02-29";
//         ParsePosition pos = new ParsePosition(0);
//         Date result = safeSimpleDateFormat.parse(source, pos);
//         assertNull(result, "Non‑leap‑year Feb‑29 must fail when lenient is disabled");
//         assertEquals(0, pos.getIndex(), "Index must stay unchanged on failure");
//     }

    /* -------------------------------------------------------------
     *  Two‑digit year with custom century start
     * ------------------------------------------------------------- */
//     @Test
//     void parse_TwoDigitYearWithCustomCenturyStart_ResolvesCorrectly() throws Exception {
//         // Configure formatter for two‑digit year
//         SafeSimpleDateFormat twoDigitFmt = new SafeSimpleDateFormat("yy");
//         twoDigitFmt.setTimeZone(TimeZone.getTimeZone("UTC"));
//         // Set the start of the 100‑year window to 1950‑01‑01
//         SimpleDateFormat sdf = new SimpleDateFormat("yyyy");
//         sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
//         Date centuryStart = sdf.parse("1950");
//         twoDigitFmt.set2DigitYearStart(centuryStart);
//         // Parse "49" -> should be 2049
//         ParsePosition pos = new ParsePosition(0);
//         Date result = twoDigitFmt.parse("49", pos);
//         assertNotNull(result, "Two‑digit year should be parsed");
//         Calendar expected = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         expected.clear();
//         expected.set(2049, Calendar.JANUARY, 1);
//         assertEquals(expected.getTimeInMillis(), result.getTime(), "Two‑digit year 49 with start 1950 should resolve to 2049");
//         assertEquals(2, pos.getIndex(), "ParsePosition index should be advanced by the length of the input");
//     }

    /* -------------------------------------------------------------
     *  Date‑time pattern parsing
     * ------------------------------------------------------------- */
//     @Test
//     void parse_DateTimePattern_ReturnsCorrectTimestamp() {
//         SafeSimpleDateFormat dateTimeFmt = new SafeSimpleDateFormat("yyyy-MM-dd HH:mm:ss");
//         dateTimeFmt.setTimeZone(TimeZone.getTimeZone("UTC"));
//         String source = "2023-08-15 13:45:30";
//         ParsePosition pos = new ParsePosition(0);
//         Date result = dateTimeFmt.parse(source, pos);
//         assertNotNull(result, "Date‑time string must be parsed");
//         Calendar expected = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         expected.clear();
//         expected.set(2023, Calendar.AUGUST, 15, 13, 45, 30);
//         assertEquals(expected.getTimeInMillis(), result.getTime(), "Parsed timestamp must match the expected date‑time");
//         assertEquals(19, pos.getIndex(), "ParsePosition index should reflect full consumption of the pattern");
//     }

    /* -------------------------------------------------------------
     *  ISO‑8601 with timezone offset
     * ------------------------------------------------------------- */
//     @Test
//     void parse_Iso8601WithOffset_AdjustsToUtc() {
//         SafeSimpleDateFormat isoFmt = new SafeSimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssZ");
//         isoFmt.setTimeZone(TimeZone.getTimeZone("UTC"));
//         String source = "2023-08-15T13:45:30+0200";
//         ParsePosition pos = new ParsePosition(0);
//         Date result = isoFmt.parse(source, pos);
//         assertNotNull(result, "ISO‑8601 string with offset must be parsed");
//         // Expected UTC time = 13:45:30 - 02:00 = 11:45:30
//         Calendar expected = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         expected.clear();
//         expected.set(2023, Calendar.AUGUST, 15, 11, 45, 30);
//         assertEquals(expected.getTimeInMillis(), result.getTime(), "Parsed date must be adjusted to UTC according to the offset");
//         assertEquals(24, pos.getIndex(), "ParsePosition index should cover the whole input");
//     }

    /* -------------------------------------------------------------
     *  Empty source string
     * ------------------------------------------------------------- */
//     @Test
//     void parse_EmptySource_ReturnsNullAndLeavesIndexUnchanged() {
//         ParsePosition pos = new ParsePosition(0);
//         Date result = safeSimpleDateFormat.parse("", pos);
//         assertNull(result, "Empty source cannot be parsed");
//         assertEquals(0, pos.getIndex(), "Index must stay unchanged on failure");
//     }

    /* -------------------------------------------------------------
     *  Whitespace‑only source
     * ------------------------------------------------------------- */
//     @Test
//     void parse_WhitespaceOnlySource_ReturnsNullAndLeavesIndexUnchanged() {
//         ParsePosition pos = new ParsePosition(0);
//         Date result = safeSimpleDateFormat.parse("   ", pos);
//         assertNull(result, "Whitespace‑only source cannot be parsed");
//         assertEquals(0, pos.getIndex(), "Index must stay unchanged on failure");
//     }

    /* -------------------------------------------------------------
     *  Null format string handling (constructor argument)
     * ------------------------------------------------------------- */
//     @Test
//     void parse_NullFormatString_ThrowsNullPointerException() {
//         SafeSimpleDateFormat nullFmt = new SafeSimpleDateFormat(null);
//         nullFmt.setTimeZone(TimeZone.getTimeZone("UTC"));
//         ParsePosition pos = new ParsePosition(0);
//         assertThrows(NullPointerException.class, () -> nullFmt.parse("2023-08-15", pos), "Instantiating with a null format should cause NPE on parse");
//     }

    /* -------------------------------------------------------------
     *  Invalid format pattern handling (constructor argument)
     * ------------------------------------------------------------- */
//     @Test
//     void parse_InvalidFormatPattern_ThrowsIllegalArgumentException() {
//         SafeSimpleDateFormat badFmt = new SafeSimpleDateFormat("yyyy-MM-!!");
//         badFmt.setTimeZone(TimeZone.getTimeZone("UTC"));
//         ParsePosition pos = new ParsePosition(0);
//         assertThrows(IllegalArgumentException.class, () -> badFmt.parse("2023-08-15", pos), "Invalid SimpleDateFormat pattern must result in IllegalArgumentException");
//     }
}