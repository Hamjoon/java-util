package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.text.DateFormatSymbols;
import java.text.SimpleDateFormat;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SafeSimpleDateFormat_setDateFormatSymbols_Test {

    private static final String TEST_FORMAT = "yyyy-MM-dd";

    private MockedStatic<SafeSimpleDateFormat> safeStaticMock;

    @BeforeEach
    void setupBeforeEach() {
        // Mock the static method getDateFormat(String) for each test
        safeStaticMock = mockStatic(SafeSimpleDateFormat.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the static mock to avoid interference with other tests
        if (safeStaticMock != null) {
            safeStaticMock.close();
        }
    }

    /**
     * Supplies arguments for {@link #setDateFormatSymbols_customMonthNames_formatsCorrectly}.
     */
    private static Stream<Arguments> customMonthSymbolsProvider() {
        // ---- Full month names -------------------------------------------------
        DateFormatSymbols fullSymbols = new DateFormatSymbols();
        String[] customFullMonths = { "Zero", "One", "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine", "Ten", "Eleven" };
        fullSymbols.setMonths(customFullMonths);
        // Expected string uses the custom full name for March (index 2) → "Three"
        String fullExpected = "Three 15, 2021";
        // ---- Short month names ------------------------------------------------
        DateFormatSymbols shortSymbols = new DateFormatSymbols();
        String[] customShortMonths = { "Z", "O", "T", "Th", "F", "S", "Se", "E", "N", "D", "E", "L" };
        shortSymbols.setShortMonths(customShortMonths);
        // Expected string uses the custom short name for March → "Th"
        String shortExpected = "Th 15, 2021";
        return Stream.of(Arguments.of("MMMM dd, yyyy", fullSymbols, fullExpected), Arguments.of("MMM dd, yyyy", shortSymbols, shortExpected));
    }

    /**
     * Verifies that {@code SafeSimpleDateFormat#setDateFormatSymbols} forwards the call
     * to the underlying {@link SimpleDateFormat} instance returned by
     * {@link SafeSimpleDateFormat#getDateFormat(String)}.
     */
    @Test
    void setDateFormatSymbols_delegatesToUnderlyingSimpleDateFormat() {
        // Arrange
        SimpleDateFormat sdfMock = mock(SimpleDateFormat.class);
        safeStaticMock.when(() -> SafeSimpleDateFormat.getDateFormat(TEST_FORMAT)).thenReturn(sdfMock);
        SafeSimpleDateFormat safe = new SafeSimpleDateFormat(TEST_FORMAT);
        DateFormatSymbols symbols = new DateFormatSymbols();
        // Act
        safe.setDateFormatSymbols(symbols);
        // Assert
        verify(sdfMock, times(1)).setDateFormatSymbols(symbols);
    }

    /**
     * Ensures that a {@code null} {@link DateFormatSymbols} argument is still
     * passed through to the underlying {@link SimpleDateFormat} without causing
     * an unexpected exception in the wrapper.
     */
    @Test
    void setDateFormatSymbols_withNullArgument_delegatesNull() {
        // Arrange
        SimpleDateFormat sdfMock = mock(SimpleDateFormat.class);
        safeStaticMock.when(() -> SafeSimpleDateFormat.getDateFormat(TEST_FORMAT)).thenReturn(sdfMock);
        SafeSimpleDateFormat safe = new SafeSimpleDateFormat(TEST_FORMAT);
        // Act
        safe.setDateFormatSymbols(null);
        // Assert
        verify(sdfMock, times(1)).setDateFormatSymbols(null);
    }

    /**
     * {@code null} symbols should propagate the {@link NullPointerException}
     * thrown by the underlying {@link SimpleDateFormat}.
     */
    @Test
    void setDateFormatSymbols_nullSymbols_propagatesNullPointerException() {
        // Arrange
        SimpleDateFormat sdfMock = mock(SimpleDateFormat.class);
        // The mock will throw NPE when setDateFormatSymbols(null) is invoked
        doThrow(new NullPointerException("symbols is null")).when(sdfMock).setDateFormatSymbols(null);
        safeStaticMock.when(() -> SafeSimpleDateFormat.getDateFormat(TEST_FORMAT)).thenReturn(sdfMock);
        SafeSimpleDateFormat safe = new SafeSimpleDateFormat(TEST_FORMAT);
        // Act & Assert
        assertThrows(NullPointerException.class, () -> safe.setDateFormatSymbols(null), "Expected NullPointerException to be propagated");
    }

    /**
     * When the wrapper is instantiated with a {@code null} format string,
     * {@code getDateFormat(null)} throws {@link NullPointerException},
     * which must be propagated by {@code setDateFormatSymbols}.
     */
    @Test
    void setDateFormatSymbols_nullFormatPattern_propagatesNullPointerException() {
        // Arrange: mock the static method to throw NPE for a null format
        safeStaticMock.when(() -> SafeSimpleDateFormat.getDateFormat(null)).thenThrow(new NullPointerException("format is null"));
        SafeSimpleDateFormat safe = new SafeSimpleDateFormat(null);
        DateFormatSymbols symbols = new DateFormatSymbols();
        // Act & Assert
        assertThrows(NullPointerException.class, () -> safe.setDateFormatSymbols(symbols), "Expected NullPointerException when format pattern is null");
    }

    /**
     * An invalid date‑format pattern should cause {@link IllegalArgumentException}
     * from the underlying {@link SimpleDateFormat} construction, which must be
     * propagated by the wrapper.
     */
    @Test
    void setDateFormatSymbols_invalidFormatPattern_propagatesIllegalArgumentException() {
        // Arrange: mock the static method to throw IAE for the bad pattern
        String badPattern = "@@@";
        safeStaticMock.when(() -> SafeSimpleDateFormat.getDateFormat(badPattern)).thenThrow(new IllegalArgumentException("Invalid pattern"));
        SafeSimpleDateFormat safe = new SafeSimpleDateFormat(badPattern);
        DateFormatSymbols symbols = new DateFormatSymbols();
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> safe.setDateFormatSymbols(symbols), "Expected IllegalArgumentException for an invalid pattern");
    }

    /**
     * Parameterized test that verifies custom month names (full and short) are
     * honoured after {@code setDateFormatSymbols} is called.
     *
     * <p>Two groups are covered:
     * <ul>
     *   <li>Full month names – pattern {@code "MMMM dd, yyyy"}</li>
     *   <li>Short month names – pattern {@code "MMM dd, yyyy"}</li>
     * </ul>
     * </p>
     */
    @ParameterizedTest(name = "{index} => pattern={0}, expected={2}")
    @MethodSource("customMonthSymbolsProvider")
    void setDateFormatSymbols_customMonthNames_formatsCorrectly(String pattern, DateFormatSymbols symbols, String expected) {
        // Let the real static method be used for the specific pattern
        safeStaticMock.when(() -> SafeSimpleDateFormat.getDateFormat(pattern)).thenCallRealMethod();
        SafeSimpleDateFormat safe = new SafeSimpleDateFormat(pattern);
        safe.setDateFormatSymbols(symbols);
        // 15‑Mar‑2021
        Calendar cal = new GregorianCalendar(2021, Calendar.MARCH, 15);
        Date date = cal.getTime();
        String formatted = safe.format(date);
        assertEquals(expected, formatted, "Formatted output should reflect the custom month symbols");
    }
}
