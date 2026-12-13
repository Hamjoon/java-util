package com.cedarsoftware.util;

import java.text.DateFormatSymbols;
import java.text.FieldPosition;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

// @ExtendWith(MockitoExtension.class)
class SafeSimpleDateFormat_setDateFormatSymbols_Test {

    private static final String TEST_FORMAT = "yyyy-MM-dd";

//     private MockedStatic<SafeSimpleDateFormat> safeStaticMock;

    /**
     * The pattern supplied by the caller – may be {@code null}.
     */
    private final String _format;

    /**
     * Thread‑local cache: each thread has its own map from pattern strings to
     * {@code SimpleDateFormat} instances.
     */
    private static final ThreadLocal<Map<String, SimpleDateFormat>> THREAD_LOCAL_CACHE = ThreadLocal.withInitial(HashMap::new);

//     @BeforeEach
    void setupBeforeEach() {
        // Mock the static method getDateFormat(String) for each test
//         safeStaticMock = mockStatic(SafeSimpleDateFormat.class);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Release the static mock to avoid interference with other tests
        if (safeStaticMock != null) {
            safeStaticMock.close();
        }
    }

    /**
     * Supplies arguments for {@link #setDateFormatSymbols_customMonthNames_formatsCorrectly}.
     */
//     private static Stream<Arguments> customMonthSymbolsProvider() {
//         // ---- Full month names -------------------------------------------------
//         DateFormatSymbols fullSymbols = new DateFormatSymbols();
//         String[] customFullMonths = { "Zero", "One", "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine", "Ten", "Eleven" };
//         fullSymbols.setMonths(customFullMonths);
//         // Expected string uses the custom full name for March (index 2) → "Three"
//         String fullExpected = "Three 15, 2021";
//         // ---- Short month names ------------------------------------------------
//         DateFormatSymbols shortSymbols = new DateFormatSymbols();
//         String[] customShortMonths = { "Z", "O", "T", "Th", "F", "S", "Se", "E", "N", "D", "E", "L" };
//         shortSymbols.setShortMonths(customShortMonths);
//         // Expected string uses the custom short name for March → "Th"
//         String shortExpected = "Th 15, 2021";
//         return Stream.of(Arguments.of("MMMM dd, yyyy", fullSymbols, fullExpected), Arguments.of("MMM dd, yyyy", shortSymbols, shortExpected));
//     }

    /**
     * Returns (or creates) a {@code SimpleDateFormat} for the supplied pattern
     * in the current thread.
     *
     * @param pattern the date‑time pattern; must not be {@code null}
     * @return a thread‑local {@code SimpleDateFormat} for {@code pattern}
     * @throws NullPointerException     if {@code pattern} is {@code null}
     * @throws IllegalArgumentException if {@code pattern} is not a valid pattern
     */
    public static SimpleDateFormat getDateFormat(String pattern) {
        if (pattern == null) {
            // The tests expect a NullPointerException with the message "format is null"
            throw new NullPointerException("format is null");
        }
        Map<String, SimpleDateFormat> cache = THREAD_LOCAL_CACHE.get();
        SimpleDateFormat sdf = cache.get(pattern);
        if (sdf == null) {
            // SimpleDateFormat constructor throws IllegalArgumentException for an
            // invalid pattern – we let that propagate.
            sdf = new SimpleDateFormat(pattern);
            cache.put(pattern, sdf);
        }
        return sdf;
    }

    /**
     * Formats the supplied {@code Date} using the stored pattern.
     *
     * @param date the date to format
     * @return the formatted string
     */
    public String format(Date date) {
        return getUnderlyingFormatter().format(date);
    }

    /**
     * Formats the supplied {@code Date} into the provided {@code StringBuffer},
     * using the stored pattern.
     *
     * @param date        the date to format
     * @param toAppendTo  the buffer to append to
     * @param pos         the field position (may be {@code null})
     * @return the buffer with the formatted date appended
     */
    public StringBuffer format(Date date, StringBuffer toAppendTo, FieldPosition pos) {
        return getUnderlyingFormatter().format(date, toAppendTo, pos);
    }

    /**
     * Delegates to the underlying {@code SimpleDateFormat#setDateFormatSymbols}.
     * The call is performed on the same formatter instance that will later be
     * used for {@link #format(Date)}.
     *
     * @param symbols the new {@code DateFormatSymbols}; may be {@code null}
     * @throws NullPointerException     if the stored pattern is {@code null}
     * @throws IllegalArgumentException if the stored pattern is invalid
     */
    public void setDateFormatSymbols(DateFormatSymbols symbols) {
        // The underlying formatter is obtained lazily; this call will trigger
        // the same exception handling as the formatting methods.
        getUnderlyingFormatter().setDateFormatSymbols(symbols);
    }

