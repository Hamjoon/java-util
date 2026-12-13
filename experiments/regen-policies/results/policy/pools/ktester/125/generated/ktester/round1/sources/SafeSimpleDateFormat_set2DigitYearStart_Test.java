package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.text.SimpleDateFormat;
import java.util.Date;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import java.text.ParseException;
import java.util.Calendar;
import java.util.TimeZone;

@ExtendWith(MockitoExtension.class)
class SafeSimpleDateFormat_set2DigitYearStart_Test {

    /**
     * Instance under test
     */
    private SafeSimpleDateFormat safeSimpleDateFormat;

    /**
     * Mocked SimpleDateFormat that will be returned by the static factory
     */
    private SimpleDateFormat mockedDelegate;

    /**
     * Mocked static context for SafeSimpleDateFormat.getDateFormat(String)
     */
    private MockedStatic<SafeSimpleDateFormat> mockedStatic;

    @BeforeEach
    void setupBeforeEach() {
        // Create a mock SimpleDateFormat that will receive the delegated call
        mockedDelegate = mock(SimpleDateFormat.class);
        // Mock the static method getDateFormat(String) so that it returns our mock
        mockedStatic = Mockito.mockStatic(SafeSimpleDateFormat.class);
        mockedStatic.when(() -> SafeSimpleDateFormat.getDateFormat(anyString())).thenReturn(mockedDelegate);
        // Construct the SafeSimpleDateFormat instance – the constructor will call
        // the mocked static method, receiving the mockedDelegate.
        safeSimpleDateFormat = new SafeSimpleDateFormat("yyyy-MM-dd");
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the static mock to avoid side‑effects on other tests
        if (mockedStatic != null) {
            mockedStatic.close();
        }
    }

    @Test
    void set2DigitYearStart_delegatesToUnderlyingSimpleDateFormat() {
        // GIVEN
        // epoch start
        Date startDate = new Date(0L);
        // WHEN
        safeSimpleDateFormat.set2DigitYearStart(startDate);
        // THEN
        verify(mockedDelegate, times(1)).set2DigitYearStart(startDate);
    }

    @Test
    void set2DigitYearStart_withNullDate_throwsNullPointerException() {
        // GIVEN
        Date nullDate = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> safeSimpleDateFormat.set2DigitYearStart(nullDate));
        // Verify that the delegate was called with null (SimpleDateFormat throws NPE)
        verify(mockedDelegate, times(1)).set2DigitYearStart(nullDate);
    }

    @Test
    @DisplayName("set2DigitYearStart with null Date throws IllegalArgumentException")
    void set2DigitYearStart_withNullDate_throwsIllegalArgumentException() {
        // GIVEN
        doThrow(new IllegalArgumentException("date cannot be null")).when(mockedDelegate).set2DigitYearStart(null);
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> safeSimpleDateFormat.set2DigitYearStart(null));
        assertEquals("date cannot be null", ex.getMessage());
        // Verify that the delegate was indeed invoked with null
        verify(mockedDelegate, times(1)).set2DigitYearStart(null);
    }

    @Test
    @DisplayName("Normal case – two‑digit year respects the configured start date")
    void set2DigitYearStart_normalCase_parsesTwoDigitYearCorrectly() throws ParseException {
        // This test uses the real SimpleDateFormat implementation, therefore we
        // close the static mock that would otherwise intercept getDateFormat().
        mockedStatic.close();
        // Pattern that uses a two‑digit year
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yy-MM-dd");
        // Set the two‑digit year start to 1950‑01‑01
        Calendar startCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        startCal.clear();
        startCal.set(1950, Calendar.JANUARY, 1);
        Date startDate = startCal.getTime();
        sdf.set2DigitYearStart(startDate);
        // Parse a date with a two‑digit year "49" – it should be interpreted as 1999
        Date parsed = sdf.parse("49-01-01");
        Calendar resultCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        resultCal.setTime(parsed);
        assertEquals(1999, resultCal.get(Calendar.YEAR), "Year should be 1999");
        assertEquals(Calendar.JANUARY, resultCal.get(Calendar.MONTH), "Month should be January");
        assertEquals(1, resultCal.get(Calendar.DAY_OF_MONTH), "Day should be 1");
    }

    @Test
    @DisplayName("Null format string leads to NullPointerException when delegating")
    void set2DigitYearStart_nullFormat_throwsNullPointerException() {
        // Close the default static mock – we want the real behaviour for a null format.
        mockedStatic.close();
        // Construct SafeSimpleDateFormat with a null format string.
        SafeSimpleDateFormat sdfWithNullFormat = new SafeSimpleDateFormat(null);
        // The delegate returned by getDateFormat(null) will be null, so invoking
        // set2DigitYearStart on it should cause a NullPointerException.
        Date anyDate = new Date();
        assertThrows(NullPointerException.class, () -> sdfWithNullFormat.set2DigitYearStart(anyDate));
    }

    @Test
    @DisplayName("Invalid pattern causes IllegalArgumentException from the delegate")
    void set2DigitYearStart_invalidPattern_throwsIllegalArgumentException() {
        // Re‑configure the static mock for the specific invalid pattern.
        // close previous mock
        mockedStatic.close();
        mockedStatic = Mockito.mockStatic(SafeSimpleDateFormat.class);
        mockedStatic.when(() -> SafeSimpleDateFormat.getDateFormat("yyyy-??-dd")).thenThrow(new IllegalArgumentException("Invalid pattern"));
        // Instance with the invalid pattern – construction itself does not throw
        SafeSimpleDateFormat sdfInvalid = new SafeSimpleDateFormat("yyyy-??-dd");
        // When set2DigitYearStart is called, the static factory will throw
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> sdfInvalid.set2DigitYearStart(new Date()));
        assertTrue(ex.getMessage().contains("Invalid pattern"));
    }
}
