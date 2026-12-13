package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.DateUtilities;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.*;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class MapConversions_toCalendar_22_SBTest {

    @Test
    public void testToCalendar() {
        // -------------------------------------------------
        // 1) Path: map contains EPOCH_MILLIS → delegate to Converter
        // -------------------------------------------------
        Converter converter = Mockito.mock(Converter.class);
        // stub getOptions() just in case (not used for this path)
        Converter.Options options = Mockito.mock(Converter.Options.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getZoneId()).thenReturn(ZoneId.of("UTC"));

        long epochMillis = 1609459200000L; // 2021‑01‑01T00:00:00Z
        Map<String, Object> epochMap = new HashMap<>();
        epochMap.put(MapConversions.EPOCH_MILLIS, epochMillis);

        Calendar expectedFromEpoch = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        expectedFromEpoch.setTimeInMillis(epochMillis);
        Mockito.when(converter.convert(epochMillis, Calendar.class)).thenReturn(expectedFromEpoch);

        Calendar fromEpoch = MapConversions.toCalendar(epochMap, converter);
        assertSame("When EPOCH_MILLIS is present the Calendar returned must be the one supplied by the Converter",
                expectedFromEpoch, fromEpoch);

        // -------------------------------------------------
        // 2) Path: map contains DATE, TIME and optional ZONE → build Calendar
        // -------------------------------------------------
        Map<String, Object> dateTimeMap = new HashMap<>();
        LocalDate localDate = LocalDate.of(2022, Month.MARCH, 15);
        LocalTime localTime = LocalTime.of(13, 45, 30, 123_000_000); // 123 ms
        String zoneString = "America/New_York";

        dateTimeMap.put(MapConversions.DATE, localDate);
        dateTimeMap.put(MapConversions.TIME, localTime);
        dateTimeMap.put(MapConversions.ZONE, zoneString);

        // Stub conversions used inside toCalendar
        Mockito.when(converter.convert(zoneString, ZoneId.class)).thenReturn(ZoneId.of(zoneString));
        Mockito.when(converter.convert(localDate, LocalDate.class)).thenReturn(localDate);
        Mockito.when(converter.convert(localTime, LocalTime.class)).thenReturn(localTime);

        Calendar fromDateTime = MapConversions.toCalendar(dateTimeMap, converter);

        // Build the expected Calendar using the same algorithm as the production code
        ZoneId zoneId = ZoneId.of(zoneString);
        ZonedDateTime zdt = ZonedDateTime.of(localDate, localTime, zoneId);
        Calendar expectedFromDateTime = Calendar.getInstance(TimeZone.getTimeZone(zoneId));
        expectedFromDateTime.set(Calendar.YEAR, zdt.getYear());
        expectedFromDateTime.set(Calendar.MONTH, zdt.getMonthValue() - 1);
        expectedFromDateTime.set(Calendar.DAY_OF_MONTH, zdt.getDayOfMonth());
        expectedFromDateTime.set(Calendar.HOUR_OF_DAY, zdt.getHour());
        expectedFromDateTime.set(Calendar.MINUTE, zdt.getMinute());
        expectedFromDateTime.set(Calendar.SECOND, zdt.getSecond());
        expectedFromDateTime.set(Calendar.MILLISECOND, zdt.getNano() / 1_000_000);
        expectedFromDateTime.getTime(); // force internal recompute (mirrors production code)

        // Verify that the resulting Calendar matches the expected one
        assertEquals("Year must match", expectedFromDateTime.get(Calendar.YEAR), fromDateTime.get(Calendar.YEAR));
        assertEquals("Month must match", expectedFromDateTime.get(Calendar.MONTH), fromDateTime.get(Calendar.MONTH));
        assertEquals("Day of month must match", expectedFromDateTime.get(Calendar.DAY_OF_MONTH), fromDateTime.get(Calendar.DAY_OF_MONTH));
        assertEquals("Hour must match", expectedFromDateTime.get(Calendar.HOUR_OF_DAY), fromDateTime.get(Calendar.HOUR_OF_DAY));
        assertEquals("Minute must match", expectedFromDateTime.get(Calendar.MINUTE), fromDateTime.get(Calendar.MINUTE));
        assertEquals("Second must match", expectedFromDateTime.get(Calendar.SECOND), fromDateTime.get(Calendar.SECOND));
        assertEquals("Millisecond must match", expectedFromDateTime.get(Calendar.MILLISECOND), fromDateTime.get(Calendar.MILLISECOND));
        assertEquals("Underlying epoch millis must match",
                expectedFromDateTime.getTimeInMillis(),
                fromDateTime.getTimeInMillis());
    }
}
