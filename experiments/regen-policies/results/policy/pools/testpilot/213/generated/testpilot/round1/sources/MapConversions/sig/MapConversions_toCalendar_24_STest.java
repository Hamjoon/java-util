package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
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

        Mockito.when(mockConverter.convert(Mockito.eq("2020-01-01T00:00:00Z"),
                                            Mockito.eq(Date.class)))
               .thenReturn(parsedDate);

        // -------------------------------------------------
        // 1. Pass a Calendar – should be returned unchanged (identity)
        // -------------------------------------------------
        Calendar originalCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        originalCal.setTimeInMillis(1_600_000_000_000L);
        Calendar resultCalFromCal = MapConversions.toCalendar(originalCal, mockConverter);
        assertSame("When a Calendar is supplied it should be returned unchanged", originalCal, resultCalFromCal);

        // -------------------------------------------------
        // 2. Pass a java.util.Date – should be wrapped in a new Calendar
        // -------------------------------------------------
        Date date = new Date(1_600_000_123_456L);
        Calendar resultCalFromDate = MapConversions.toCalendar(date, mockConverter);
        assertNotNull(resultCalFromDate);
        assertEquals(date.getTime(), resultCalFromDate.getTimeInMillis());

        // -------------------------------------------------
        // 3. Pass a Long (epoch millis) – should be wrapped in a Calendar
        // -------------------------------------------------
        Long epoch = 1_600_000_987_654L;
        Calendar resultCalFromLong = MapConversions.toCalendar(epoch, mockConverter);
        assertNotNull(resultCalFromLong);
        assertEquals(epoch.longValue(), resultCalFromLong.getTimeInMillis());

        // -------------------------------------------------
        // 4. Pass a String that the mock Converter knows how to turn into a Date
        // -------------------------------------------------
        Calendar resultCalFromString = MapConversions.toCalendar("2020-01-01T00:00:00Z", mockConverter);
        assertNotNull(resultCalFromString);
        assertEquals(parsedDate.getTime(), resultCalFromString.getTimeInMillis());

        // Verify that the mock Converter was asked to convert the String to a Date
        Mockito.verify(mockConverter).convert(Mockito.eq("2020-01-01T00:00:00Z"), Mockito.eq(Date.class));

        // -------------------------------------------------
        // 5. Pass null – should return null
        // -------------------------------------------------
        Calendar resultFromNull = MapConversions.toCalendar(null, mockConverter);
        assertNull(resultFromNull);
    }
}
