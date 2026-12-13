package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalTime;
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
class LocalTimeConversions_toCalendar_Test {

    @Mock
    private Converter // mocked Converter instance
    converter;

    @Mock
    private ConverterOptions // mocked ConverterOptions returned by converter.getOptions()
    options;

    private static final TimeZone UTC = TimeZone.getTimeZone("UTC");

    @BeforeEach
    void setupBeforeEach() {
        // Configure the mock hierarchy: converter -> options -> time zone
        when(converter.getOptions()).thenReturn(options);
        when(options.getTimeZone()).thenReturn(UTC);
        // Default behaviour for the happy‑path tests: converter -> options -> UTC
        when(converter.getOptions()).thenReturn(options);
        when(options.getTimeZone()).thenReturn(TimeZone.getTimeZone("UTC"));
    }

    private static Stream<Arguments> normalCasesProvider() {
        return Stream.of(// Typical time with no nanoseconds – UTC
        Arguments.of("Typical time with no nanoseconds; verifies hour, minute, second and zero milliseconds in UTC", LocalTime.of(13, 15, 30, 0), TimeZone.getTimeZone("UTC"), 13, 15, 30, 0), // Nanoseconds not divisible by 1,000,000 – New York
        Arguments.of("Nanoseconds not divisible by 1,000,000 are truncated; 999,999,999 ns becomes 999 ms in America/New_York", LocalTime.of(9, 5, 7, 999_999_999), TimeZone.getTimeZone("America/New_York"), 9, 5, 7, 999), // Midnight edge case – UTC
        Arguments.of("Midnight edge case; all fields zero in UTC", LocalTime.of(0, 0, 0, 0), TimeZone.getTimeZone("UTC"), 0, 0, 0, 0), // Last millisecond of the day – Tokyo
        Arguments.of("Last millisecond of the day; hour 23, minute 59, second 59 and 999 ms in Asia/Tokyo", LocalTime.of(23, 59, 59, 999_000_000), TimeZone.getTimeZone("Asia/Tokyo"), 23, 59, 59, 999));
    }

    @Test
    void toCalendar_ShouldCopyLocalTimeFieldsAndUseConverterTimeZone() {
        // GIVEN – a LocalTime with a specific hour, minute, second and nanosecond component
        // 123 ms + 456_789 ns
        LocalTime localTime = LocalTime.of(13, 45, 30, 123_456_789);
        // WHEN – the focal method is invoked
        Calendar result = LocalTimeConversions.toCalendar(localTime, converter);
        // THEN – the Calendar reflects the same time fields and the expected TimeZone
        assertNotNull(result, "Resulting Calendar must not be null");
        assertEquals(UTC, result.getTimeZone(), "Calendar must use the TimeZone supplied by ConverterOptions");
        assertEquals(13, result.get(Calendar.HOUR_OF_DAY), "Hour of day should match LocalTime");
        assertEquals(45, result.get(Calendar.MINUTE), "Minute should match LocalTime");
        assertEquals(30, result.get(Calendar.SECOND), "Second should match LocalTime");
        // Nano‑seconds are converted to milliseconds by division by 1_000_000
        assertEquals(123, result.get(Calendar.MILLISECOND), "Millisecond should be derived from nanoseconds");
    }

    @Test
    void toCalendar_ShouldThrowClassCastException_WhenInputIsNotLocalTime() {
        // GIVEN – an object that is NOT a LocalTime
        Object notLocalTime = "not a time";
        // WHEN / THEN – invoking the method should result in a ClassCastException
        assertThrows(ClassCastException.class, () -> LocalTimeConversions.toCalendar(notLocalTime, converter), "Providing a non‑LocalTime object must cause a ClassCastException");
    }

    /* --------------------------------------------------------------
     *  Normal conversion cases – parameterized
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("normalCasesProvider")
    void toCalendar_NormalCases(String description, LocalTime from, TimeZone timeZone, int expHour, int expMinute, int expSecond, int expMilli) {
        // Arrange – configure the mock hierarchy for the requested time zone
        when(options.getTimeZone()).thenReturn(timeZone);
        // Act
        Calendar cal = LocalTimeConversions.toCalendar(from, converter);
        // Assert – calendar must reflect the supplied time zone and fields
        assertNotNull(cal, "Resulting Calendar must not be null");
        assertEquals(timeZone, cal.getTimeZone(), "Calendar must use the TimeZone supplied by ConverterOptions");
        assertEquals(expHour, cal.get(Calendar.HOUR_OF_DAY), "Hour mismatch");
        assertEquals(expMinute, cal.get(Calendar.MINUTE), "Minute mismatch");
        assertEquals(expSecond, cal.get(Calendar.SECOND), "Second mismatch");
        assertEquals(expMilli, cal.get(Calendar.MILLISECOND), "Millisecond derived from nanoseconds mismatch");
    }

    /* --------------------------------------------------------------
     *  Null 'from' parameter
     * -------------------------------------------------------------- */
    @Test
    void toCalendar_NullFrom_ThrowsNullPointerException() {
        // Arrange – mock already returns a valid time zone (UTC)
        Object nullFrom = null;
        // Act & Assert
        assertThrows(NullPointerException.class, () -> LocalTimeConversions.toCalendar(nullFrom, converter), "Passing null as 'from' should result in NullPointerException");
    }

    /* --------------------------------------------------------------
     *  Invalid 'from' type (not a LocalTime)
     * -------------------------------------------------------------- */
    @Test
    void toCalendar_InvalidFromType_ThrowsClassCastException() {
        // Arrange
        Object notLocalTime = "13:15:30";
        // Act & Assert
        assertThrows(ClassCastException.class, () -> LocalTimeConversions.toCalendar(notLocalTime, converter), "Providing a non‑LocalTime object must cause a ClassCastException");
    }

    /* --------------------------------------------------------------
     *  Null converter argument
     * -------------------------------------------------------------- */
    @Test
    void toCalendar_NullConverter_ThrowsNullPointerException() {
        // Arrange
        LocalTime from = LocalTime.of(12, 0, 0, 0);
        Converter nullConverter = null;
        // Act & Assert
        assertThrows(NullPointerException.class, () -> LocalTimeConversions.toCalendar(from, nullConverter), "Passing null as Converter should cause NullPointerException");
    }

    /* --------------------------------------------------------------
     *  Converter returns null options
     * -------------------------------------------------------------- */
    @Test
    void toCalendar_ConverterWithNullOptions_ThrowsNullPointerException() {
        // Arrange – make converter return null for getOptions()
        when(converter.getOptions()).thenReturn(null);
        LocalTime from = LocalTime.of(12, 0, 0, 0);
        // Act & Assert
        assertThrows(NullPointerException.class, () -> LocalTimeConversions.toCalendar(from, converter), "Converter returning null options should cause NullPointerException");
    }

    /* --------------------------------------------------------------
     *  Converter options return null TimeZone
     * -------------------------------------------------------------- */
    @Test
    void toCalendar_ConverterWithNullTimeZone_ThrowsNullPointerException() {
        // Arrange – options.getTimeZone() returns null
        when(options.getTimeZone()).thenReturn(null);
        LocalTime from = LocalTime.of(12, 0, 0, 0);
        // Act & Assert
        assertThrows(NullPointerException.class, () -> LocalTimeConversions.toCalendar(from, converter), "Null TimeZone supplied by ConverterOptions should cause NullPointerException");
    }
}
