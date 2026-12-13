package com.cedarsoftware.util;

import java.text.FieldPosition;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SafeSimpleDateFormat_setCalendar_Test {

    /**
     * The instance under test.
     */
    private SafeSimpleDateFormat safeSimpleDateFormat;

    /**
     * Mock of the underlying SimpleDateFormat returned by the static factory.
     */
    private SimpleDateFormat mockDelegate;

    /**
     * Mocked static scope for {@link SafeSimpleDateFormat#getDateFormat(String)}.
     */
    private static MockedStatic<SafeSimpleDateFormat> safeSimpleDateFormatStaticMock;

    /**
     * Thread‑local cache of {@link SimpleDateFormat}s keyed by pattern.
     * (kept only because the original test referenced it; not used directly)
     */
    private static final ThreadLocal<Map<String, SimpleDateFormat>> CACHE = ThreadLocal.withInitial(HashMap::new);

    private static class ArgumentsHolder {
        final String formatPattern;
        final Calendar calendar;
        final Date date;
        final String expectedOutput;

        ArgumentsHolder(String formatPattern, Calendar calendar, Date date, String expectedOutput) {
            this.formatPattern = formatPattern;
            this.calendar = calendar;
            this.date = date;
            this.expectedOutput = expectedOutput;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a mock SimpleDateFormat that will act as the delegate.
        mockDelegate = mock(SimpleDateFormat.class);
        // Mock the static method getDateFormat(String) to return the delegate.
        safeSimpleDateFormatStaticMock = mockStatic(SafeSimpleDateFormat.class);
        safeSimpleDateFormatStaticMock.when(() -> SafeSimpleDateFormat.getDateFormat(anyString()))
                .thenReturn(mockDelegate);
        // Instantiate the class under test. The constructor itself calls getDateFormat,
        // which is now mocked to return our delegate.
        safeSimpleDateFormat = new SafeSimpleDateFormat("yyyy-MM-dd");
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the static mock so that other tests are not affected.
        safeSimpleDateFormatStaticMock.close();
    }

    private static Stream<ArgumentsHolder> validCalendarProvider() {
        return Stream.of(
                new ArgumentsHolder(
                        "yyyy-MM-dd HH:mm:ss",
                        Calendar.getInstance(TimeZone.getTimeZone("UTC")),
                        new Date(0L),
                        "1970-01-01 00:00:00"),
                new ArgumentsHolder(
                        "yyyy-MM-dd HH:mm:ss Z",
                        Calendar.getInstance(TimeZone.getTimeZone("America/New_York")),
                        new Date(0L),
                        "1969-12-31 19:00:00 -0500"),
                new ArgumentsHolder(
                        "yyyy-MM-dd HH:mm:ss Z",
                        Calendar.getInstance(TimeZone.getTimeZone("GMT+05:30")),
                        new Date(0L),
                        "1970-01-01 05:30:00 +0530")
        );
    }

    @Test
    void setCalendar_delegatesToUnderlyingSimpleDateFormat() {
        // GIVEN
        safeSimpleDateFormat = new SafeSimpleDateFormat("yyyy-MM-dd");
        Calendar calendar = Calendar.getInstance();
        // WHEN
        safeSimpleDateFormat.setCalendar(calendar);
        // THEN
        verify(mockDelegate, times(1)).setCalendar(calendar);
    }

    @ParameterizedTest
    @MethodSource("validCalendarProvider")
    void setCalendar_formatsAccordingToProvidedCalendar(ArgumentsHolder args) throws Exception {
        // GIVEN
        safeSimpleDateFormat = new SafeSimpleDateFormat(args.formatPattern);
        ArgumentCaptor<Calendar> calCaptor = ArgumentCaptor.forClass(Calendar.class);

        // Stub format() to use a real SimpleDateFormat based on the captured calendar
        when(mockDelegate.format(any(Date.class), any(StringBuffer.class), any(FieldPosition.class)))
                .thenAnswer(invocation -> {
                    Date d = invocation.getArgument(0);
                    StringBuffer sb = invocation.getArgument(1);
                    Calendar captured = calCaptor.getValue();
                    SimpleDateFormat real = new SimpleDateFormat(args.formatPattern);
                    real.setCalendar(captured);
                    sb.append(real.format(d));
                    return sb;
                });

        // WHEN
        safeSimpleDateFormat.setCalendar(args.calendar);
        // Verify the calendar was indeed passed to the delegate
        verify(mockDelegate).setCalendar(calCaptor.capture());

        String result = safeSimpleDateFormat.format(args.date, new StringBuffer(), new FieldPosition(0)).toString();

        // THEN
        assertEquals(args.expectedOutput, result);
    }

    @Test
    void setCalendar_nullCalendar_throwsNullPointerException() {
        safeSimpleDateFormat = new SafeSimpleDateFormat("yyyy-MM-dd");
        assertThrows(NullPointerException.class, () -> safeSimpleDateFormat.setCalendar(null));
    }

    @Test
    void setCalendar_gregorianCalendarWithFrenchLocale_formatsInFrench() throws Exception {
        String pattern = "dd MMM yyyy";
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("Europe/Paris"), Locale.FRANCE);
        Date epoch = new Date(0L);
        safeSimpleDateFormat = new SafeSimpleDateFormat(pattern);
        ArgumentCaptor<Calendar> cap = ArgumentCaptor.forClass(Calendar.class);

        when(mockDelegate.format(any(Date.class), any(StringBuffer.class), any(FieldPosition.class)))
                .thenAnswer(invocation -> {
                    Date d = invocation.getArgument(0);
                    StringBuffer sb = invocation.getArgument(1);
                    Calendar captured = cap.getValue();
                    SimpleDateFormat real = new SimpleDateFormat(pattern, Locale.FRANCE);
                    real.setCalendar(captured);
                    sb.append(real.format(d));
                    return sb;
                });

        safeSimpleDateFormat.setCalendar(cal);
        verify(mockDelegate).setCalendar(cap.capture());

        String result = safeSimpleDateFormat.format(epoch, new StringBuffer(), new FieldPosition(0)).toString();
        assertEquals("01 janv. 1970", result);
    }

    @Test
    void setCalendar_multipleCalls_usesLastCalendar() throws Exception {
        String pattern = "yyyy-MM-dd HH:mm:ss Z";
        Calendar utc = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        Calendar la = Calendar.getInstance(TimeZone.getTimeZone("America/Los_Angeles"));
        Date epoch = new Date(0L);
        safeSimpleDateFormat = new SafeSimpleDateFormat(pattern);
        ArgumentCaptor<Calendar> cap = ArgumentCaptor.forClass(Calendar.class);

        when(mockDelegate.format(any(Date.class), any(StringBuffer.class), any(FieldPosition.class)))
                .thenAnswer(invocation -> {
                    Date d = invocation.getArgument(0);
                    StringBuffer sb = invocation.getArgument(1);
                    Calendar captured = cap.getValue(); // last captured
                    SimpleDateFormat real = new SimpleDateFormat(pattern);
                    real.setCalendar(captured);
                    sb.append(real.format(d));
                    return sb;
                });

        // first call
        safeSimpleDateFormat.setCalendar(utc);
        // second call – should overwrite the first
        safeSimpleDateFormat.setCalendar(la);
        verify(mockDelegate, times(2)).setCalendar(cap.capture());

        String result = safeSimpleDateFormat.format(epoch, new StringBuffer(), new FieldPosition(0)).toString();
        assertEquals("1969-12-31 16:00:00 -0800", result);
    }

    @Test
    void setCalendar_afterSetTimeZone_overridesPreviousTimeZone() throws Exception {
        String pattern = "yyyy-MM-dd HH:mm:ss Z";
        TimeZone utc = TimeZone.getTimeZone("UTC");
        Calendar tokyo = Calendar.getInstance(TimeZone.getTimeZone("Asia/Tokyo"));
        Date epoch = new Date(0L);
        safeSimpleDateFormat = new SafeSimpleDateFormat(pattern);

        // Stub setTimeZone to do nothing (it delegates to the mock)
        doNothing().when(mockDelegate).setTimeZone(any(TimeZone.class));

        ArgumentCaptor<Calendar> cap = ArgumentCaptor.forClass(Calendar.class);
        when(mockDelegate.format(any(Date.class), any(StringBuffer.class), any(FieldPosition.class)))
                .thenAnswer(invocation -> {
                    Date d = invocation.getArgument(0);
                    StringBuffer sb = invocation.getArgument(1);
                    Calendar captured = cap.getValue();
                    SimpleDateFormat real = new SimpleDateFormat(pattern);
                    real.setCalendar(captured);
                    sb.append(real.format(d));
                    return sb;
                });

        // Set an explicit time zone first
        safeSimpleDateFormat.setTimeZone(utc);
        // Then replace with a calendar that has a different zone
        safeSimpleDateFormat.setCalendar(tokyo);

        verify(mockDelegate).setTimeZone(utc);
        verify(mockDelegate).setCalendar(cap.capture());

        String result = safeSimpleDateFormat.format(epoch, new StringBuffer(), new FieldPosition(0)).toString();
        assertEquals("1970-01-01 09:00:00 +0900", result);
    }

    @Test
    void setCalendar_nullFormat_throwsNullPointerException() {
        // The static mock returns null for a null pattern (anyString() does not match null)
        safeSimpleDateFormat = new SafeSimpleDateFormat(null);
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        assertThrows(NullPointerException.class, () -> safeSimpleDateFormat.setCalendar(cal));
    }

    @Test
    void setCalendar_invalidPattern_throwsIllegalArgumentException() {
        String badPattern = "yyyy-@@-dd";
        // Override the static mock for this specific pattern to throw the exception
        safeSimpleDateFormatStaticMock.when(() -> SafeSimpleDateFormat.getDateFormat(badPattern))
                .thenThrow(new IllegalArgumentException("Invalid pattern"));
        safeSimpleDateFormat = new SafeSimpleDateFormat(badPattern);
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        assertThrows(IllegalArgumentException.class, () -> safeSimpleDateFormat.setCalendar(cal));
    }

    @Test
    void setCalendar_calendarWithNullTimeZone_throwsNullPointerException() {
        // For this test we want a *real* SimpleDateFormat so that the NPE originates
        // from SimpleDateFormat#setCalendar.
        safeSimpleDateFormatStaticMock.when(() -> SafeSimpleDateFormat.getDateFormat(anyString()))
                .thenCallRealMethod();
        safeSimpleDateFormat = new SafeSimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        // Calendar whose getTimeZone() returns null
        Calendar badCalendar = new GregorianCalendar(TimeZone.getTimeZone("UTC")) {
            @Override
            public TimeZone getTimeZone() {
                return null;
            }
        };
        assertThrows(NullPointerException.class, () -> safeSimpleDateFormat.setCalendar(badCalendar));
    }
}