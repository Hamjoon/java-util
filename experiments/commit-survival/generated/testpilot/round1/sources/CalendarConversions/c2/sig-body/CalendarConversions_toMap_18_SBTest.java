package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;
import java.util.Map;
import java.util.TimeZone;
import java.time.LocalDate;
import java.time.LocalTime;

public class CalendarConversions_toMap_18_SBTest {

    @Test
    public void testToMap() {
        // Arrange: create a Calendar with known values and UTC time zone
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.set(Calendar.YEAR, 2021);
        cal.set(Calendar.MONTH, Calendar.MARCH); // zero‑based (2)
        cal.set(Calendar.DAY_OF_MONTH, 15);
        cal.set(Calendar.HOUR_OF_DAY, 13);
        cal.set(Calendar.MINUTE, 45);
        cal.set(Calendar.SECOND, 30);
        cal.set(Calendar.MILLISECOND, 123);
        // Ensure the calendar is in a consistent state
        cal.clear(Calendar.AM_PM);
        cal.clear(Calendar.HOUR);
        cal.clear(Calendar.ZONE_OFFSET);
        cal.clear(Calendar.DST_OFFSET);

        // Act: invoke the method under test
        Map<String, Object> result = CalendarConversions.toMap(cal, (Converter) null);

        // Assert: verify map contents
        assertNotNull("Result map should not be null", result);
        assertEquals("Map should contain exactly 4 entries", 4, result.size());

        String expectedDate = LocalDate.of(2021, cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH)).toString();
        String expectedTime = LocalTime.of(
                cal.get(Calendar.HOUR_OF_DAY),
                cal.get(Calendar.MINUTE),
                cal.get(Calendar.SECOND),
                cal.get(Calendar.MILLISECOND) * 1_000_000
        ).toString();
        String expectedZone = cal.getTimeZone().toZoneId().toString();
        long expectedEpoch = cal.getTimeInMillis();

        assertEquals("DATE entry mismatch", expectedDate, result.get(MapConversions.DATE));
        assertEquals("TIME entry mismatch", expectedTime, result.get(MapConversions.TIME));
        assertEquals("ZONE entry mismatch", expectedZone, result.get(MapConversions.ZONE));
        assertEquals("EPOCH_MILLIS entry mismatch", expectedEpoch, result.get(MapConversions.EPOCH_MILLIS));
    }
}
