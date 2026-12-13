package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CalendarConversions_toOffsetDateTime_Test {

    @Mock
    private Converter // Converter is not used by the method, but required by the signature
    mockConverter;

    /**
     * Calendar subclass that deliberately returns {@code null} for {@code getTimeZone()}.
     */
    private static final class NullTimeZoneCalendar extends GregorianCalendar {

        @Override
        public TimeZone getTimeZone() {
            return null;
        }
    }

    /**
     * Creates a {@link GregorianCalendar} for the given zone and date‑time components.
     */
    private static Calendar calendarOf(String zoneId, int year, int month, /* 1‑based */
    int day, int hour, int minute, int second, int milli) {
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone(zoneId));
        cal.setLenient(false);
        cal.set(year, month - 1, day, hour, minute, second);
        cal.set(Calendar.MILLISECOND, milli);
        return cal;
    }

    /**
     * Returns a {@link Calendar} that represents the *earlier* offset at a DST overlap.
     */
    private static Calendar calendarAtOverlap(String zoneId, int year, int month, int day, int hour, int minute, int second, boolean earlier) {
        ZoneId zid = ZoneId.of(zoneId);
        LocalDateTime ldt = LocalDateTime.of(year, month, day, hour, minute, second);
        ZonedDateTime zdt = earlier ? ZonedDateTime.ofLocal(ldt, zid, null).withEarlierOffsetAtOverlap() : ZonedDateTime.ofLocal(ldt, zid, null).withLaterOffsetAtOverlap();
        return GregorianCalendar.from(zdt);
    }

    /**
     * Calendar with a raw offset of +19 hours – exceeds {@link ZoneOffset} limits.
     */
    private static Calendar calendarWithHugeOffset() {
        // SimpleTimeZone expects offset in milliseconds.
        TimeZone tz = new SimpleTimeZone(19 * 60 * 60 * 1000, "GMT+19");
        Calendar cal = new GregorianCalendar(tz);
        cal.set(2023, Calendar.JANUARY, 1, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal;
    }

    /**
     * Verify that a Calendar in UTC is converted to an OffsetDateTime with a zero offset.
     */
    @Test
    void toOffsetDateTime_UtcCalendar_ReturnsCorrectOffsetDateTime() {
        // given
        Calendar utcCal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        utcCal.set(2022, Calendar.MARCH, 15, 12, 30, 45);
        // add some millis for completeness
        utcCal.set(Calendar.MILLISECOND, 123);
        // when
        OffsetDateTime result = CalendarConversions.toOffsetDateTime(utcCal, mockConverter);
        // then
        OffsetDateTime expected = utcCal.toInstant().atOffset(ZoneOffset.UTC);
        assertEquals(expected, result, "OffsetDateTime should match the instant with UTC offset");
    }

    /**
     * Verify that a Calendar with a non‑UTC time‑zone is converted to an OffsetDateTime that reflects the zone’s offset.
     */
    @Test
    void toOffsetDateTime_NonUtcCalendar_ReturnsCorrectOffsetDateTime() {
        // given – use a date where New York is on standard time (UTC‑05:00)
        TimeZone nyZone = TimeZone.getTimeZone("America/New_York");
        Calendar nyCal = new GregorianCalendar(nyZone);
        nyCal.set(2021, Calendar.JANUARY, 10, 8, 15, 0);
        nyCal.set(Calendar.MILLISECOND, 0);
        // when
        OffsetDateTime result = CalendarConversions.toOffsetDateTime(nyCal, mockConverter);
        // then
        // The expected offset for New York on 2021‑01‑10 is -05:00
        ZoneOffset expectedOffset = ZoneOffset.ofHours(-5);
        OffsetDateTime expected = nyCal.toInstant().atOffset(expectedOffset);
        assertEquals(expected, result, "OffsetDateTime should reflect New York standard offset (-05:00)");
    }

    /**
     * Verify that passing a non‑Calendar object results in a ClassCastException.
     */
    @Test
    void toOffsetDateTime_NonCalendarInput_ThrowsClassCastException() {
        // given
        Object notACalendar = "I am not a Calendar";
        // when / then
        assertThrows(ClassCastException.class, () -> CalendarConversions.toOffsetDateTime(notACalendar, mockConverter), "Method should throw ClassCastException when source is not a Calendar");
    }

    @Test
    @DisplayName("Positive whole‑hour offset (Asia/Tokyo +09:00)")
    void toOffsetDateTime_PositiveOffset_ReturnsCorrectOffsetDateTime() {
        Calendar tokyoCal = calendarOf("Asia/Tokyo", 2023, 6, 15, 9, 0, 0, 0);
        OffsetDateTime result = CalendarConversions.toOffsetDateTime(tokyoCal, mockConverter);
        ZoneOffset expectedOffset = ZoneOffset.ofHours(9);
        OffsetDateTime expected = tokyoCal.toInstant().atOffset(expectedOffset);
        assertEquals(expected, result);
    }

    @Test
    @DisplayName("Negative whole‑hour offset (America/Los_Angeles -08:00)")
    void toOffsetDateTime_NegativeOffset_ReturnsCorrectOffsetDateTime() {
        Calendar laCal = calendarOf("America/Los_Angeles", 2023, 12, 1, 15, 30, 0, 0);
        OffsetDateTime result = CalendarConversions.toOffsetDateTime(laCal, mockConverter);
        ZoneOffset expectedOffset = ZoneOffset.ofHours(-8);
        OffsetDateTime expected = laCal.toInstant().atOffset(expectedOffset);
        assertEquals(expected, result);
    }

    @Test
    @DisplayName("Non‑hour offset (Asia/Kathmandu +05:45)")
    void toOffsetDateTime_NonHourOffset_ReturnsCorrectOffsetDateTime() {
        Calendar kathmanduCal = calendarOf("Asia/Kathmandu", 2023, 3, 1, 12, 0, 0, 0);
        OffsetDateTime result = CalendarConversions.toOffsetDateTime(kathmanduCal, mockConverter);
        ZoneOffset expectedOffset = ZoneOffset.ofHoursMinutes(5, 45);
        OffsetDateTime expected = kathmanduCal.toInstant().atOffset(expectedOffset);
        assertEquals(expected, result);
    }

    @Test
    @DisplayName("DST transition – before fallback (EDT, -04:00)")
    void toOffsetDateTime_DstBeforeFallback_ReturnsEarlierOffset() {
        Calendar beforeCal = calendarAtOverlap("America/New_York", 2023, 11, 5, 1, 30, 0, true);
        OffsetDateTime result = CalendarConversions.toOffsetDateTime(beforeCal, mockConverter);
        // EDT
        ZoneOffset expectedOffset = ZoneOffset.ofHours(-4);
        OffsetDateTime expected = beforeCal.toInstant().atOffset(expectedOffset);
        assertEquals(expected, result);
    }

    @Test
    @DisplayName("DST transition – after fallback (EST, -05:00)")
    void toOffsetDateTime_DstAfterFallback_ReturnsLaterOffset() {
        Calendar afterCal = calendarAtOverlap("America/New_York", 2023, 11, 5, 1, 30, 0, false);
        OffsetDateTime result = CalendarConversions.toOffsetDateTime(afterCal, mockConverter);
        // EST
        ZoneOffset expectedOffset = ZoneOffset.ofHours(-5);
        OffsetDateTime expected = afterCal.toInstant().atOffset(expectedOffset);
        assertEquals(expected, result);
    }

    @Test
    @DisplayName("Epoch zero conversion (UTC)")
    void toOffsetDateTime_EpochZero_Utc() {
        Calendar epochCal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        epochCal.setTimeInMillis(0L);
        OffsetDateTime result = CalendarConversions.toOffsetDateTime(epochCal, mockConverter);
        OffsetDateTime expected = Instant.ofEpochMilli(0L).atOffset(ZoneOffset.UTC);
        assertEquals(expected, result);
    }

    @Test
    @DisplayName("Millisecond precision (UTC)")
    void toOffsetDateTime_MillisecondPrecision_Utc() {
        Calendar cal = calendarOf("UTC", 2023, 4, 5, 12, 34, 56, 789);
        OffsetDateTime result = CalendarConversions.toOffsetDateTime(cal, mockConverter);
        OffsetDateTime expected = cal.toInstant().atOffset(ZoneOffset.UTC);
        assertEquals(expected, result);
        assertEquals(789_000_000, result.getNano(), "Nanoseconds should reflect the 789 ms fraction");
    }

    @Test
    @DisplayName("Null source object → NullPointerException")
    void toOffsetDateTime_NullSource_ThrowsNPE() {
        assertThrows(NullPointerException.class, () -> CalendarConversions.toOffsetDateTime(null, mockConverter));
    }

    @Test
    @DisplayName("Invalid source type → ClassCastException")
    void toOffsetDateTime_InvalidSource_ThrowsClassCastException() {
        Object notACalendar = "I am not a Calendar";
        assertThrows(ClassCastException.class, () -> CalendarConversions.toOffsetDateTime(notACalendar, mockConverter));
    }

    @Test
    @DisplayName("Calendar with null TimeZone → NullPointerException")
    void toOffsetDateTime_NullTimeZone_ThrowsNPE() {
        Calendar cal = new NullTimeZoneCalendar();
        cal.set(2023, Calendar.JANUARY, 1, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        assertThrows(NullPointerException.class, () -> CalendarConversions.toOffsetDateTime(cal, mockConverter));
    }

    @Test
    @DisplayName("Offset beyond ZoneOffset limits → IllegalArgumentException")
    void toOffsetDateTime_OffsetBeyondLimits_ThrowsIllegalArgumentException() {
        Calendar cal = calendarWithHugeOffset();
        // The method computes ZoneOffset.ofTotalSeconds(...); this should throw.
        assertThrows(IllegalArgumentException.class, () -> CalendarConversions.toOffsetDateTime(cal, mockConverter));
    }
}
