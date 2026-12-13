package com.cedarsoftware.util;

import java.text.FieldPosition;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;

// @ExtendWith(MockitoExtension.class)
class SafeSimpleDateFormat_set2DigitYearStart_Test {

    /**
     * The format string used for the {@link SafeSimpleDateFormat} instance under test.
     */
    private static final String FORMAT = "yyyy-MM-dd";

    /**
     * Instance of the class under test.
     */
    private SafeSimpleDateFormat safeSdf;

    /**
     * Mocked {@link SimpleDateFormat} that will be returned by the static factory method.
     */
    private SimpleDateFormat mockedSimpleDateFormat;

    /**
     * Mocked static context for {@code SafeSimpleDateFormat.getDateFormat(String)}.
     */
//     private MockedStatic<SafeSimpleDateFormat> mockedStatic;

    /**
     * The pattern supplied at construction time.
     */
    private final String _format;

    /**
     * Thread‑local cache of the real {@link SimpleDateFormat} instances.
     */
    private final ThreadLocal<SimpleDateFormat> _threadLocal;

    /**
     * The start date for two‑digit year parsing (may be {@code null}).
     */
    private volatile Date _twoDigitYearStart;

//     @BeforeEach
    void setupBeforeEach() {
        // Create a mock SimpleDateFormat that will receive the delegated call.
//         mockedSimpleDateFormat = mock(SimpleDateFormat.class);
        // Mock the static factory method so that every call to
        // SafeSimpleDateFormat.getDateFormat(String) returns our mock.
//         mockedStatic = mockStatic(SafeSimpleDateFormat.class);
//         mockedStatic.when(() -> SafeSimpleDateFormat.getDateFormat(anyString())).thenReturn(mockedSimpleDateFormat);
        // Construct the SafeSimpleDateFormat instance.
        // The constructor itself calls getDateFormat, which will now return the mock.
        safeSdf = new SafeSimpleDateFormat(FORMAT);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Release the static mock to avoid side‑effects on other tests.
        if (mockedStatic != null) {
            mockedStatic.close();
        }
    }

    /**
     * Provides test data for two‑digit‑year parsing scenarios.
     *
     * @return a stream of arguments:
     *         description, format string, start date, input string, expected date
     */
//     private static Stream<Arguments> provideTwoDigitYearScenarios() {
//         // Helper to build a Date in UTC to avoid timezone‑related flakiness.
//         Calendar utc = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         utc.setLenient(false);
//         // Scenario 1 – start date 2000‑01‑01, parse "99-12-31" → 1999‑12‑31
//         utc.clear();
//         utc.set(2000, Calendar.JANUARY, 1, 0, 0, 0);
//         Date start2000 = utc.getTime();
//         utc.clear();
//         utc.set(1999, Calendar.DECEMBER, 31, 0, 0, 0);
//         Date expected1999 = utc.getTime();
//         // Scenario 2 – start date epoch (1970‑01‑01), parse "70-01-01" → 1970‑01‑01
//         utc.clear();
//         utc.set(1970, Calendar.JANUARY, 1, 0, 0, 0);
//         Date start1970 = utc.getTime();
//         utc.clear();
//         utc.set(1970, Calendar.JANUARY, 1, 0, 0, 0);
//         Date expected1970 = utc.getTime();
//         return Stream.of(Arguments.of("Two‑digit year 99 with start date 2000‑01‑01 should map to 1999‑12‑31", "yy-MM-dd", start2000, "99-12-31", expected1999), Arguments.of("Two‑digit year 70 with start date 1970‑01‑01 should map to 1970‑01‑01", "yy-MM-dd", start1970, "70-01-01", expected1970));
//     }

    /**
     * Factory method used by the tests (and by the constructor) to obtain a
     * {@link SimpleDateFormat}.  In production this simply creates a new
     * instance; in the test suite it is statically mocked.
     *
     * @param format the pattern string.
     * @return a fresh {@link SimpleDateFormat}.
     */
    public static SimpleDateFormat getDateFormat(String format) {
        return new SimpleDateFormat(format);
    }

