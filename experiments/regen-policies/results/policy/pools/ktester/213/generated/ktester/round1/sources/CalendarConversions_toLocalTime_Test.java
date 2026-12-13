package com.cedarsoftware.util.convert;

import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;
import java.util.TimeZone;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.time.format.DateTimeParseException;

@ExtendWith(MockitoExtension.class)
class CalendarConversions_toLocalTime_Test {

    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // Use the default options – they are sufficient for the built‑in conversions
        converter = new Converter(new DefaultConverterOptions());
    }

    /**
     * Verify that a {@link Calendar} instance is converted to the correct {@link LocalTime}
     * respecting the calendar's time‑zone.
     */
    @Test
    void testCalendarToLocalTime() {
        // UTC‑5 / UTC‑4 (DST)
        TimeZone tz = TimeZone.getTimeZone("America/New_York");
        Calendar cal = Calendar.getInstance(tz);
        cal.clear();
        // 2023‑06‑15T14:30:45 in New York
        cal.set(2023, Calendar.JUNE, 15, 14, 30, 45);
        cal.set(Calendar.MILLISECOND, 123);
        LocalTime expected = LocalTime.of(14, 30, 45, 123_000_000);
        LocalTime actual = CalendarConversions.toLocalTime(cal, converter);
        assertEquals(expected, actual, "LocalTime extracted from Calendar should match the calendar fields");
    }

    /**
     * Verify conversion from a {@link java.util.Date} (which represents an instant) to {@link LocalTime}
     * using the system default zone. The test normalises the expected value using the same zone
     * to avoid flaky behaviour on machines with different default zones.
     */
    @Test
    void testDateToLocalTime() {
        // 2023‑01‑01T08:15:30.250Z
        java.util.Date date = new java.util.Date(1672556130250L);
        // Compute expected LocalTime in the default zone
        LocalTime expected = date.toInstant().atZone(ZoneId.systemDefault()).toLocalTime();
        LocalTime actual = CalendarConversions.toLocalTime(date, converter);
        assertEquals(expected, actual, "LocalTime derived from Date should reflect the default zone");
    }

    /**
     * Verify that a time string is parsed correctly.
     */
    @Test
    void testStringToLocalTime() {
        // maximum nanosecond precision
        String timeString = "23:59:59.999999999";
        LocalTime expected = LocalTime.of(23, 59, 59, 999_999_999);
        LocalTime actual = CalendarConversions.toLocalTime(timeString, converter);
        assertEquals(expected, actual);
    }

    /**
     * Verify conversion from a {@link Map} that follows the Converter's map‑to‑time convention.
     * The map contains the keys {@code hour}, {@code minute}, {@code second}, and {@code nano}.
     */
    @Test
    void testMapToLocalTime() {
        Map<String, Object> map = new HashMap<>();
        map.put("hour", 7);
        map.put("minute", 45);
        map.put("second", 12);
        // 0.5 seconds
        map.put("nano", 500_000_000);
        LocalTime expected = LocalTime.of(7, 45, 12, 500_000_000);
        LocalTime actual = CalendarConversions.toLocalTime(map, converter);
        assertEquals(expected, actual);
    }

    /**
     * Verify that a {@link java.time.LocalDateTime} is converted by extracting its time component.
     */
    @Test
    void testLocalDateTimeToLocalTime() {
        java.time.LocalDateTime ldt = java.time.LocalDateTime.of(2022, 12, 31, 22, 15, 30, 250_000_000);
        LocalTime expected = ldt.toLocalTime();
        LocalTime actual = CalendarConversions.toLocalTime(ldt, converter);
        assertEquals(expected, actual);
    }

    /**
     * Verify that a {@link java.time.OffsetDateTime} is converted correctly – the offset is ignored
     * when extracting the local time component.
     */
    @Test
    void testOffsetDateTimeToLocalTime() {
        java.time.OffsetDateTime odt = java.time.OffsetDateTime.of(2022, 12, 31, 5, 0, 0, 0, java.time.ZoneOffset.ofHours(-5));
        LocalTime expected = odt.toLocalTime();
        LocalTime actual = CalendarConversions.toLocalTime(odt, converter);
        assertEquals(expected, actual);
    }

    /**
     * String ISO Instant (UTC) – an instant string ending with 'Z' should be parsed
     * and the time component extracted.
     */
    @Test
    void testStringIsoInstantUtcToLocalTime() {
        String isoInstant = "2023-08-01T14:30:15Z";
        LocalTime expected = LocalTime.of(14, 30, 15);
        LocalTime actual = CalendarConversions.toLocalTime(isoInstant, converter);
        assertEquals(expected, actual, "ISO‑8601 instant with 'Z' should yield the UTC time component");
    }

    /**
     * Null source object – the conversion routine cannot derive a ZonedDateTime from null,
     * therefore a NullPointerException is expected.
     */
    @Test
    void testNullSourceObjectThrowsNPE() {
        assertThrows(NullPointerException.class, () -> CalendarConversions.toLocalTime(null, converter), "Passing null as the source should throw NullPointerException");
    }

    /**
     * Null converter – internal conversion logic requires a non‑null Converter.
     */
    @Test
    void testNullConverterThrowsNPE() {
        String isoInstant = "2023-08-01T14:30:15Z";
        assertThrows(NullPointerException.class, () -> CalendarConversions.toLocalTime(isoInstant, null), "Passing null as the Converter should throw NullPointerException");
    }

    /**
     * Invalid string format – a non‑parseable string should trigger a DateTimeParseException.
     */
    @Test
    void testInvalidStringFormatThrowsDateTimeParseException() {
        String badString = "not-a-date-time";
        assertThrows(DateTimeParseException.class, () -> CalendarConversions.toLocalTime(badString, converter), "Non‑parseable string should cause DateTimeParseException");
    }

    /**
     * Unsupported type Boolean – conversion to ZonedDateTime is not defined for Boolean,
     * thus an IllegalArgumentException is expected.
     */
    @Test
    void testUnsupportedBooleanThrowsIllegalArgumentException() {
        Boolean bool = Boolean.TRUE;
        assertThrows(IllegalArgumentException.class, () -> CalendarConversions.toLocalTime(bool, converter), "Boolean values are not convertible to ZonedDateTime and should throw IllegalArgumentException");
    }

    /**
     * Unsupported type LocalTime – the method expects something that can be turned into a
     * ZonedDateTime; a plain LocalTime cannot, so an IllegalArgumentException is expected.
     */
    @Test
    void testUnsupportedLocalTimeThrowsIllegalArgumentException() {
        LocalTime lt = LocalTime.of(12, 34, 56);
        assertThrows(IllegalArgumentException.class, () -> CalendarConversions.toLocalTime(lt, converter), "Direct LocalTime instances cannot be converted to ZonedDateTime and should throw IllegalArgumentException");
    }
}
