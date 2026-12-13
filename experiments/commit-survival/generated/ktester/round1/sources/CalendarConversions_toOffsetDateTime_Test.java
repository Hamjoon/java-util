package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.time.*;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class CalendarConversions_toOffsetDateTime_Test {

    @Mock
    private Converter // Converter is not used by the method but required by the signature
    mockConverter;

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions after each test
        reset(mockConverter);
    }

    /**
     * Creates a Calendar in the given zone and sets the supplied epoch‑millis.
     */
    private static Calendar calendarWithEpoch(String zoneId, long epochMilli) {
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone(zoneId));
        cal.setTimeInMillis(epochMilli);
        return cal;
    }

    /**
     * Creates a Calendar in the given zone and sets the supplied wall‑clock fields.
     */
    private static Calendar calendarWithLocalFields(String zoneId, int year, int monthZeroBased, int day, int hour, int minute, int second, int milli) {
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone(zoneId));
        cal.set(year, monthZeroBased, day, hour, minute, second);
        cal.set(Calendar.MILLISECOND, milli);
        return cal;
    }

    private static Stream<Arguments> validCalendarProvider() {
        return Stream.of(// UTC – simple case
        arguments("UTC calendar – 2023‑01‑01T12:34:56Z", calendarWithEpoch("UTC", 1672571696000L), "2023-01-01T12:34:56Z"), // Positive offset +05:30 (Asia/Kolkata)
        arguments("Asia/Kolkata (+05:30) – same instant", calendarWithEpoch("Asia/Kolkata", 1672571696000L), "2023-01-01T18:04:56+05:30"), // Negative offset –05:00 (America/New_York, standard time)
        arguments("America/New_York (‑05:00) – same instant", calendarWithEpoch("America/New_York", 1672571696000L), "2023-01-01T07:34:56-05:00"), // Pacific Standard Time (‑08:00) – local time 2023‑07‑01T00:00:00
        arguments("America/Los_Angeles PST – local midnight 2023‑07‑01", calendarWithLocalFields("America/Los_Angeles", 2023, Calendar.JULY, 1, 0, 0, 0, 0), "2023-07-01T00:00:00-08:00"), // Unusual offset +12:45 (Pacific/Chatham)
        arguments("Pacific/Chatham (+12:45) – same instant", calendarWithEpoch("Pacific/Chatham", 1672571696000L), "2023-01-02T01:19:56+12:45"), // Unusual offset -03:30 (America/St_Johns)
        arguments("America/St_Johns (‑03:30) – same instant", calendarWithEpoch("America/St_Johns", 1672571696000L), "2023-01-01T09:04:56-03:30"), // Millisecond precision – UTC
        arguments("UTC with milliseconds", calendarWithEpoch("UTC", 1672571696789L), "2023-01-01T12:34:56.789Z"), // Millisecond precision – Asia/Tokyo (+09:00)
        arguments("Asia/Tokyo with milliseconds", calendarWithEpoch("Asia/Tokyo", 1678924799999L), "2023-03-15T23:59:59.999+09:00"));
    }

    private static Stream<Arguments> dstTransitionProvider() {
        return Stream.of(// US spring‑forward gap – 2023‑03‑12 02:30 local does not exist, Calendar normalises to 03:30‑04:00
        arguments("America/New_York spring‑forward gap", // epoch for 2023‑03‑12T03:30‑04:00
        calendarWithEpoch("America/New_York", 1678606200000L), "2023-03-12T03:30:00-04:00"), // Europe fall‑back – second occurrence (standard time +01:00)
        arguments("Europe/Berlin fall‑back overlap", // epoch for 2023‑10‑29T02:30+01:00
        calendarWithEpoch("Europe/Berlin", 1698541800000L), "2023-10-29T02:30:00+01:00"));
    }

    private static Stream<Arguments> preEpochProvider() {
        return Stream.of(arguments("UTC pre‑epoch date", // 1960‑07‑04T12:00:00Z
        calendarWithEpoch("UTC", -315619200000L), "1960-07-04T12:00:00Z"), arguments("America/Los_Angeles pre‑epoch date", // same instant, offset -07:00
        calendarWithEpoch("America/Los_Angeles", -315619200000L), // note: Calendar stores the instant; OffsetDateTime reflects local offset
        "1960-07-04T05:00:00-07:00"));
    }

    @Test
    void toOffsetDateTime_UtcZone_ReturnsCorrectOffsetDateTime() {
        // given
        Calendar calendar = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        // 2022-01-01T12:34:56Z
        calendar.setTimeInMillis(1_640_995_696_000L);
        // when
        OffsetDateTime result = CalendarConversions.toOffsetDateTime(calendar, mockConverter);
        // then
        OffsetDateTime expected = calendar.toInstant().atOffset(ZoneOffset.ofTotalSeconds(calendar.getTimeZone().getOffset(calendar.getTimeInMillis()) / 1000));
        assertEquals(expected, result);
    }

    @Test
    void toOffsetDateTime_EasternZone_ReturnsCorrectOffsetDateTime() {
        // given – a date that falls in standard time (no DST) for New York
        Calendar calendar = new GregorianCalendar(TimeZone.getTimeZone("America/New_York"));
        // 2022-01-01T12:34:56Z
        calendar.setTimeInMillis(1_640_995_696_000L);
        // when
        OffsetDateTime result = CalendarConversions.toOffsetDateTime(calendar, mockConverter);
        // then
        OffsetDateTime expected = calendar.toInstant().atOffset(ZoneOffset.ofTotalSeconds(calendar.getTimeZone().getOffset(calendar.getTimeInMillis()) / 1000));
        assertEquals(expected, result);
    }

    @Test
    void toOffsetDateTime_NonCalendarInput_ThrowsClassCastException() {
        // given
        Object notACalendar = new Object();
        // when / then
        assertThrows(ClassCastException.class, () -> CalendarConversions.toOffsetDateTime(notACalendar, mockConverter));
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validCalendarProvider")
    void toOffsetDateTime_ValidCalendars(String description, Calendar calendar, String expectedIso) {
        // when
        OffsetDateTime result = CalendarConversions.toOffsetDateTime(calendar, mockConverter);
        // then
        OffsetDateTime expected = OffsetDateTime.parse(expectedIso);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] DST transition – {0}")
    @MethodSource("dstTransitionProvider")
    void toOffsetDateTime_DstTransitions(String description, Calendar calendar, String expectedIso) {
        OffsetDateTime result = CalendarConversions.toOffsetDateTime(calendar, mockConverter);
        OffsetDateTime expected = OffsetDateTime.parse(expectedIso);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] Pre‑epoch – {0}")
    @MethodSource("preEpochProvider")
    void toOffsetDateTime_PreEpochDates(String description, Calendar calendar, String expectedIso) {
        OffsetDateTime result = CalendarConversions.toOffsetDateTime(calendar, mockConverter);
        OffsetDateTime expected = OffsetDateTime.parse(expectedIso);
        assertEquals(expected, result, description);
    }

    @Test
    void toOffsetDateTime_NullInput_ThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> CalendarConversions.toOffsetDateTime(null, mockConverter));
    }

    @Test
    void toOffsetDateTime_NonNullConverter_DoesNotAffectResult() {
        // a real mock (non‑null) is sufficient – the method never calls it
        Converter dummy = mock(Converter.class);
        // 2023‑05‑01T08:15:30Z
        Calendar calendar = calendarWithEpoch("UTC", 1682915730000L);
        OffsetDateTime result = CalendarConversions.toOffsetDateTime(calendar, dummy);
        OffsetDateTime expected = OffsetDateTime.parse("2023-05-01T08:15:30Z");
        assertEquals(expected, result);
    }

    @Test
    void toOffsetDateTime_NonCalendarInput_ThrowsClassCastException_Existing() {
        Object notACalendar = new Object();
        assertThrows(ClassCastException.class, () -> CalendarConversions.toOffsetDateTime(notACalendar, mockConverter));
    }
}
