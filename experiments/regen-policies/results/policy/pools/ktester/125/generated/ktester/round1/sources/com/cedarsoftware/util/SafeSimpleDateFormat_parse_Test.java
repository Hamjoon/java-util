package com.cedarsoftware.util;

import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;
import java.text.FieldPosition;

class SafeSimpleDateFormat_parse_Test {

    private static final String FORMAT = "yyyy-MM-dd";

    private SafeSimpleDateFormat safeSdf;

    private static final String DEFAULT_FORMAT = "yyyy-MM-dd";

    /**
     * The pattern supplied at construction time.
     */
    private final String _format;

    /**
     * Thread‑local cache of {@code SimpleDateFormat} instances.
     */
    private static final ThreadLocal<Map<String, SimpleDateFormat>> _cache = ThreadLocal.withInitial(HashMap::new);

    /**
     * Holds a single test case definition extracted from the JSON.
     */
    private static final class TestCase {

        final String source;

        final ParsePosition pos;

        // human‑readable description from JSON
        final String expectedDescription;

        // test method description
        final String description;

        // null if parsing is expected to fail
        final Long expectedEpochMillis;

        // null if we only care about errorIndex
        final Integer expectedPosIndex;

        // null if we only care about index
        final Integer expectedErrorIndex;

        // null if no exception expected
        final Class<? extends Throwable> expectedException;

        TestCase(String source, ParsePosition pos, String expectedDescription, String description, Long expectedEpochMillis, Integer expectedPosIndex, Integer expectedErrorIndex, Class<? extends Throwable> expectedException) {
            this.source = source;
            this.pos = pos;
            this.expectedDescription = expectedDescription;
            this.description = description;
            this.expectedEpochMillis = expectedEpochMillis;
            this.expectedPosIndex = expectedPosIndex;
            this.expectedErrorIndex = expectedErrorIndex;
            this.expectedException = expectedException;
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid cross‑test interference
        safeSdf = new SafeSimpleDateFormat(FORMAT);
        // default instance – tests that need a different format will create their own
        safeSdf = new SafeSimpleDateFormat(DEFAULT_FORMAT);
    }

//     @AfterEach
    void teardownAfterEach() {
        safeSdf = null;
    }

    /**
     * Creates a {@link SimpleDateFormat} that parses in UTC, matching the expectations
     * of the supplied JSON test data (epoch millis are expressed for UTC midnight).
     */
    private static SimpleDateFormat utcFormatter(String pattern) {
        SimpleDateFormat sdf = new SimpleDateFormat(pattern, Locale.US);
        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
        sdf.setLenient(false);
        return sdf;
    }

//     private static Stream<TestCase> validParsingScenarios() {
//         return Stream.of(new TestCase("2023-08-15", new ParsePosition(0), "Date representing 2023-08-15T00:00:00Z (epoch millis 1692057600000), pos index = 10", "Standard parsing with format 'yyyy-MM-dd' starting at index 0", 1692057600000L, 10, -1, null), new TestCase("2023-08-15 extra text", new ParsePosition(0), "Date representing 2023-08-15T00:00:00Z (epoch millis 1692057600000), pos index = 10", "Parsing a string that contains a valid date prefix followed by extra characters", 1692057600000L, 10, -1, null), new TestCase("   2023-08-15", new ParsePosition(3), "Date representing 2023-08-15T00:00:00Z (epoch millis 1692057600000), pos index = 13", "ParsePosition starts after leading spaces; parsing should succeed", 1692057600000L, 13, -1, null));
//     }

//     private static Stream<TestCase> invalidParsingScenarios() {
//         return Stream.of(new TestCase("2023-13-01", new ParsePosition(0), "null (parse fails), ParsePosition.errorIndex = 5", "Month value 13 is out of range", null, null, 5, null), new TestCase("2023-02-30", new ParsePosition(0), "null (parse fails), ParsePosition.errorIndex = 8", "Day value 30 does not exist in February 2023", null, null, 8, null), new TestCase("abcd-ef-gh", new ParsePosition(0), "null (parse fails), ParsePosition.errorIndex = 0", "Completely non‑numeric input", null, null, 0, null));
//     }

//     private static Stream<TestCase> boundaryConditions() {
//         return Stream.of(new TestCase("", new ParsePosition(0), "null (parse fails), ParsePosition.errorIndex = 0", "Empty string cannot be parsed", null, null, 0, null), new TestCase("2023-08-15", new ParsePosition(10), "null (parse fails), ParsePosition.errorIndex = 10", "ParsePosition starts at the end of the string", null, null, 10, null), new TestCase("2023-08-15", new ParsePosition(-1), "null (parse fails), ParsePosition.errorIndex = -1", "Negative index is invalid", null, null, -1, null));
//     }

//     private static Stream<TestCase> partialParsingWithOffsetStart() {
//         return Stream.of(new TestCase("xx2023-08-15", new ParsePosition(2), "Date representing 2023-08-15T00:00:00Z (epoch millis 1692057600000), ParsePosition.index = 12", "ParsePosition starts at the exact beginning of a valid date substring", 1692057600000L, 12, -1, null), new TestCase("abc2023-08-15xyz", new ParsePosition(3), "Date representing 2023-08-15T00:00:00Z (epoch millis 1692057600000), ParsePosition.index = 13", "Date begins after a three‑character prefix", 1692057600000L, 13, -1, null));
//     }

//     private static Stream<TestCase> leapYearHandling() {
//         return Stream.of(new TestCase("2020-02-29", new ParsePosition(0), "Date representing 2020-02-29T00:00:00Z (epoch millis 1582934400000), ParsePosition.index = 10", "Valid leap‑day date", 1582934400000L, 10, -1, null), new TestCase("2019-02-29", new ParsePosition(0), "null (parse fails), ParsePosition.errorIndex = 8", "Non‑leap year February 29th is invalid", null, null, 8, null));
//     }

