package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Date;
import java.text.SimpleDateFormat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.text.ParseException;
import java.util.Calendar;
import java.util.TimeZone;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SafeSimpleDateFormat_set2DigitYearStart_Test {

    /**
     * The format string used for the SafeSimpleDateFormat instance under test.
     */
    private static final String FORMAT = "yyyy-MM-dd";

    /**
     * Instance of the class under test.
     */
    private SafeSimpleDateFormat safeSdf;

    /**
     * Mocked SimpleDateFormat that will be returned by the static factory method.
     */
    private SimpleDateFormat mockedSimpleDateFormat;

    /**
     * Mocked static context for {@code SafeSimpleDateFormat.getDateFormat(String)}.
     */
    private MockedStatic<SafeSimpleDateFormat> mockedStatic;

    @BeforeEach
    void setupBeforeEach() {
        // Create a mock SimpleDateFormat that will receive the delegated call.
        mockedSimpleDateFormat = mock(SimpleDateFormat.class);
        // Mock the static factory method so that every call to
        // SafeSimpleDateFormat.getDateFormat(String) returns our mock.
        mockedStatic = Mockito.mockStatic(SafeSimpleDateFormat.class);
        mockedStatic.when(() -> SafeSimpleDateFormat.getDateFormat(anyString())).thenReturn(mockedSimpleDateFormat);
        // Construct the SafeSimpleDateFormat instance.
        // The constructor itself calls getDateFormat, which will now return the mock.
        safeSdf = new SafeSimpleDateFormat(FORMAT);
    }

    @AfterEach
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
    private static Stream<Arguments> provideTwoDigitYearScenarios() {
        // Helper to build a Date in UTC to avoid timezone‑related flakiness.
        Calendar utc = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        utc.setLenient(false);
        // Scenario 1 – start date 2000‑01‑01, parse "99-12-31" → 1999‑12‑31
        utc.clear();
        utc.set(2000, Calendar.JANUARY, 1, 0, 0, 0);
        Date start2000 = utc.getTime();
        utc.clear();
        utc.set(1999, Calendar.DECEMBER, 31, 0, 0, 0);
        Date expected1999 = utc.getTime();
        // Scenario 2 – start date epoch (1970‑01‑01), parse "70-01-01" → 1970‑01‑01
        utc.clear();
        utc.set(1970, Calendar.JANUARY, 1, 0, 0, 0);
        Date start1970 = utc.getTime();
        utc.clear();
        utc.set(1970, Calendar.JANUARY, 1, 0, 0, 0);
        Date expected1970 = utc.getTime();
        return Stream.of(Arguments.of("Two‑digit year 99 with start date 2000‑01‑01 should map to 1999‑12‑31", "yy-MM-dd", start2000, "99-12-31", expected1999), Arguments.of("Two‑digit year 70 with start date 1970‑01‑01 should map to 1970‑01‑01", "yy-MM-dd", start1970, "70-01-01", expected1970));
    }

    @Test
    void set2DigitYearStart_delegatesToUnderlyingSimpleDateFormat() {
        // GIVEN
        // Epoch – a deterministic value.
        Date startDate = new Date(0L);
        // WHEN
        safeSdf.set2DigitYearStart(startDate);
        // THEN
        // Verify that the underlying SimpleDateFormat received the exact same Date instance.
        verify(mockedSimpleDateFormat, times(1)).set2DigitYearStart(startDate);
    }

    @Test
    void set2DigitYearStart_withNullDate_delegatesNullArgument() {
        // GIVEN
        Date nullDate = null;
        // WHEN
        safeSdf.set2DigitYearStart(nullDate);
        // THEN
        // SimpleDateFormat#set2DigitYearStart accepts null (it will be stored as null),
        // so we simply verify the delegation.
        verify(mockedSimpleDateFormat, times(1)).set2DigitYearStart(nullDate);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideTwoDigitYearScenarios")
    void set2DigitYearStart_parsesTwoDigitYearCorrectly(String description, String formatString, Date startDate, String input, Date expected) throws ParseException {
        // -----------------------------------------------------------------
        // The @BeforeEach method installs a static mock for
        // SafeSimpleDateFormat.getDateFormat(...). For these parsing tests we
        // need the *real* SimpleDateFormat implementation, therefore we close
        // the mock and set it to null so that the @AfterEach cleanup does not
        // attempt to close it again.
        // -----------------------------------------------------------------
        mockedStatic.close();
        // prevent double‑close in @AfterEach
        mockedStatic = null;
        // Create a real SafeSimpleDateFormat that will use the actual factory.
        safeSdf = new SafeSimpleDateFormat(formatString);
        // Apply the two‑digit‑year start date.
        safeSdf.set2DigitYearStart(startDate);
        // Parse the input string using the SafeSimpleDateFormat instance.
        Date actual = safeSdf.parse(input);
        // Verify that the parsed date matches the expected instant (millis since epoch).
        assertEquals(expected.getTime(), actual.getTime(), () -> "Parsed date does not match expected value for input '" + input + "'");
    }
}
