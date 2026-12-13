package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.mockito.Mockito.*;
import java.time.LocalTime;
import java.util.Calendar;
import java.util.TimeZone;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.ZoneId;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class LocalTimeConversions_toCalendar_Test {

    @Mock
    private Converter mockConverter;

    @Mock
    private ConverterOptions mockOptions;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise mocks (handled by MockitoExtension) and define default stubbing
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        // Use a deterministic time‑zone so the test outcome is repeatable
        when(mockOptions.getTimeZone()).thenReturn(TimeZone.getTimeZone("UTC"));
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions to avoid cross‑test interference
        clearInvocations(mockConverter, mockOptions);
    }

    private static Stream<Arguments> provideValidLocalTimeConversions() {
        return Stream.of(Arguments.of(LocalTime.of(13, 45, 30, 123_456_000), "UTC", 13, 45, 30, 123, "Typical LocalTime (13:45:30.123456000) in UTC"), Arguments.of(LocalTime.MIN, "America/New_York", 0, 0, 0, 0, "LocalTime.MIN (00:00) in America/New_York"), Arguments.of(LocalTime.MAX, "Asia/Tokyo", 23, 59, 59, 999, "LocalTime.MAX (23:59:59.999999999) in Asia/Tokyo"));
    }

    private static Stream<Arguments> provideTimezoneHandling() {
        return Stream.of(Arguments.of(LocalTime.of(8, 0, 0, 0), "Europe/Paris", 8, 0, 0, 0, "8:00 in Europe/Paris"), Arguments.of(LocalTime.of(8, 0, 0, 0), "UTC", 8, 0, 0, 0, "8:00 in UTC"));
    }

    private static Stream<Arguments> provideMillisecondTruncation() {
        return Stream.of(// nanoseconds = 500_000 → 0 ms (floor)
        Arguments.of(LocalTime.of(12, 30, 15, 500_000), "UTC", 12, 30, 15, 0, "500 µs should be truncated to 0 ms"), // nanoseconds = 123_456_789 → 123 ms
        Arguments.of(LocalTime.of(6, 45, 0, 123_456_789), "UTC", 6, 45, 0, 123, "123 456 789 ns → 123 ms"));
    }

    private static Stream<Arguments> provideDatePreservation() {
        return Stream.of(Arguments.of(LocalTime.of(0, 0, 0, 0), "UTC", "Midnight in UTC – date fields must match current UTC date"), Arguments.of(LocalTime.of(23, 59, 59, 999_999_999), "America/Los_Angeles", "End‑of‑day in America/Los_Angeles – date fields must match current LA date"));
    }

    @Test
    void testToCalendar_ConvertsLocalTimeCorrectly() {
        // GIVEN
        // LocalTime with hour, minute, second and nanosecond components
        // 123 ms + 456 µs + 789 ns
        LocalTime localTime = LocalTime.of(13, 45, 30, 123_456_789);
        // WHEN
        Calendar result = LocalTimeConversions.toCalendar(localTime, mockConverter);
        // THEN
        assertNotNull(result, "Resulting Calendar should not be null");
        assertEquals(TimeZone.getTimeZone("UTC"), result.getTimeZone(), "Calendar should be created with the UTC time‑zone supplied by ConverterOptions");
        assertEquals(13, result.get(Calendar.HOUR_OF_DAY), "Hour should match LocalTime hour");
        assertEquals(45, result.get(Calendar.MINUTE), "Minute should match LocalTime minute");
        assertEquals(30, result.get(Calendar.SECOND), "Second should match LocalTime second");
        // Nano‑seconds are converted to milliseconds by division by 1_000_000
        assertEquals(123, result.get(Calendar.MILLISECOND), "Millisecond should be derived from LocalTime nanos");
    }

    @ParameterizedTest(name = "{index}: {4}")
    @MethodSource("provideValidLocalTimeConversions")
    void testValidLocalTimeConversion(LocalTime from, String zoneId, int expHour, int expMinute, int expSecond, int expMilli, String description) {
        // Arrange – set the requested time‑zone on the mock options
        when(mockOptions.getTimeZone()).thenReturn(TimeZone.getTimeZone(zoneId));
        // Act
        Calendar result = LocalTimeConversions.toCalendar(from, mockConverter);
        // Assert
        assertNotNull(result, "Resulting Calendar must not be null");
        assertEquals(TimeZone.getTimeZone(zoneId), result.getTimeZone(), "Calendar should be created with the supplied time‑zone");
        assertEquals(expHour, result.get(Calendar.HOUR_OF_DAY), "Hour field");
        assertEquals(expMinute, result.get(Calendar.MINUTE), "Minute field");
        assertEquals(expSecond, result.get(Calendar.SECOND), "Second field");
        assertEquals(expMilli, result.get(Calendar.MILLISECOND), "Millisecond field");
    }

    @ParameterizedTest(name = "{index}: {4}")
    @MethodSource("provideTimezoneHandling")
    void testTimezoneHandling(LocalTime from, String zoneId, int expHour, int expMinute, int expSecond, int expMilli, String description) {
        when(mockOptions.getTimeZone()).thenReturn(TimeZone.getTimeZone(zoneId));
        Calendar result = LocalTimeConversions.toCalendar(from, mockConverter);
        assertEquals(TimeZone.getTimeZone(zoneId), result.getTimeZone(), "Calendar must use the supplied time‑zone");
        assertEquals(expHour, result.get(Calendar.HOUR_OF_DAY));
        assertEquals(expMinute, result.get(Calendar.MINUTE));
        assertEquals(expSecond, result.get(Calendar.SECOND));
        assertEquals(expMilli, result.get(Calendar.MILLISECOND));
    }

    @Test
    void testInvalidTypeHandling() {
        // GIVEN a String instead of a LocalTime
        String invalid = "13:45";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> LocalTimeConversions.toCalendar(invalid, mockConverter), "Passing a non‑LocalTime should raise ClassCastException");
    }

    @Test
    void testNullFromArgument() {
        // from == null, converter is non‑null
        assertThrows(NullPointerException.class, () -> LocalTimeConversions.toCalendar(null, mockConverter), "Null 'from' should cause NullPointerException");
    }

    @Test
    void testNullConverterArgument() {
        // converter == null
        LocalTime lt = LocalTime.of(12, 0);
        assertThrows(NullPointerException.class, () -> LocalTimeConversions.toCalendar(lt, null), "Null 'converter' should cause NullPointerException");
    }

    @ParameterizedTest(name = "{index}: {4}")
    @MethodSource("provideMillisecondTruncation")
    void testMillisecondTruncation(LocalTime from, String zoneId, int expHour, int expMinute, int expSecond, int expMilli, String description) {
        when(mockOptions.getTimeZone()).thenReturn(TimeZone.getTimeZone(zoneId));
        Calendar result = LocalTimeConversions.toCalendar(from, mockConverter);
        assertEquals(expHour, result.get(Calendar.HOUR_OF_DAY));
        assertEquals(expMinute, result.get(Calendar.MINUTE));
        assertEquals(expSecond, result.get(Calendar.SECOND));
        assertEquals(expMilli, result.get(Calendar.MILLISECOND));
    }

    @ParameterizedTest(name = "{index}: {4}")
    @MethodSource("provideDatePreservation")
    void testDatePreservation(LocalTime from, String zoneId, String description) {
        TimeZone tz = TimeZone.getTimeZone(zoneId);
        when(mockOptions.getTimeZone()).thenReturn(tz);
        // Calendar representing "now" in the same zone before conversion
        Calendar now = Calendar.getInstance(tz);
        Calendar result = LocalTimeConversions.toCalendar(from, mockConverter);
        assertEquals(now.get(Calendar.YEAR), result.get(Calendar.YEAR), "Year should be preserved");
        assertEquals(now.get(Calendar.MONTH), result.get(Calendar.MONTH), "Month should be preserved");
        assertEquals(now.get(Calendar.DAY_OF_MONTH), result.get(Calendar.DAY_OF_MONTH), "Day of month should be preserved");
    }

    @Test
    void testConverterOptionsNull() {
        // Converter returns null options
        when(mockConverter.getOptions()).thenReturn(null);
        LocalTime lt = LocalTime.of(10, 15, 30, 0);
        assertThrows(NullPointerException.class, () -> LocalTimeConversions.toCalendar(lt, mockConverter), "Null ConverterOptions should cause NullPointerException");
    }

    @Test
    void testConverterSuppliesNullTimeZone() {
        // Options are present but return null TimeZone
        when(mockOptions.getTimeZone()).thenReturn(null);
        LocalTime lt = LocalTime.of(10, 15, 30, 0);
        assertThrows(NullPointerException.class, () -> LocalTimeConversions.toCalendar(lt, mockConverter), "Null TimeZone should cause NullPointerException");
    }
}