    /**
     * Retrieves (or creates) a {@code SimpleDateFormat} for the current thread
     * and the pattern supplied at construction.
     *
     * @return a configured {@code SimpleDateFormat}
     */
    private SimpleDateFormat getFormatter() {
        Map<String, SimpleDateFormat> map = _cache.get();
        return map.computeIfAbsent(_format, p -> {
            SimpleDateFormat sdf = new SimpleDateFormat(p, Locale.US);
            sdf.setLenient(false);
            sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
            return sdf;
        });
    }

    /**
     * Parses the supplied text according to the pattern.
     *
     * @param source the text to parse; must not be {@code null}
     * @param pos    the {@code ParsePosition} indicating the start index;
     *               must not be {@code null}
     * @return the parsed {@code Date} or {@code null} if parsing fails
     * @throws NullPointerException if {@code source} or {@code pos} is {@code null}
     */
    public Date parse(String source, ParsePosition pos) {
        if (source == null)
            throw new NullPointerException("source must not be null");
        if (pos == null)
            throw new NullPointerException("ParsePosition must not be null");
        int start = pos.getIndex();
        // Guard against illegal start indexes – SimpleDateFormat would throw
        // StringIndexOutOfBoundsException for negative values.
        if (start < 0 || start > source.length()) {
            pos.setErrorIndex(start);
            return null;
        }
        // Delegate to the cached SimpleDateFormat.  It will update the
        // ParsePosition (index on success, errorIndex on failure) as required.
        SimpleDateFormat sdf = getFormatter();
        return sdf.parse(source, pos);
    }