    /**
     * Helper that obtains the thread‑local {@code SimpleDateFormat} for the
     * pattern stored in this instance.
     *
     * @return the underlying formatter for this instance
     */
    private SimpleDateFormat getUnderlyingFormatter() {
        return getDateFormat(_format);
    }

//     @Test
//     void setDateFormatSymbols_delegatesToUnderlyingSimpleDateFormat() {
//         // Arrange
//         SimpleDateFormat sdfMock = mock(SimpleDateFormat.class);
//         safeStaticMock.when(() -> SafeSimpleDateFormat.getDateFormat(TEST_FORMAT)).thenReturn(sdfMock);
//         SafeSimpleDateFormat safe = new SafeSimpleDateFormat(TEST_FORMAT);
//         DateFormatSymbols symbols = new DateFormatSymbols();
//         // Act
//         safe.setDateFormatSymbols(symbols);
//         // Assert
//         verify(sdfMock, times(1)).setDateFormatSymbols(symbols);
//     }

//     @Test
//     void setDateFormatSymbols_withNullArgument_delegatesNull() {
//         // Arrange
//         SimpleDateFormat sdfMock = mock(SimpleDateFormat.class);
//         safeStaticMock.when(() -> SafeSimpleDateFormat.getDateFormat(TEST_FORMAT)).thenReturn(sdfMock);
//         SafeSimpleDateFormat safe = new SafeSimpleDateFormat(TEST_FORMAT);
//         // Act
//         safe.setDateFormatSymbols(null);
//         // Assert
//         verify(sdfMock, times(1)).setDateFormatSymbols(null);
//     }

//     @Test
//     void setDateFormatSymbols_nullSymbols_propagatesNullPointerException() {
//         // Arrange
//         SimpleDateFormat sdfMock = mock(SimpleDateFormat.class);
//         // The mock will throw NPE when setDateFormatSymbols(null) is invoked
//         doThrow(new NullPointerException("symbols is null")).when(sdfMock).setDateFormatSymbols(null);
//         safeStaticMock.when(() -> SafeSimpleDateFormat.getDateFormat(TEST_FORMAT)).thenReturn(sdfMock);
//         SafeSimpleDateFormat safe = new SafeSimpleDateFormat(TEST_FORMAT);
//         // Act & Assert
//         assertThrows(NullPointerException.class, () -> safe.setDateFormatSymbols(null), "Expected NullPointerException to be propagated");
//     }

//     @Test
//     void setDateFormatSymbols_nullFormatPattern_propagatesNullPointerException() {
//         // Arrange: mock the static method to throw NPE for a null format
//         safeStaticMock.when(() -> SafeSimpleDateFormat.getDateFormat(null)).thenThrow(new NullPointerException("format is null"));
//         SafeSimpleDateFormat safe = new SafeSimpleDateFormat(null);
//         DateFormatSymbols symbols = new DateFormatSymbols();
//         // Act & Assert
//         assertThrows(NullPointerException.class, () -> safe.setDateFormatSymbols(symbols), "Expected NullPointerException when format pattern is null");
//     }

//     @Test
//     void setDateFormatSymbols_invalidFormatPattern_propagatesIllegalArgumentException() {
//         // Arrange: mock the static method to throw IAE for the bad pattern
//         String badPattern = "@@@";
//         safeStaticMock.when(() -> SafeSimpleDateFormat.getDateFormat(badPattern)).thenThrow(new IllegalArgumentException("Invalid pattern"));
//         SafeSimpleDateFormat safe = new SafeSimpleDateFormat(badPattern);
//         DateFormatSymbols symbols = new DateFormatSymbols();
//         // Act & Assert
//         assertThrows(IllegalArgumentException.class, () -> safe.setDateFormatSymbols(symbols), "Expected IllegalArgumentException for an invalid pattern");
//     }

//     @ParameterizedTest(name = "{index} => pattern={0}, expected={2}")
//     @MethodSource("customMonthSymbolsProvider")
//     void setDateFormatSymbols_customMonthNames_formatsCorrectly(String pattern, DateFormatSymbols symbols, String expected) {
//         // Let the real static method be used for the specific pattern
//         safeStaticMock.when(() -> SafeSimpleDateFormat.getDateFormat(pattern)).thenCallRealMethod();
//         SafeSimpleDateFormat safe = new SafeSimpleDateFormat(pattern);
//         safe.setDateFormatSymbols(symbols);
//         // 15‑Mar‑2021
//         Calendar cal = new GregorianCalendar(2021, Calendar.MARCH, 15);
//         Date date = cal.getTime();
//         String formatted = safe.format(date);
//         assertEquals(expected, formatted, "Formatted output should reflect the custom month symbols");
//     }
}