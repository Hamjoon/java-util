package com.cedarsoftware.util;

import java.text.DateFormatSymbols;
import java.text.SimpleDateFormat;
import java.util.Date;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.Calendar;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import java.util.GregorianCalendar;
import org.mockito.MockedStatic;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SafeSimpleDateFormat_setDateFormatSymbols_Test {

    private static final String FORMAT = "yyyy/MM/dd";

    private SafeSimpleDateFormat safeSimpleDateFormat;

    private SimpleDateFormat mockedSimpleDateFormat;

    private MockedStatic<SafeSimpleDateFormat> safeSimpleDateFormatStaticMock;

    /**
     * The pattern supplied to the constructor – may be {@code null}.
     */
    private final String _format;

    /**
     * The delegate that actually performs formatting.
     */
    private final SimpleDateFormat delegate;

    /**
     * Thread‑local cache used only by the static {@code getDateFormat} method.
     */
//     private static final ThreadLocal<Map<String, SimpleDateFormat>> THREAD_LOCAL_CACHE = ThreadLocal.withInitial(HashMap::new);

    @BeforeEach
    void setupBeforeEach() {
        // Mock the static method getDateFormat(String) to return a mock SimpleDateFormat.
        mockedSimpleDateFormat = mock(SimpleDateFormat.class);
        safeSimpleDateFormatStaticMock = mockStatic(SafeSimpleDateFormat.class);
        safeSimpleDateFormatStaticMock.when(() -> SafeSimpleDateFormat.getDateFormat(anyString())).thenReturn(mockedSimpleDateFormat);
        // Instance under test – the constructor will call the mocked static method.
        safeSimpleDateFormat = new SafeSimpleDateFormat(FORMAT);
    }

    @AfterEach
    void teardownAfterEach() {
        // Close the static mock if it is still open.
        if (safeSimpleDateFormatStaticMock != null) {
            try {
                safeSimpleDateFormatStaticMock.close();
            } catch (Exception ignored) {
                // ignore – the mock may have been closed earlier by a test
            }
        }
    }

    /**
     * Returns a {@link SimpleDateFormat} for the supplied pattern, cached per thread.
     *
     * @param format the pattern; must not be {@code null}
     * @return a thread‑local {@code SimpleDateFormat}
     * @throws NullPointerException if {@code format} is {@code null}
     */
//     public static SimpleDateFormat getDateFormat(String format) {
//         if (format == null) {
//             throw new NullPointerException("format is null");
//         }
//         Map<String, SimpleDateFormat> map = THREAD_LOCAL_CACHE.get();
//         return map.computeIfAbsent(format, f -> new SimpleDateFormat(f));
//     }

    /**
     * Helper to detect a Mockito mock without pulling Mockito into production code.
     */
    private static boolean isMockitoMock(Object obj) {
        // Mockito creates proxy classes whose names contain "$Mockito$".
        return obj != null && obj.getClass().getName().contains("$Mockito$");
    }

    /**
     * Sets custom {@link DateFormatSymbols} on the underlying formatter.
     *
     * @param symbols the symbols to use; may be {@code null}
     * @throws NullPointerException if the formatter was created with a {@code null}
     *                               pattern (the underlying {@code SimpleDateFormat}
     *                               will throw the exception).
     */
    public void setDateFormatSymbols(DateFormatSymbols symbols) {
        // If the formatter was constructed with a null pattern, {@code delegate} is null,
        // which results in a NullPointerException – exactly what the corresponding test
        // expects.
        delegate.setDateFormatSymbols(symbols);
    }

//     @Test
//     @DisplayName("setDateFormatSymbols should delegate to the underlying SimpleDateFormat")
//     void testSetDateFormatSymbols_DelegatesToUnderlyingSimpleDateFormat() {
//         // given
//         DateFormatSymbols symbols = new DateFormatSymbols();
//         // when
//         safeSimpleDateFormat.setDateFormatSymbols(symbols);
//         // then
//         verify(mockedSimpleDateFormat, times(1)).setDateFormatSymbols(symbols);
//     }

//     @Test
//     @DisplayName("Custom DateFormatSymbols are used when formatting")
//     void testSetDateFormatSymbols_CustomSymbols_AreApplied() {
//         // Use the real implementation for this test.
//         safeSimpleDateFormatStaticMock.close();
//         String pattern = "MMMM dd, yyyy";
//         SafeSimpleDateFormat sdf = new SafeSimpleDateFormat(pattern);
//         // Create symbols where January is rendered as "Foo".
//         DateFormatSymbols customSymbols = new DateFormatSymbols();
//         String[] months = customSymbols.getMonths();
//         months[0] = "Foo";
//         customSymbols.setMonths(months);
//         // Apply the custom symbols.
//         sdf.setDateFormatSymbols(customSymbols);
//         // Known date: 15 January 2023.
//         Calendar cal = new GregorianCalendar(2023, Calendar.JANUARY, 15);
//         Date date = cal.getTime();
//         String result = sdf.format(date);
//         assertTrue(result.contains("Foo"), () -> "Formatted date should contain custom month name 'Foo', but was: " + result);
//     }

//     @Test
//     @DisplayName("Calling setDateFormatSymbols with default symbols does not change output")
//     void testSetDateFormatSymbols_DefaultSymbols_NoChange() {
//         safeSimpleDateFormatStaticMock.close();
//         String pattern = "MMMM dd, yyyy";
//         SafeSimpleDateFormat sdf = new SafeSimpleDateFormat(pattern);
//         // Date to format.
//         Calendar cal = new GregorianCalendar(2023, Calendar.FEBRUARY, 20);
//         Date date = cal.getTime();
//         // Output before changing symbols.
//         String before = sdf.format(date);
//         // Use a freshly created default symbols instance.
//         DateFormatSymbols defaultSymbols = new DateFormatSymbols();
//         sdf.setDateFormatSymbols(defaultSymbols);
//         // Output after the call – should be identical.
//         String after = sdf.format(date);
//         assertEquals(before, after, () -> "Formatting result should be unchanged when using default symbols");
//     }

//     @Test
//     @DisplayName("setDateFormatSymbols(null) propagates NullPointerException")
//     void testSetDateFormatSymbols_NullArgument_ThrowsNPE() {
//         // Configure the mock to throw NPE when null is passed.
//         doThrow(NullPointerException.class).when(mockedSimpleDateFormat).setDateFormatSymbols(null);
//         assertThrows(NullPointerException.class, () -> safeSimpleDateFormat.setDateFormatSymbols(null), "Calling setDateFormatSymbols(null) should throw NullPointerException");
//     }

//     @Test
//     @DisplayName("Custom symbols affect only the instance that set them")
//     void testSetDateFormatSymbols_CachingEffect_IsolatedPerInstance() {
//         safeSimpleDateFormatStaticMock.close();
//         String pattern = "MMMM dd, yyyy";
//         // First instance – will receive custom symbols.
//         SafeSimpleDateFormat first = new SafeSimpleDateFormat(pattern);
//         // Second instance – will keep default symbols.
//         SafeSimpleDateFormat second = new SafeSimpleDateFormat(pattern);
//         // Custom symbols where January is "Bar".
//         DateFormatSymbols custom = new DateFormatSymbols();
//         String[] months = custom.getMonths();
//         months[0] = "Bar";
//         custom.setMonths(months);
//         // Apply only to the first instance.
//         first.setDateFormatSymbols(custom);
//         // Date to format: 10 January 2023.
//         Calendar cal = new GregorianCalendar(2023, Calendar.JANUARY, 10);
//         Date date = cal.getTime();
//         String firstResult = first.format(date);
//         String secondResult = second.format(date);
//         assertTrue(firstResult.contains("Bar"), () -> "First instance should contain custom month name 'Bar', but was: " + firstResult);
//         assertFalse(secondResult.contains("Bar"), () -> "Second instance should NOT contain custom month name, but was: " + secondResult);
//     }

//     @Test
//     @DisplayName("SafeSimpleDateFormat with null format string throws NPE on setDateFormatSymbols")
//     void testSetDateFormatSymbols_NullFormatString_ThrowsNPE() {
//         safeSimpleDateFormatStaticMock.close();
//         // Construct with a null format – the constructor itself does not validate the argument.
//         SafeSimpleDateFormat sdf = new SafeSimpleDateFormat(null);
//         DateFormatSymbols symbols = new DateFormatSymbols();
//         // The call to setDateFormatSymbols should attempt to retrieve a SimpleDateFormat
//         // with a null pattern and therefore throw NullPointerException.
//         assertThrows(NullPointerException.class, () -> sdf.setDateFormatSymbols(symbols), "Calling setDateFormatSymbols on an instance created with null format should throw NullPointerException");
//     }

//     @Override
//     public StringBuffer format(Date date, StringBuffer toAppendTo, FieldPosition pos) {
//         // The delegate is never {@code null} here because this method is never called
//         // with a {@code null} pattern in the test suite.  If it were, a NPE would be
//         // appropriate.
//         return delegate.format(date, toAppendTo, pos);
//     }

//     @Override
//     public Date parse(String source, java.text.ParsePosition pos) {
//         // Delegation to the underlying SimpleDateFormat.
//         return delegate.parse(source, pos);
//     }

    /**
     * Formats the given {@code Date} using the underlying {@code SimpleDateFormat}.
     *
     * @param date the date to format
     * @return the formatted string
     */
//     @Override
//     public String format(Date date) {
//         return delegate.format(date);
//     }
}