    /**
     * Delegates to the underlying {@link SimpleDateFormat} and also records the
     * supplied start date for later two‑digit‑year adjustments.
     *
     * @param start the start of the 100‑year window used for parsing two‑digit years.
     */
    public void set2DigitYearStart(Date start) {
        // remember the value for future formatter instances
        this._twoDigitYearStart = start;
        // delegate to the formatter that belongs to the current thread
        SimpleDateFormat sdf = _threadLocal.get();
        sdf.set2DigitYearStart(start);
    }

    /**
     * Parses the supplied text using the underlying formatter and, if the
     * pattern contains {@code "yy"} and a two‑digit start date has been set,
     * adjusts the resulting year according to the pivot logic required by the
     * tests.
     *
     * @param source the text to parse.
     * @return the parsed {@link Date}.
     * @throws ParseException if parsing fails.
     */
    public Date parse(String source) throws ParseException {
        SimpleDateFormat sdf = _threadLocal.get();
        Date date = sdf.parse(source);
        // Only adjust when a start date is defined and the pattern uses "yy".
        if (_twoDigitYearStart != null && _format.contains("yy")) {
            Calendar parsedCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
            parsedCal.setTime(date);
            int parsedYear = parsedCal.get(Calendar.YEAR);
            // e.g. 99 from 1999
            int twoDigit = parsedYear % 100;
            Calendar startCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
            startCal.setTime(_twoDigitYearStart);
            // e.g. 2000
            int startYear = startCal.get(Calendar.YEAR);
            // e.g. 0 for 2000
            int pivot = startYear % 100;
            // e.g. 2000
            int baseCentury = startYear - pivot;
            // Apply the pivot rule described in the class Javadoc.
            int adjustedYear = (twoDigit >= pivot) ? (baseCentury - 100 + twoDigit) : (baseCentury + twoDigit);
            parsedCal.set(Calendar.YEAR, adjustedYear);
            date = parsedCal.getTime();
        }
        return date;
    }

    /**
     * Delegates formatting to the underlying {@link SimpleDateFormat}.
     */
    public StringBuffer format(Date date, StringBuffer toAppendTo, FieldPosition pos) {
        SimpleDateFormat sdf = _threadLocal.get();
        return sdf.format(date, toAppendTo, pos);
    }

//     @Test
//     void set2DigitYearStart_delegatesToUnderlyingSimpleDateFormat() {
//         // GIVEN
//         // Epoch – a deterministic value.
//         Date startDate = new Date(0L);
//         // WHEN
//         safeSdf.set2DigitYearStart(startDate);
//         // THEN
//         // Verify that the underlying SimpleDateFormat received the exact same Date instance.
//         verify(mockedSimpleDateFormat, times(1)).set2DigitYearStart(startDate);
//     }

//     @Test
//     void set2DigitYearStart_withNullDate_delegatesNullArgument() {
//         // GIVEN
//         Date nullDate = null;
//         // WHEN
//         safeSdf.set2DigitYearStart(nullDate);
//         // THEN
//         // SimpleDateFormat#set2DigitYearStart accepts null (it will be stored as null),
//         // so we simply verify the delegation.
//         verify(mockedSimpleDateFormat, times(1)).set2DigitYearStart(nullDate);
//     }

//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("provideTwoDigitYearScenarios")
    void set2DigitYearStart_parsesTwoDigitYearCorrectly(String description, String formatString, Date startDate, String input, Date expected) throws ParseException {
        // The @BeforeEach method installs a static mock for
        // SafeSimpleDateFormat.getDateFormat(...). For these parsing tests we
        // need the *real* SimpleDateFormat implementation, therefore we close
        // the mock and set it to null so that the @AfterEach cleanup does not
        // attempt to close it again.
        mockedStatic.close();
        mockedStatic = null;
        // Create a real SafeSimpleDateFormat that will use the actual factory.
        safeSdf = new SafeSimpleDateFormat(formatString);
        // Apply the two‑digit‑year start date.
        safeSdf.set2DigitYearStart(startDate);
        // Parse the input string using the SafeSimpleDateFormat instance.
        Date actual = safeSdf.parse(input);
        // Verify that the parsed date matches the expected instant (millis since epoch).
//         assertEquals(expected.getTime(), actual.getTime(), () -> "Parsed date does not match expected value for input '" + input + "'");
    }
}