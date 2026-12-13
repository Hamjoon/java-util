package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class MapConversions_toCalendar_24_STest {

    @Test
    public void testToCalendar() throws ParseException {
        // -------------------------------------------------
        // Arrange – a mock Converter that can turn a specific
        // String into a Date (the other conversions are not used)
        // -------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssX");
        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
        Date parsedDate = sdf.parse("2020-01-01T00:00:00Z");

        // The MapConversions implementation will ask the converter to
        // convert the raw String value (found under the key "value")
        // into a Date.
        Mockito.when(mockConverter.convert(Mockito.eq("2020-01-01T00:00:00Z"),
                                            Mockito.eq(Date.class)))
               .thenReturn(parsedDate);

        // -------------------------------------------------
        // 1. Pass a Map that contains a Calendar's timeInMillis – should be wrapped in a new Calendar
        // -------------------------------------------------
        Calendar originalCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        originalCal.setTimeInMillis(1_600_000_000_000L);
        Map<String, Object> mapFromCal = new HashMap<>();
        mapFromCal.put("timeInMillis", originalCal.getTimeInMillis());

        Calendar resultCalFromCalMap = MapConversions.toCalendar(mapFromCal, mockConverter);
        assertNotNull(resultCalFromCalMap);
        assertEquals(originalCal.getTimeInMillis(), resultCalFromCalMap.getTimeInMillis());

        // -------------------------------------------------
        // 2. Pass a Map that contains a java.util.Date's timeInMillis – should be wrapped in a Calendar
        // -------------------------------------------------
        Date date = new Date(1_600_000_123_456L);
        Map<String, Object> mapFromDate = new HashMap<>();
        mapFromDate.put("timeInMillis", date.getTime());

        Calendar resultCalFromDateMap = MapConversions.toCalendar(mapFromDate, mockConverter);
        assertNotNull(resultCalFromDateMap);
        assertEquals(date.getTime(), resultCalFromDateMap.getTimeInMillis());

        // -------------------------------------------------
        // 3. Pass a Map that contains a Long (epoch millis) – should be wrapped in a Calendar
        // -------------------------------------------------
        Long epoch = 1_600_000_987_654L;
        Map<String, Object> mapFromLong = new HashMap<>();
        mapFromLong.put("timeInMillis", epoch);

        Calendar resultCalFromLongMap = MapConversions.toCalendar(mapFromLong, mockConverter);
        assertNotNull(resultCalFromLongMap);
        assertEquals(epoch.longValue(), resultCalFromLongMap.getTimeInMillis());

        // -------------------------------------------------
        // 4. Pass a Map that contains a String that the mock Converter knows how to turn into a Date
        // -------------------------------------------------
        Map<String, Object> mapFromString = new HashMap<>();
        mapFromString.put("value", "2020-01-01T00:00:00Z");

        Calendar resultCalFromStringMap = MapConversions.toCalendar(mapFromString, mockConverter);
        assertNotNull(resultCalFromStringMap);
        assertEquals(parsedDate.getTime(), resultCalFromStringMap.getTimeInMillis());

        // Verify that the mock Converter was asked to convert the String to a Date
        Mockito.verify(mockConverter).convert(Mockito.eq("2020-01-01T00:00:00Z"), Mockito.eq(Date.class));

        // -------------------------------------------------
        // 5. Pass null – should return null
        // -------------------------------------------------
        Calendar resultFromNull = MapConversions.toCalendar(null, mockConverter);
        assertNull(resultFromNull);
    }
}
