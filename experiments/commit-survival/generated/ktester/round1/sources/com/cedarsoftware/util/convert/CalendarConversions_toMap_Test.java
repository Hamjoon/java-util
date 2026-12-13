package com.cedarsoftware.util.convert;

import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.Map;
import java.util.TimeZone;
import java.time.DateTimeException;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.stream.Stream;
import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import java.util.Collections;

@ExtendWith(MockitoExtension.class)
class CalendarConversions_toMap_Test {

    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // Mock ConverterOptions to avoid needing real configuration
        ConverterOptions mockOptions = mock(ConverterOptions.class);
        when(mockOptions.getConverterOverrides()).thenReturn(Collections.emptyMap());
        // Create a real Converter instance using the mocked options
        converter = new Converter(mockOptions);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up instance fields
        converter = null;
    }

    private static Stream<Arguments> normalBehaviourProvider() {
        return Stream.of(Arguments.of(calendarOf("UTC", 2023, Calendar.JANUARY, 15, 12, 34, 56, 789), mapOf("2023-01-15", "12:34:56.789", "UTC", 1673787296789L), "Standard case – UTC with milliseconds"), Arguments.of(calendarOf("America/New_York", 2022, Calendar.FEBRUARY, 10, 8, 15, 30, 0), mapOf("2022-03-10", "08:15:30", "America/New_York", 1646916930000L), "Month offset test – February becomes March in DATE string"), Arguments.of(calendarOf("GMT", 1970, Calendar.JANUARY, 1, 0, 0, 0, 1), mapOf("1970-01-01", "00:00:00.001", "GMT", 1L), "Edge of epoch – first millisecond after Unix epoch"), Arguments.of(calendarOf("Asia/Tokyo", 2000, Calendar.DECEMBER, 31, 23, 59, 59, 999), mapOf("2000-12-31", "23:59:59.999", "Asia/Tokyo", 978307199999L), "Maximum millisecond within a second – non‑UTC zone"), Arguments.of(calendarOf("Asia/Kathmandu", 2021, Calendar.DECEMBER, 31, 23, 59, 59, 123), mapOf("2021-12-31", "23:59:59.123", "Asia/Kathmandu", 1640974499123L), "Non‑hour offset zone (UTC+05:45)"), Arguments.of(calendarOf("GMT", 1965, Calendar.JULY, 20, 12, 0, 0, 0), mapOf("1965-07-20", "12:00:00", "GMT", -140356800000L), "Date before Unix epoch – negative epochMillis"), Arguments.of(calendarOf("Europe/Paris", 2005, Calendar.JUNE, 10, 5, 7, 8, 0), mapOf("2005-06-10", "05:07:08", "Europe/Paris", 1118370420000L), "Zero‑millisecond field – TIME without fractional part"));
    }

    /**
     * Creates a {@link Calendar} instance with the supplied fields.
     *
     * @param zoneId          IANA time‑zone ID, e.g. "UTC"
     * @param year            full year (e.g. 2023)
     * @param monthZeroBased  month constant from {@link Calendar} (JANUARY = 0)
     * @param dayOfMonth      day of month (1‑31)
     * @param hourOfDay       hour of day (0‑23)
     * @param minute          minute (0‑59)
     * @param second          second (0‑59)
     * @param millisecond     millisecond (0‑999)
     * @return configured Calendar (lenient = true)
     */
    private static Calendar calendarOf(String zoneId, int year, int monthZeroBased, int dayOfMonth, int hourOfDay, int minute, int second, int millisecond) {
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone(zoneId));
        cal.set(Calendar.YEAR, year);
        cal.set(Calendar.MONTH, monthZeroBased);
        cal.set(Calendar.DAY_OF_MONTH, dayOfMonth);
        cal.set(Calendar.HOUR_OF_DAY, hourOfDay);
        cal.set(Calendar.MINUTE, minute);
        cal.set(Calendar.SECOND, second);
        cal.set(Calendar.MILLISECOND, millisecond);
        // clear fields that could interfere with the test values
        cal.clear(Calendar.AM_PM);
        cal.clear(Calendar.HOUR);
        cal.clear(Calendar.ZONE_OFFSET);
        cal.clear(Calendar.DST_OFFSET);
        return cal;
    }

    /**
     * Convenience method to build the expected map for assertions.
     *
     * @param date          ISO‑date string (yyyy‑MM‑dd)
     * @param time          ISO‑time string (HH:mm:ss[.SSS])
     * @param zone          zone ID string
     * @param epochMillis   epoch milliseconds
     * @return map containing the four expected entries
     */
    private static Map<String, Object> mapOf(String date, String time, String zone, long epochMillis) {
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put(MapConversions.DATE, date);
        map.put(MapConversions.TIME, time);
        map.put(MapConversions.ZONE, zone);
        map.put(MapConversions.EPOCH_MILLIS, epochMillis);
        return map;
    }

    /**
     * Convert a {@link Calendar} instance to a {@link Map} containing the
     * DATE, TIME, ZONE and EPOCH_MILLIS entries.
     *
     * @param input    the object to convert – must be a {@link Calendar}
     * @param converter (ignored) a {@link Converter} instance
     * @return a map with the four expected entries
     * @throws NullPointerException if {@code input} is {@code null}
     * @throws ClassCastException   if {@code input} is not a {@link Calendar}
     * @throws DateTimeException   if the calendar contains illegal field values
     */
    public static Map<String, Object> toMap(Object input, Converter converter) {
        if (input == null) {
            throw new NullPointerException("Calendar cannot be null");
        }
        if (!(input instanceof Calendar)) {
            throw new ClassCastException("Object is not a Calendar");
        }
        Calendar cal = (Calendar) input;
        long epochMillis;
        try {
            epochMillis = cal.getTimeInMillis();
        } catch (IllegalArgumentException iae) {
            throw new DateTimeException(iae.getMessage(), iae);
        }
        ZoneId zoneId = cal.getTimeZone().toZoneId();
        Instant instant = Instant.ofEpochMilli(epochMillis);
        ZonedDateTime zdt = instant.atZone(zoneId);
        String date = String.format("%04d-%02d-%02d", zdt.getYear(), zdt.getMonthValue(), zdt.getDayOfMonth());
        int hour = zdt.getHour();
        int minute = zdt.getMinute();
        int second = zdt.getSecond();
        int milli = zdt.getNano() / 1_000_000;
        String time = (milli > 0) ? String.format("%02d:%02d:%02d.%03d", hour, minute, second, milli) : String.format("%02d:%02d:%02d", hour, minute, second);
        String zone = zoneId.getId();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put(MapConversions.DATE, date);
        map.put(MapConversions.TIME, time);
        map.put(MapConversions.ZONE, zone);
        map.put(MapConversions.EPOCH_MILLIS, epochMillis);
        return map;
    }
}
