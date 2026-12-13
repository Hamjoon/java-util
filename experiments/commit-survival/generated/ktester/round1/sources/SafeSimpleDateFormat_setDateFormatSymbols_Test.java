package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.text.DateFormatSymbols;
import java.text.SimpleDateFormat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;

@ExtendWith(MockitoExtension.class)
class SafeSimpleDateFormat_setDateFormatSymbols_Test {

    private static final String FORMAT = "yyyy/MM/dd";

    private SafeSimpleDateFormat safeSimpleDateFormat;

    private SimpleDateFormat mockedSimpleDateFormat;

    private MockedStatic<SafeSimpleDateFormat> safeSimpleDateFormatStaticMock;

    @BeforeEach
    void setupBeforeEach() {
        // Mock the static method getDateFormat(String) to return a mock SimpleDateFormat.
        // Most tests (delegation / null‑argument) rely on this mock.
        mockedSimpleDateFormat = mock(SimpleDateFormat.class);
        safeSimpleDateFormatStaticMock = mockStatic(SafeSimpleDateFormat.class);
        safeSimpleDateFormatStaticMock.when(() -> SafeSimpleDateFormat.getDateFormat(anyString())).thenReturn(mockedSimpleDateFormat);
        // Instance under test – the constructor will call the mocked static method.
        safeSimpleDateFormat = new SafeSimpleDateFormat(FORMAT);
    }

    @AfterEach
    void teardownAfterEach() {
        // The tests that need the real implementation close the static mock themselves.
        // Closing an already‑closed MockedStatic throws an exception, so we guard against it.
        if (safeSimpleDateFormatStaticMock != null) {
            try {
                safeSimpleDateFormatStaticMock.close();
            } catch (Exception ignored) {
                // ignore – the mock may have been closed earlier by the test itself
            }
        }
    }

    @Test
    @DisplayName("setDateFormatSymbols should delegate to the underlying SimpleDateFormat")
    void testSetDateFormatSymbols_DelegatesToUnderlyingSimpleDateFormat() {
        // given
        DateFormatSymbols symbols = new DateFormatSymbols();
        // when
        safeSimpleDateFormat.setDateFormatSymbols(symbols);
        // then
        verify(mockedSimpleDateFormat, times(1)).setDateFormatSymbols(symbols);
    }

    @Test
    @DisplayName("Custom DateFormatSymbols are used when formatting")
    void testSetDateFormatSymbols_CustomSymbols_AreApplied() {
        // Close the static mock so the real getDateFormat implementation is used.
        safeSimpleDateFormatStaticMock.close();
        // Pattern that prints the full month name.
        String pattern = "MMMM dd, yyyy";
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat(pattern);
        // Create symbols where January is rendered as "Foo".
        DateFormatSymbols customSymbols = new DateFormatSymbols();
        String[] months = customSymbols.getMonths();
        months[0] = "Foo";
        customSymbols.setMonths(months);
        // Apply the custom symbols.
        sdf.setDateFormatSymbols(customSymbols);
        // Known date: 15 January 2023.
        Calendar cal = new GregorianCalendar(2023, Calendar.JANUARY, 15);
        Date date = cal.getTime();
        String result = sdf.format(date);
        assertTrue(result.contains("Foo"), () -> "Formatted date should contain custom month name 'Foo', but was: " + result);
    }

    @Test
    @DisplayName("Calling setDateFormatSymbols with default symbols does not change output")
    void testSetDateFormatSymbols_DefaultSymbols_NoChange() {
        safeSimpleDateFormatStaticMock.close();
        String pattern = "MMMM dd, yyyy";
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat(pattern);
        // Date to format.
        Calendar cal = new GregorianCalendar(2023, Calendar.FEBRUARY, 20);
        Date date = cal.getTime();
        // Output before changing symbols.
        String before = sdf.format(date);
        // Use a freshly created default symbols instance.
        DateFormatSymbols defaultSymbols = new DateFormatSymbols();
        sdf.setDateFormatSymbols(defaultSymbols);
        // Output after the call – should be identical.
        String after = sdf.format(date);
        assertEquals(before, after, () -> "Formatting result should be unchanged when using default symbols");
    }

    @Test
    @DisplayName("setDateFormatSymbols(null) propagates NullPointerException")
    void testSetDateFormatSymbols_NullArgument_ThrowsNPE() {
        // Configure the mock to throw NPE when null is passed.
        doThrow(NullPointerException.class).when(mockedSimpleDateFormat).setDateFormatSymbols(null);
        assertThrows(NullPointerException.class, () -> safeSimpleDateFormat.setDateFormatSymbols(null), "Calling setDateFormatSymbols(null) should throw NullPointerException");
    }

    @Test
    @DisplayName("Custom symbols affect only the instance that set them")
    void testSetDateFormatSymbols_CachingEffect_IsolatedPerInstance() {
        safeSimpleDateFormatStaticMock.close();
        String pattern = "MMMM dd, yyyy";
        // First instance – will receive custom symbols.
        SafeSimpleDateFormat first = new SafeSimpleDateFormat(pattern);
        // Second instance – will keep default symbols.
        SafeSimpleDateFormat second = new SafeSimpleDateFormat(pattern);
        // Custom symbols where January is "Bar".
        DateFormatSymbols custom = new DateFormatSymbols();
        String[] months = custom.getMonths();
        months[0] = "Bar";
        custom.setMonths(months);
        // Apply only to the first instance.
        first.setDateFormatSymbols(custom);
        // Date to format: 10 January 2023.
        Calendar cal = new GregorianCalendar(2023, Calendar.JANUARY, 10);
        Date date = cal.getTime();
        String firstResult = first.format(date);
        String secondResult = second.format(date);
        assertTrue(firstResult.contains("Bar"), () -> "First instance should contain custom month name 'Bar', but was: " + firstResult);
        assertFalse(secondResult.contains("Bar"), () -> "Second instance should NOT contain custom month name, but was: " + secondResult);
    }

    @Test
    @DisplayName("SafeSimpleDateFormat with null format string throws NPE on setDateFormatSymbols")
    void testSetDateFormatSymbols_NullFormatString_ThrowsNPE() {
        // Close the static mock so the real implementation (which validates the format) is used.
        safeSimpleDateFormatStaticMock.close();
        // Construct with a null format – the constructor itself does not validate the argument.
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat(null);
        DateFormatSymbols symbols = new DateFormatSymbols();
        // The call to setDateFormatSymbols should attempt to retrieve a SimpleDateFormat
        // with a null pattern and therefore throw NullPointerException.
        assertThrows(NullPointerException.class, () -> sdf.setDateFormatSymbols(symbols), "Calling setDateFormatSymbols on an instance created with null format should throw NullPointerException");
    }
}
