package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.TimeZone;

public class MapConversions_toCalendar_22_STest {

    @Test
    public void testToCalendar() {
        // -------------------------------------------------
        // 1. Verify conversion of a java.util.Date wrapped in a Map (no Converter use)
        // -------------------------------------------------
        Date date = new Date(123_456_789L);
        Converter mockConverter = Mockito.mock(Converter.class);

        // MapConversions expects a Map for non‑Calendar sources, so we wrap the Date in a Map.
        Map<String, Object> dateMap = new HashMap<>();
        dateMap.put("time", date.getTime());

        Calendar calFromDate = MapConversions.toCalendar(dateMap, mockConverter);
        assertNotNull("Calendar should not be null for Date input wrapped in a Map", calFromDate);
        assertEquals("Calendar time must match the Date time", date.getTime(), calFromDate.getTimeInMillis());

        // Converter must not be invoked for the Map‑based Date handling
        Mockito.verify(mockConverter, Mockito.never()).convert(Mockito.any(), Mockito.any());

        // -------------------------------------------------
        // 2. Verify conversion of an arbitrary object via the Converter
        // -------------------------------------------------
        // Prepare a Calendar that the mock Converter will return
        Calendar expectedCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        expectedCal.clear();
        expectedCal.set(2020, Calendar.JANUARY, 1, 0, 0, 0); // 2020-01-01T00:00:00Z

        // Configure the mock to return the prepared Calendar when asked to convert a String
        String stringInput = "2020-01-01T00:00:00Z";
        Mockito.when(mockConverter.convert(stringInput, Calendar.class)).thenReturn(expectedCal);

        Calendar calFromString = MapConversions.toCalendar(stringInput, mockConverter);
        assertNotNull("Calendar should not be null for String input", calFromString);
        // The method should return exactly the Calendar supplied by the mock
        assertSame("Returned Calendar must be the one provided by the Converter", expectedCal, calFromString);

        // Verify that the mock Converter was called exactly once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(stringInput, Calendar.class);
    }
}
