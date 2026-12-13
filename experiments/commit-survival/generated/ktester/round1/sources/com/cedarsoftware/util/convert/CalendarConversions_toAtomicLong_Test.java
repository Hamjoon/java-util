package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Calendar;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.TimeZone;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CalendarConversions_toAtomicLong_Test {

    @Mock
    private Converter // not used by the method, but required by signature
    mockConverter;

    private Calendar calendar;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a deterministic Calendar instance for the simple sanity test.
        calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        // 2021‑04‑01T12:45:45.123Z
        calendar.setTimeInMillis(1_617_283_945_123L);
    }

    private static Stream<Arguments> validCalendarProvider() {
        TimeZone utc = TimeZone.getTimeZone("UTC");
        // 2023‑01‑15T12:34:56.789Z
        Calendar cal2023 = new GregorianCalendar(utc);
        cal2023.setTimeInMillis(1673789696789L);
        // Unix epoch (0)
        Calendar epochZero = new GregorianCalendar(utc);
        epochZero.setTimeInMillis(0L);
        // Pre‑epoch: 1965‑07‑20T15:30:00.000Z → -147307800000 ms
        Calendar preEpoch = new GregorianCalendar(utc);
        preEpoch.setTimeInMillis(-147_307_800_000L);
        // Maximum long value as epoch milliseconds
        Calendar maxEpoch = new GregorianCalendar(utc);
        maxEpoch.setTimeInMillis(Long.MAX_VALUE);
        return Stream.of(arguments("Valid conversion – 2023‑01‑15T12:34:56.789Z", cal2023, 1_673_789_696_789L), arguments("Epoch zero conversion", epochZero, 0L), arguments("Pre‑epoch conversion (1965‑07‑20T15:30:00Z)", preEpoch, -147_307_800_000L), arguments("Maximum epoch conversion (Long.MAX_VALUE)", maxEpoch, Long.MAX_VALUE));
    }

    private static Stream<Arguments> nonCalendarProvider() {
        // a plain java.util.Date
        Date date = new Date(1673789696789L);
        String str = "2023-01-15";
        return Stream.of(arguments("Non‑Calendar input – java.util.Date", date), arguments("Non‑Calendar input – String", str));
    }

    @Test
    void toAtomicLong_returnsAtomicLongWithCorrectValue() {
        // given
        Object from = calendar;
        // when
        AtomicLong result = CalendarConversions.toAtomicLong(from, mockConverter);
        // then
        assertNotNull(result, "Result should not be null");
        assertEquals(calendar.getTime().getTime(), result.get(), "AtomicLong value must match Calendar epoch milliseconds");
    }

    @Test
    void toAtomicLong_nullInput_throwsNullPointerException() {
        // given
        Object from = null;
        // when / then
        assertThrows(NullPointerException.class, () -> CalendarConversions.toAtomicLong(from, mockConverter), "Passing null should result in NullPointerException");
    }

    @Test
    void toAtomicLong_invalidType_throwsClassCastException() {
        // given
        Object from = "not a calendar";
        // when / then
        assertThrows(ClassCastException.class, () -> CalendarConversions.toAtomicLong(from, mockConverter), "Passing a non‑Calendar object should result in ClassCastException");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("validCalendarProvider")
    void toAtomicLong_validCalendars(String description, Calendar cal, long expectedEpochMillis) {
        // when
        AtomicLong result = CalendarConversions.toAtomicLong(cal, mockConverter);
        // then
        assertNotNull(result);
        assertEquals(expectedEpochMillis, result.get(), "AtomicLong value must equal the expected epoch milliseconds");
    }

    @Test
    void toAtomicLong_converterIgnored_nonNullConverter() {
        // given – same calendar as the first valid case
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        // 2023‑01‑15T12:34:56.789Z
        cal.setTimeInMillis(1673789696789L);
        // when – pass the mockConverter (non‑null)
        AtomicLong result = CalendarConversions.toAtomicLong(cal, mockConverter);
        // then
        assertEquals(1_673_789_696_789L, result.get(), "Result must be identical regardless of the Converter argument");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("nonCalendarProvider")
    void toAtomicLong_nonCalendarInputs(String description, Object nonCalendar) {
        // when / then
        assertThrows(ClassCastException.class, () -> CalendarConversions.toAtomicLong(nonCalendar, mockConverter), description);
    }

    @Test
    void toAtomicLong_calendarWithNullDate_throwsNullPointerException() {
        // given – a Mockito mock Calendar that returns null from getTime()
        Calendar nullDateCalendar = mock(Calendar.class);
        when(nullDateCalendar.getTime()).thenReturn(null);
        // when / then
        assertThrows(NullPointerException.class, () -> CalendarConversions.toAtomicLong(nullDateCalendar, mockConverter), "Calendar#getTime() returning null should cause NullPointerException");
    }
}
