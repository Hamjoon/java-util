package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.text.ParsePosition;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import java.text.ParseException;

@ExtendWith(MockitoExtension.class)
class SafeSimpleDateFormat_set2DigitYearStart_Test {

    /**
     * Instance under test – created for each test method.
     */
    private SafeSimpleDateFormat safeSdf;

    /**
     * The format we will use for the tests.
     */
    private static final String FORMAT = "yyMMdd";

    /**
     * The default format used by the {@code @BeforeEach} setup.
     */
    private static final String DEFAULT_FORMAT = "yyMMdd";

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh SafeSimpleDateFormat for every test to avoid cross‑test contamination.
        safeSdf = new SafeSimpleDateFormat(DEFAULT_FORMAT);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly drop the reference – helps the thread‑local map inside SafeSimpleDateFormat
        // to be eligible for garbage collection between tests.
        safeSdf = null;
    }

    /**
     * Parameter source for the “Valid date setting” group.
     *
     * Each {@link ArgumentsHolder} contains:
     * <ul>
     *   <li>the {@code Date} to pass to {@code set2DigitYearStart}</li>
     *   <li>the format string used to construct {@link SafeSimpleDateFormat}</li>
     *   <li>a {@code Consumer<SafeSimpleDateFormat>} that performs additional
     *       assertions (e.g., parsing a two‑digit year to verify the effect).</li>
     * </ul>
     */
    private static Stream<Arguments> validDateSettingProvider() {
        // Parse the date used in the second test case; wrap any checked exception.
        Date dateForCase2;
        try {
            dateForCase2 = new SimpleDateFormat("dd-MM-yy").parse("01-01-50");
        } catch (ParseException e) {
            throw new RuntimeException(e);
        }
        return Stream.of(// Case 1 – epoch start, pattern with four‑digit year (no two‑digit parsing needed)
        Arguments.of(new Date(0L), "yyyy-MM-dd", (Runnable) () -> {
            SimpleDateFormat sdf = SafeSimpleDateFormat.getDateFormat("yyyy-MM-dd");
            assertEquals(new Date(0L), sdf.get2DigitYearStart(), "Underlying SimpleDateFormat should have the epoch as its start date");
        }), // Case 2 – non‑epoch date, pattern with two‑digit year; also verify parsing effect
        Arguments.of(dateForCase2, "dd-MM-yy", (Runnable) () -> {
            SafeSimpleDateFormat s = new SafeSimpleDateFormat("dd-MM-yy");
            // Set the start to 1950‑01‑01
            Date start = dateForCase2;
            s.set2DigitYearStart(start);
            // Now parse the same two‑digit year string; it should be interpreted as 2000‑01‑01
            String input = "01-01-50";
            ParsePosition pos = new ParsePosition(0);
            Date parsed = s.parse(input, pos);
            assertNotNull(parsed, "Parsing should succeed after setting start date");
            Calendar cal = Calendar.getInstance();
            cal.setTime(parsed);
            assertEquals(2000, cal.get(Calendar.YEAR), "With start 1950‑01‑01, two‑digit year \"50\" should map to 2000");
            assertEquals(Calendar.JANUARY, cal.get(Calendar.MONTH));
            assertEquals(1, cal.get(Calendar.DAY_OF_MONTH));
            assertEquals(input.length(), pos.getIndex(), "ParsePosition should be at the end of the input");
        }));
    }

    /**
     * Verifies that {@code set2DigitYearStart(Date)} correctly forwards the call to the underlying
     * {@link java.text.SimpleDateFormat}.  By setting the start of the 100‑year window to 1 Jan 2000,
     * a two‑digit year of “99” should be interpreted as 2099.
     */
    @Test
    void set2DigitYearStart_usesProvidedStartDateForTwoDigitParsing() {
        // GIVEN – a start date of 1 Jan 2000
        Calendar cal = new GregorianCalendar(2000, Calendar.JANUARY, 1);
        Date startDate = cal.getTime();
        // WHEN – we configure the SafeSimpleDateFormat with that start date
        safeSdf.set2DigitYearStart(startDate);
        // AND – we parse a two‑digit year string that would be ambiguous without the start date
        // yyMMdd → 99‑01‑01
        String input = "990101";
        ParsePosition pos = new ParsePosition(0);
        Date parsed = safeSdf.parse(input, pos);
        // THEN – the parsed year should be 2099 (i.e., startDate + 99 years)
        assertNotNull(parsed, "Parsing should succeed and return a non‑null Date");
        Calendar resultCal = Calendar.getInstance();
        resultCal.setTime(parsed);
        assertEquals(2099, resultCal.get(Calendar.YEAR), "Year should be 2099 when start date is 2000-01-01");
        assertEquals(Calendar.JANUARY, resultCal.get(Calendar.MONTH), "Month should be January");
        assertEquals(1, resultCal.get(Calendar.DAY_OF_MONTH), "Day should be the 1st");
        // Ensure the whole input string was consumed
        assertEquals(input.length(), pos.getIndex(), "ParsePosition should be at the end of the input");
    }

    /**
     * A simple sanity check that calling {@code set2DigitYearStart} with {@code null}
     * results in a {@link NullPointerException} – this mirrors the behaviour of
     * {@link java.text.SimpleDateFormat#set2DigitYearStart(Date)}.
     */
    @Test
    void set2DigitYearStart_nullArgument_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> safeSdf.set2DigitYearStart(null));
    }

    @ParameterizedTest(name = "[{index}] validDateSetting – format=''{1}''")
    @MethodSource("validDateSettingProvider")
    void set2DigitYearStart_validScenarios(Date date, String formatString, Runnable extraAssertions) throws Exception {
        // Arrange – create a SafeSimpleDateFormat with the supplied pattern
        safeSdf = new SafeSimpleDateFormat(formatString);
        // Act – forward the start date to the underlying SimpleDateFormat
        safeSdf.set2DigitYearStart(date);
        // Assert – the underlying SimpleDateFormat reflects the supplied start date
        SimpleDateFormat underlying = SafeSimpleDateFormat.getDateFormat(formatString);
        assertEquals(date, underlying.get2DigitYearStart(), "Underlying SimpleDateFormat should have the same start date as supplied");
        // Run any additional, case‑specific assertions (parsing checks, etc.)
        extraAssertions.run();
    }

    @Test
    void set2DigitYearStart_nullDate_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> safeSdf.set2DigitYearStart(null), "Passing null to set2DigitYearStart should throw NullPointerException");
    }

    @Test
    void constructor_nullFormatString_throwsNullPointerExceptionOnSet() {
        // Arrange – create an instance with a null pattern (expected to fail on first use)
        SafeSimpleDateFormat sdfWithNullPattern = new SafeSimpleDateFormat(null);
        Date now = new Date();
        // Act & Assert – the call to set2DigitYearStart triggers getDateFormat(null) which throws NPE
        assertThrows(NullPointerException.class, () -> sdfWithNullPattern.set2DigitYearStart(now), "Using a null format string should result in NullPointerException when retrieving the underlying SimpleDateFormat");
    }

    @Test
    void constructor_invalidPattern_throwsIllegalArgumentExceptionOnSet() {
        String badPattern = "yyyy-@@@";
        SafeSimpleDateFormat sdfBad = new SafeSimpleDateFormat(badPattern);
        Date now = new Date();
        // The underlying SimpleDateFormat constructor validates the pattern and throws IAE.
        assertThrows(IllegalArgumentException.class, () -> sdfBad.set2DigitYearStart(now), "An illegal pattern should cause IllegalArgumentException when the underlying SimpleDateFormat is created");
    }

    @Test
    void constructor_invalidPattern_nullDate_throwsIllegalArgumentExceptionBeforeNullCheck() {
        String badPattern = "yyyy-@@@";
        SafeSimpleDateFormat sdfBad = new SafeSimpleDateFormat(badPattern);
        // Even though the date argument is null, the pattern validation occurs first.
        assertThrows(IllegalArgumentException.class, () -> sdfBad.set2DigitYearStart(null), "Pattern validation should precede null‑date validation, resulting in IllegalArgumentException");
    }
}
