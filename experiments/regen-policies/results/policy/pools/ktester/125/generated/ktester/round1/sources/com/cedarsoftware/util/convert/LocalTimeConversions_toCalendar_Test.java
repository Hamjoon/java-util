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
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class LocalTimeConversions_toCalendar_Test {

    @Mock
    private Converter mockConverter;

    @Mock
    private ConverterOptions mockOptions;

    private static final TimeZone UTC = TimeZone.getTimeZone("UTC");

    @BeforeEach
    void setupBeforeEach() {
        // Lenient stubbing – some tests replace or ignore these stubs,
        // so they must not be reported as “unnecessary”.
        lenient().when(mockConverter.getOptions()).thenReturn(mockOptions);
        lenient().when(mockOptions.getTimeZone()).thenReturn(UTC);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions for a clean state between tests
        clearInvocations(mockConverter, mockOptions);
    }

    private static Stream<Arguments> validLocalTimeProvider() {
        return Stream.of(Arguments.of(LocalTime.of(13, 45, 30, 123_456_789), "UTC", 13, 45, 30, 123, "UTC"), Arguments.of(LocalTime.of(0, 0, 0, 0), "America/Los_Angeles", 0, 0, 0, 0, "America/Los_Angeles"), Arguments.of(LocalTime.of(23, 59, 59, 999_999_999), "GMT+02:00", 23, 59, 59, 999, "GMT+02:00"));
    }

    private static Stream<Arguments> nanoEdgeProvider() {
        return Stream.of(// just below 1 ms
        Arguments.of(LocalTime.of(12, 34, 56, 999_999), 0), // exactly 1 ms
        Arguments.of(LocalTime.of(12, 34, 56, 1_000_000), 1), // between 1 ms and 2 ms
        Arguments.of(LocalTime.of(12, 34, 56, 1_999_999), 1));
    }

    @Test
    void toCalendar_ShouldCopyHourMinuteSecondAndMillisecond_FromLocalTime() {
        // GIVEN
        LocalTime localTime = LocalTime.of(13, 45, 30, 123_456_789);
        // WHEN
        Calendar cal = LocalTimeConversions.toCalendar(localTime, mockConverter);
        // THEN
        assertEquals(UTC, cal.getTimeZone());
        assertEquals(13, cal.get(Calendar.HOUR_OF_DAY), "Hour of day should match");
        assertEquals(45, cal.get(Calendar.MINUTE), "Minute should match");
        assertEquals(30, cal.get(Calendar.SECOND), "Second should match");
        assertEquals(123, cal.get(Calendar.MILLISECOND), "Millisecond should be derived from nanoseconds");
        Calendar nowUtc = Calendar.getInstance(UTC);
        assertEquals(nowUtc.get(Calendar.YEAR), cal.get(Calendar.YEAR), "Year should be today");
        assertEquals(nowUtc.get(Calendar.MONTH), cal.get(Calendar.MONTH), "Month should be today");
        assertEquals(nowUtc.get(Calendar.DAY_OF_MONTH), cal.get(Calendar.DAY_OF_MONTH), "Day should be today");
    }

    @Test
    void toCalendar_ShouldHandleZeroNanoseconds() {
        LocalTime localTime = LocalTime.of(0, 0, 0, 0);
        Calendar cal = LocalTimeConversions.toCalendar(localTime, mockConverter);
        assertEquals(0, cal.get(Calendar.HOUR_OF_DAY), "Hour should be 0");
        assertEquals(0, cal.get(Calendar.MINUTE), "Minute should be 0");
        assertEquals(0, cal.get(Calendar.SECOND), "Second should be 0");
        assertEquals(0, cal.get(Calendar.MILLISECOND), "Millisecond should be 0");
    }

    @ParameterizedTest(name = "[{index}] {0} → zone {1}")
    @MethodSource("validLocalTimeProvider")
    void toCalendar_ValidLocalTimeConversion(LocalTime from, String zoneId, int expHour, int expMinute, int expSecond, int expMilli, String expZoneId) {
        TimeZone tz = TimeZone.getTimeZone(zoneId);
        when(mockOptions.getTimeZone()).thenReturn(tz);
        Calendar cal = LocalTimeConversions.toCalendar(from, mockConverter);
        assertEquals(tz, cal.getTimeZone(), "Calendar must use the supplied time‑zone");
        assertEquals(expHour, cal.get(Calendar.HOUR_OF_DAY));
        assertEquals(expMinute, cal.get(Calendar.MINUTE));
        assertEquals(expSecond, cal.get(Calendar.SECOND));
        assertEquals(expMilli, cal.get(Calendar.MILLISECOND));
        assertEquals(expZoneId, cal.getTimeZone().getID());
    }

    @ParameterizedTest(name = "[{index}] {0} → {1} ms")
    @MethodSource("nanoEdgeProvider")
    void toCalendar_NanosecondEdgeCases(LocalTime from, int expectedMilli) {
        Calendar cal = LocalTimeConversions.toCalendar(from, mockConverter);
        assertEquals(expectedMilli, cal.get(Calendar.MILLISECOND), "Nanoseconds must be truncated to whole milliseconds");
        assertEquals(from.getHour(), cal.get(Calendar.HOUR_OF_DAY));
        assertEquals(from.getMinute(), cal.get(Calendar.MINUTE));
        assertEquals(from.getSecond(), cal.get(Calendar.SECOND));
        assertEquals(UTC, cal.getTimeZone());
    }

    @Test
    void toCalendar_NullFrom_ThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> LocalTimeConversions.toCalendar(null, mockConverter));
    }

    @Test
    void toCalendar_NullConverter_ThrowsNullPointerException() {
        LocalTime now = LocalTime.now();
        assertThrows(NullPointerException.class, () -> LocalTimeConversions.toCalendar(now, null));
    }

    @Test
    void toCalendar_WrongType_ThrowsClassCastException() {
        assertThrows(ClassCastException.class, () -> LocalTimeConversions.toCalendar("13:45", mockConverter));
    }

    @Test
    void toCalendar_ConverterWithNullOptions_ThrowsNullPointerException() {
        when(mockConverter.getOptions()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> LocalTimeConversions.toCalendar(LocalTime.of(12, 0, 0), mockConverter));
    }

    @Test
    void toCalendar_ConverterOptionsWithNullTimeZone_ThrowsNullPointerException() {
        when(mockOptions.getTimeZone()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> LocalTimeConversions.toCalendar(LocalTime.of(12, 0, 0), mockConverter));
    }

    @Test
    void toCalendar_ConverterOptionsThrowsException_PropagatesException() {
        when(mockConverter.getOptions()).thenThrow(new IllegalStateException("boom"));
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> LocalTimeConversions.toCalendar(LocalTime.of(12, 0, 0), mockConverter));
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void toCalendar_UsesConverterSuppliedTimeZone() {
        TimeZone ny = TimeZone.getTimeZone("America/New_York");
        when(mockOptions.getTimeZone()).thenReturn(ny);
        LocalTime lt = LocalTime.of(10, 20, 30, 0);
        Calendar cal = LocalTimeConversions.toCalendar(lt, mockConverter);
        assertEquals("America/New_York", cal.getTimeZone().getID());
    }

    @Test
    void toCalendar_TimeZoneWithMinuteOffset_IsReflectedInCalendarId() {
        TimeZone offset = TimeZone.getTimeZone("GMT+05:30");
        when(mockOptions.getTimeZone()).thenReturn(offset);
        LocalTime lt = LocalTime.of(9, 15, 0, 0);
        Calendar cal = LocalTimeConversions.toCalendar(lt, mockConverter);
        assertEquals("GMT+05:30", cal.getTimeZone().getID());
        assertEquals(9, cal.get(Calendar.HOUR_OF_DAY));
        assertEquals(15, cal.get(Calendar.MINUTE));
        assertEquals(0, cal.get(Calendar.SECOND));
        assertEquals(0, cal.get(Calendar.MILLISECOND));
    }

    @Test
    void toCalendar_PartialTimeFields_MidHour() {
        LocalTime lt = LocalTime.of(0, 30, 15, 0);
        Calendar cal = LocalTimeConversions.toCalendar(lt, mockConverter);
        assertEquals(0, cal.get(Calendar.HOUR_OF_DAY));
        assertEquals(30, cal.get(Calendar.MINUTE));
        assertEquals(15, cal.get(Calendar.SECOND));
        assertEquals(0, cal.get(Calendar.MILLISECOND));
        assertEquals(UTC, cal.getTimeZone());
    }

    @Test
    void toCalendar_CalendarDateConsistency_WithCurrentUtcDay() {
        LocalTime lt = LocalTime.of(13, 0, 0, 0);
        Calendar cal = LocalTimeConversions.toCalendar(lt, mockConverter);
        Calendar nowUtc = Calendar.getInstance(UTC);
        assertEquals(nowUtc.get(Calendar.DAY_OF_MONTH), cal.get(Calendar.DAY_OF_MONTH), "Day of month should match current UTC day");
        assertEquals(nowUtc.get(Calendar.MONTH), cal.get(Calendar.MONTH));
        assertEquals(nowUtc.get(Calendar.YEAR), cal.get(Calendar.YEAR));
    }

    @Test
    void toCalendar_DistinctInstancesOnSuccessiveCalls() {
        TimeZone ny = TimeZone.getTimeZone("America/New_York");
        when(mockOptions.getTimeZone()).thenReturn(ny);
        LocalTime lt = LocalTime.of(10, 20, 30, 0);
        Calendar first = LocalTimeConversions.toCalendar(lt, mockConverter);
        Calendar second = LocalTimeConversions.toCalendar(lt, mockConverter);
        assertNotSame(first, second, "Each call must return a new Calendar instance");
        assertEquals(ny, first.getTimeZone());
        assertEquals(ny, second.getTimeZone());
    }
}
