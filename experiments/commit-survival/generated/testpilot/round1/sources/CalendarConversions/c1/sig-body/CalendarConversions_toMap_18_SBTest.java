package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.Map;
import java.util.TimeZone;

public class CalendarConversions_toMap_18_SBTest {

    @Test
    public void testToMap() {
        // Arrange – create a deterministic Calendar instance
        TimeZone utc = TimeZone.getTimeZone("UTC");
        Calendar cal = new GregorianCalendar(utc);
        cal.set(Calendar.YEAR, 2023);
        cal.set(Calendar.MONTH, Calendar.MARCH); // 0‑based, March = 2
        cal.set(Calendar.DAY_OF_MONTH, 15);
        cal.set(Calendar.HOUR_OF_DAY, 13);
        cal.set(Calendar.MINUTE, 45);
        cal.set(Calendar.SECOND, 30);
        cal.set(Calendar.MILLISECOND, 250);
        // Ensure fields are normalized
        cal.clear(Calendar.AM_PM);
        cal.clear(Calendar.HOUR);
        cal.clear(Calendar.ZONE_OFFSET);
        cal.clear(Calendar.DST_OFFSET);

        // Mock a Converter – CalendarConversions does not use it, but the signature requires it
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – invoke the method under test
        Map<String, Object> result = CalendarConversions.toMap(cal, mockConverter);

        // Assert – verify map contents
        assertNotNull("Result map should not be null", result);
        assertEquals("Map should contain exactly 4 entries", 4, result.size());

        // Expected values
        String expectedDate = "2023-03-15";
        String expectedTime = "13:45:30.250";
        String expectedZone = "UTC";
        long expectedEpoch = cal.getTimeInMillis();

        // Individual assertions
        assertEquals("Date entry mismatch", expectedDate, result.get(MapConversions.DATE));
        assertEquals("Time entry mismatch", expectedTime, result.get(MapConversions.TIME));
        assertEquals("Zone entry mismatch", expectedZone, result.get(MapConversions.ZONE));
        assertEquals("Epoch millis entry mismatch", expectedEpoch, result.get(MapConversions.EPOCH_MILLIS));

        // Hamcrest style verification (optional but demonstrates usage)
        assertThat(result, Matchers.hasEntry(MapConversions.DATE, expectedDate));
        assertThat(result, Matchers.hasEntry(MapConversions.TIME, expectedTime));
        assertThat(result, Matchers.hasEntry(MapConversions.ZONE, expectedZone));
        assertThat(result, Matchers.hasEntry(MapConversions.EPOCH_MILLIS, expectedEpoch));
    }
}
