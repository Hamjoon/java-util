package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class Converter_convertToCalendar_20_SBTest {

    @Test
    public void testConvertToCalendar() {
        // null input should return null
        assertNull(Converter.convertToCalendar(null));

        // Convert from java.util.Date
        Date date = new Date(1672614245000L); // 2023-01-02T03:04:05Z
        Calendar calFromDate = Converter.convertToCalendar(date);
        assertNotNull(calFromDate);
        assertEquals(date.getTime(), calFromDate.getTimeInMillis());

        // Convert from Long (epoch milliseconds)
        Long epoch = 1672614245000L;
        Calendar calFromLong = Converter.convertToCalendar(epoch);
        assertNotNull(calFromLong);
        assertEquals(epoch.longValue(), calFromLong.getTimeInMillis());

        // Convert from ISO‑8601 String (UTC)
        String iso = "2023-01-02T03:04:05Z";
        Calendar calFromString = Converter.convertToCalendar(iso);
        assertNotNull(calFromString);
        assertEquals(2023, calFromString.get(Calendar.YEAR));
        assertEquals(Calendar.JANUARY, calFromString.get(Calendar.MONTH));
        assertEquals(2, calFromString.get(Calendar.DAY_OF_MONTH));
        assertEquals(3, calFromString.get(Calendar.HOUR_OF_DAY));
        assertEquals(4, calFromString.get(Calendar.MINUTE));
        assertEquals(5, calFromString.get(Calendar.SECOND));

        // Verify that the timezone is UTC (allowing for either "UTC" or "Etc/UTC" IDs)
        TimeZone tz = calFromString.getTimeZone();
        assertEquals(0, tz.getRawOffset());
        assertFalse(tz.useDaylightTime());

        // Convert from an existing Calendar (should preserve time and zone)
        Calendar original = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        original.set(2021, Calendar.DECEMBER, 31, 23, 59, 59);
        original.set(Calendar.MILLISECOND, 123);
        Calendar calFromCal = Converter.convertToCalendar(original);
        assertNotNull(calFromCal);
        assertEquals(original.getTimeInMillis(), calFromCal.getTimeInMillis());
        assertEquals(original.getTimeZone(), calFromCal.getTimeZone());
    }
}