    /**
     * Formats the given {@code Date} into the supplied {@code StringBuffer}.
     *
     * @param date          the date to format
     * @param toAppendTo    the buffer to append to
     * @param fieldPosition the field position (ignored by this implementation)
     * @return the buffer with the formatted date appended
     */
    public StringBuffer format(Date date, StringBuffer toAppendTo, FieldPosition fieldPosition) {
        SimpleDateFormat sdf = getFormatter();
        return sdf.format(date, toAppendTo, fieldPosition);
    }

//     @Test
//     void parse_ValidDateString_ReturnsCorrectDate() throws Exception {
//         // given
//         String source = "2023-08-15";
//         ParsePosition pos = new ParsePosition(0);
//         // when
//         Date result = safeSdf.parse(source, pos);
//         // then
//         assertNotNull(result, "Resulting date should not be null for a valid input");
//         assertEquals(0, pos.getIndex(), "ParsePosition index should be at the start of the string before parsing");
//         // The parse method should advance the index to the end of the parsed text
//         assertEquals(source.length(), pos.getIndex(), "ParsePosition index should be advanced to the end of the parsed text");
//         // Verify the parsed date matches what a plain SimpleDateFormat would produce
//         SimpleDateFormat reference = new SimpleDateFormat(FORMAT);
//         Date expected = reference.parse(source);
//         assertEquals(expected, result, "Parsed date should match SimpleDateFormat's result");
//     }

//     @Test
//     void parse_InvalidDateString_ReturnsNullAndSetsErrorIndex() {
//         // given
//         String source = "not-a-date";
//         ParsePosition pos = new ParsePosition(0);
//         // when
//         Date result = safeSdf.parse(source, pos);
//         // then
//         assertNull(result, "Result should be null for an unparsable string");
//         // The error index should be set to the index where parsing failed (0 in this case)
//         assertEquals(0, pos.getErrorIndex(), "ParsePosition error index should be set when parsing fails");
//         // The normal index should remain unchanged
//         assertEquals(0, pos.getIndex(), "ParsePosition index should remain unchanged on failure");
//     }

//     @Test
//     void parse_PartialMatch_StopsAtFirstInvalidCharacter() {
//         // given
//         // valid date prefix followed by garbage
//         String source = "2023-08-15XYZ";
//         ParsePosition pos = new ParsePosition(0);
//         // when
//         Date result = safeSdf.parse(source, pos);
//         // then
//         assertNotNull(result, "Result should not be null when the leading part matches the format");
//         // The index should be positioned after the successfully parsed portion
//         assertEquals(10, pos.getIndex(), "ParsePosition index should point just after the parsed date part");
//         // No error index should be set because a partial parse succeeded
//         assertEquals(-1, pos.getErrorIndex(), "Error index should remain -1 when parsing succeeds partially");
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("validParsingScenarios")
//     void parse_ValidScenarios(TestCase tc) throws Exception {
//         // given
//         SafeSimpleDateFormat fmt = new SafeSimpleDateFormat(DEFAULT_FORMAT);
//         ParsePosition pos = tc.pos;
//         // when
//         Date result = fmt.parse(tc.source, pos);
//         // then
//         assertNotNull(result, "Result should not be null for a valid parse");
//         assertEquals(tc.expectedPosIndex.intValue(), pos.getIndex(), "ParsePosition index should be advanced to the end of the parsed segment");
//         assertEquals(-1, pos.getErrorIndex(), "Error index must stay at -1 when parsing succeeds");
//         // verify epoch millis against UTC SimpleDateFormat
//         SimpleDateFormat ref = utcFormatter(DEFAULT_FORMAT);
//         Date expected = ref.parse(tc.source.substring(tc.pos.getIndex() - tc.expectedPosIndex, tc.pos.getIndex()));
//         assertEquals(tc.expectedEpochMillis.longValue(), result.getTime(), "Parsed epoch millis should match expected UTC value");
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("invalidParsingScenarios")
//     void parse_InvalidScenarios(TestCase tc) {
//         // given
//         SafeSimpleDateFormat fmt = new SafeSimpleDateFormat(DEFAULT_FORMAT);
//         ParsePosition pos = tc.pos;
//         // when
//         Date result = fmt.parse(tc.source, pos);
//         // then
//         assertNull(result, "Parsing should fail and return null");
//         assertEquals(tc.expectedErrorIndex.intValue(), pos.getErrorIndex(), "Error index should point to the position where parsing failed");
//         // index must remain unchanged
//         assertEquals(tc.pos.getIndex(), pos.getIndex(), "ParsePosition index must stay unchanged on failure");
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("boundaryConditions")
//     void parse_BoundaryConditions(TestCase tc) {
//         SafeSimpleDateFormat fmt = new SafeSimpleDateFormat(DEFAULT_FORMAT);
//         ParsePosition pos = tc.pos;
//         Date result = fmt.parse(tc.source, pos);
//         assertNull(result, "Parsing should fail for boundary conditions");
//         assertEquals(tc.expectedErrorIndex.intValue(), pos.getErrorIndex(), "Error index should reflect the failure position");
//         assertEquals(tc.pos.getIndex(), pos.getIndex(), "ParsePosition index must stay unchanged on failure");
//     }

//     @Test
//     void parse_NullSource_ThrowsNPE() {
//         SafeSimpleDateFormat fmt = new SafeSimpleDateFormat(DEFAULT_FORMAT);
//         ParsePosition pos = new ParsePosition(0);
//         assertThrows(NullPointerException.class, () -> fmt.parse(null, pos), "Passing a null source string should throw NullPointerException");
//     }

//     @Test
//     void parse_NullParsePosition_ThrowsNPE() {
//         SafeSimpleDateFormat fmt = new SafeSimpleDateFormat(DEFAULT_FORMAT);
//         assertThrows(NullPointerException.class, () -> fmt.parse("2023-08-15", null), "Passing a null ParsePosition should throw NullPointerException");
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("partialParsingWithOffsetStart")
//     void parse_PartialWithOffset(TestCase tc) {
//         SafeSimpleDateFormat fmt = new SafeSimpleDateFormat(DEFAULT_FORMAT);
//         ParsePosition pos = tc.pos;
//         Date result = fmt.parse(tc.source, pos);
//         assertNotNull(result, "Partial parse should succeed");
//         assertEquals(tc.expectedPosIndex.intValue(), pos.getIndex(), "ParsePosition index should be advanced relative to the start offset");
//         assertEquals(-1, pos.getErrorIndex(), "Error index must stay -1 on successful partial parse");
//         assertEquals(tc.expectedEpochMillis.longValue(), result.getTime(), "Parsed epoch millis must match expected UTC value");
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("leapYearHandling")
//     void parse_LeapYearScenarios(TestCase tc) {
//         SafeSimpleDateFormat fmt = new SafeSimpleDateFormat(DEFAULT_FORMAT);
//         ParsePosition pos = tc.pos;
//         Date result = fmt.parse(tc.source, pos);
//         if (tc.expectedEpochMillis != null) {
//             assertNotNull(result, "Leap‑year date should parse successfully");
//             assertEquals(tc.expectedPosIndex.intValue(), pos.getIndex(), "ParsePosition index should be at the end of the parsed date");
//             assertEquals(-1, pos.getErrorIndex(), "Error index must stay -1 on success");
//             assertEquals(tc.expectedEpochMillis.longValue(), result.getTime(), "Parsed epoch millis must match expected UTC value");
//         } else {
//             assertNull(result, "Invalid leap‑year date should fail");
//             assertEquals(tc.expectedErrorIndex.intValue(), pos.getErrorIndex(), "Error index should point to the failure position");
//             assertEquals(tc.pos.getIndex(), pos.getIndex(), "ParsePosition index must stay unchanged on failure");
//         }
//     }

//     @Test
//     void parse_NullFormatString_ConstructionThrowsNPE() {
//         // The constructor itself should throw NPE when the format argument is null.
//         assertThrows(NullPointerException.class, () -> new SafeSimpleDateFormat(null), "Instantiating SafeSimpleDateFormat with a null format must throw NPE");
//     }

//     @Test
//     void parse_NullFormatAndNullSource_ThrowsNPE() {
//         // Even if we somehow manage to construct the object (e.g., via reflection),
//         // calling parse with a null source must still result in NPE.
//         SafeSimpleDateFormat fmt = null;
//         try {
//             // Use reflection to bypass the null‑format check for the purpose of this test.
//             java.lang.reflect.Constructor<SafeSimpleDateFormat> ctor = SafeSimpleDateFormat.class.getDeclaredConstructor(String.class);
//             ctor.setAccessible(true);
//             fmt = ctor.newInstance((String) null);
//         } catch (Exception e) {
//             fail("Reflection failed while creating SafeSimpleDateFormat with null format: " + e);
//         }
//         SafeSimpleDateFormat finalFmt = fmt;
//         assertThrows(NullPointerException.class, () -> finalFmt.parse(null, new ParsePosition(0)), "Calling parse with null source on an instance with null format should throw NPE");
//     }
}