package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Calendar;
import java.util.Map;
import java.util.TimeZone;

public class CalendarConversions_toMap_18_SBTest {

    @Test
    public void testToMap() {
        // Arrange – create a Calendar with known fields and a UTC time‑zone
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.set(Calendar.YEAR, 2021);
        cal.set(Calendar.MONTH, Calendar.MARCH);          // zero‑based (2)
        cal.set(Calendar.DAY_OF_MONTH, 15);
        cal.set(Calendar.HOUR_OF_DAY, 13);
        cal.set(Calendar.MINUTE, 45);
        cal.set(Calendar.SECOND, 30);
        cal.set(Calendar.MILLISECOND, 123);

        // Act – invoke the method under test
        Map<String, Object> result = CalendarConversions.toMap(cal, Mockito.mock(Converter.class));

        // Assert – verify each entry matches the expected conversion
        String expectedDate = java.time.LocalDate.of(2021, Calendar.MARCH + 1, 15).toString();
        String expectedTime = java.time.LocalTime.of(13, 45, 30, 123_000_000).toString();
        String expectedZone = cal.getTimeZone().toZoneId().toString();
        Long   expectedEpoch = cal.getTimeInMillis();

        assertEquals("Date entry is incorrect", expectedDate, result.get(MapConversions.DATE));
        assertEquals("Time entry is incorrect", expectedTime, result.get(MapConversions.TIME));
        assertEquals("Zone entry is incorrect", expectedZone, result.get(MapConversions.ZONE));
        assertEquals("Epoch millis entry is incorrect", expectedEpoch, result.get(MapConversions.EPOCH_MILLIS));
    }
}
