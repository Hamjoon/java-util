package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Calendar;
import java.util.TimeZone;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class DoubleConversions_toCalendar_Test {

    @Mock
    private Converter // mock of the Converter passed to the method
    converter;

    @Mock
    private ConverterOptions // mock of the ConverterOptions returned by converter.getOptions()
    options;

    private static final TimeZone UTC = TimeZone.getTimeZone("UTC");

    @BeforeEach
    void setupBeforeEach() {
        // Configure the mock hierarchy: converter -> options -> TimeZone (UTC)
        when(converter.getOptions()).thenReturn(options);
        when(options.getTimeZone()).thenReturn(UTC);
    }

    private static Stream<Arguments> provideWholeSecondCases() {
        return Stream.of(// 2021‑06‑01T00:00:00Z
        // epoch start
        Arguments.of(1622548800.0, 1622548800L * 1000L), Arguments.of(0.0, 0L));
    }

    private static Stream<Arguments> provideFractionalSecondCases() {
        return Stream.of(// 2021‑06‑01T12:00:00.123Z
        // 0.999 seconds -> 999 ms
        Arguments.of(1622548800.123, (long) (1622548800.123 * 1000)), Arguments.of(0.999, (long) (0.999 * 1000)));
    }

    @Test
    void toCalendar_WithWholeSeconds_ReturnsCorrectCalendar() {
        // GIVEN
        double seconds = 1622548800.0;
        long expectedMillis = (long) (seconds * 1000);
        // WHEN
        Calendar result = DoubleConversions.toCalendar(seconds, converter);
        // THEN
        assertNotNull(result, "Resulting Calendar should not be null");
        assertEquals(UTC, result.getTimeZone(), "Calendar must use the UTC TimeZone supplied by ConverterOptions");
        assertEquals(expectedMillis, result.getTimeInMillis(), "Calendar timeInMillis should equal seconds * 1000");
    }

    @Test
    void toCalendar_WithFractionalSeconds_TruncatesFraction() {
        // GIVEN
        double seconds = 1622548800.987;
        long expectedMillis = (long) (seconds * 1000);
        // WHEN
        Calendar result = DoubleConversions.toCalendar(seconds, converter);
        // THEN
        assertNotNull(result);
        assertEquals(UTC, result.getTimeZone());
        assertEquals(expectedMillis, result.getTimeInMillis(), "Fractional seconds must be truncated when converting to long milliseconds");
    }

    @Test
    void toCalendar_WithNegativeSeconds_ReturnsCorrectNegativeEpoch() {
        // GIVEN
        double seconds = -42.0;
        long expectedMillis = (long) (seconds * 1000);
        // WHEN
        Calendar result = DoubleConversions.toCalendar(seconds, converter);
        // THEN
        assertNotNull(result);
        assertEquals(UTC, result.getTimeZone());
        assertEquals(expectedMillis, result.getTimeInMillis(), "Negative epoch values should be handled correctly");
    }

    /* --------------------------------------------------------------
     *  Group: Fractional seconds
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} => seconds={0}, expectedMillis={1}")
    @MethodSource("provideFractionalSecondCases")
    void toCalendar_WithFractionalSeconds_HandlesMillisecondPrecision(double seconds, long expectedMillis) {
        Calendar result = DoubleConversions.toCalendar(seconds, converter);
        assertNotNull(result);
        assertEquals(UTC, result.getTimeZone());
        assertEquals(expectedMillis, result.getTimeInMillis(), "Fractional seconds must be correctly converted to milliseconds (truncation via cast).");
    }

    /* --------------------------------------------------------------
     *  Group: Different time zone handling
     * -------------------------------------------------------------- */
    @Test
    void toCalendar_WithNonUtcTimeZone_UsesProvidedZone() {
        // Arrange a different zone
        TimeZone la = TimeZone.getTimeZone("America/Los_Angeles");
        when(options.getTimeZone()).thenReturn(la);
        double seconds = 1622548800.0;
        long expectedMillis = (long) (seconds * 1000);
        Calendar result = DoubleConversions.toCalendar(seconds, converter);
        assertNotNull(result);
        assertEquals(la, result.getTimeZone(), "Calendar must use the TimeZone supplied by ConverterOptions (Los Angeles).");
        assertEquals(expectedMillis, result.getTimeInMillis(), "Epoch milliseconds must remain unchanged regardless of the TimeZone.");
    }

    /* --------------------------------------------------------------
     *  Group: Non‑double input causes ClassCastException
     * -------------------------------------------------------------- */
    @Test
    void toCalendar_WithNonDoubleInput_ThrowsClassCastException() {
        Integer nonDouble = Integer.valueOf(12345);
        assertThrows(ClassCastException.class, () -> DoubleConversions.toCalendar(nonDouble, converter), "Passing a non‑double (Integer) should trigger a ClassCastException.");
    }

    /* --------------------------------------------------------------
     *  Group: Null input handling
     * -------------------------------------------------------------- */
    @Test
    void toCalendar_WithNullFrom_ThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> DoubleConversions.toCalendar(null, converter), "A null 'from' argument should cause NullPointerException when cast to double.");
    }

    /* --------------------------------------------------------------
     *  Group: Very large seconds (overflow scenario)
     * -------------------------------------------------------------- */
    @Test
    void toCalendar_WithVeryLargeSeconds_OverflowsLong() {
        // Approximately Long.MAX_VALUE / 1000
        double seconds = 9.2233720368547758E15;
        long expectedMillis = (long) (seconds * 1000);
        Calendar result = DoubleConversions.toCalendar(seconds, converter);
        assertNotNull(result);
        assertEquals(UTC, result.getTimeZone());
        assertEquals(expectedMillis, result.getTimeInMillis(), "Overflow scenario should result in the wrapped long value (Long.MIN_VALUE).");
    }

    /* --------------------------------------------------------------
     *  Group: Null converter argument
     * -------------------------------------------------------------- */
    @Test
    void toCalendar_WithNullConverter_ThrowsNullPointerException() {
        double seconds = 0.0;
        assertThrows(NullPointerException.class, () -> DoubleConversions.toCalendar(seconds, null), "Passing a null Converter should cause NullPointerException when getOptions() is invoked.");
    }

    /* --------------------------------------------------------------
     *  Group: Converter with null options
     * -------------------------------------------------------------- */
    @Test
    void toCalendar_WithConverterReturningNullOptions_ThrowsNullPointerException() {
        when(converter.getOptions()).thenReturn(null);
        double seconds = 1622548800.0;
        assertThrows(NullPointerException.class, () -> DoubleConversions.toCalendar(seconds, converter), "Null ConverterOptions should cause NullPointerException when getTimeZone() is accessed.");
    }

    /* --------------------------------------------------------------
     *  Group: Converter with null time zone
     * -------------------------------------------------------------- */
    @Test
    void toCalendar_WithConverterOptionsHavingNullTimeZone_ThrowsNullPointerException() {
        when(options.getTimeZone()).thenReturn(null);
        double seconds = 1622548800.0;
        assertThrows(NullPointerException.class, () -> DoubleConversions.toCalendar(seconds, converter), "Null TimeZone should cause NullPointerException inside Calendar.getInstance(null).");
    }
}
