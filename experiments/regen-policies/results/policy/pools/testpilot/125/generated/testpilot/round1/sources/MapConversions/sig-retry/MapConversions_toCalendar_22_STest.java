package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.DateUtilities;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Calendar;
import java.util.Date;

import static org.junit.Assert.*;

public class MapConversions_toCalendar_22_STest {

    @Test
    public void testToCalendar() {
        // ---------- 1. Convert java.util.Date ----------
        Date date = new Date(1620000000000L); // a fixed epoch millis
        Calendar calFromDate = MapConversions.toCalendar(date, null);
        assertNotNull("Calendar should not be null when converting a Date", calFromDate);
        assertEquals("Calendar time should match the Date time", date.getTime(), calFromDate.getTimeInMillis());

        // ---------- 2. Convert ISO‑8601 String ----------
        String isoString = "2021-05-03T12:34:56Z";
        Calendar calFromString = MapConversions.toCalendar(isoString, null);
        assertNotNull("Calendar should not be null when converting a String", calFromString);
        Date parsedDate = DateUtilities.parseDate(isoString);
        assertEquals("Calendar time should match the parsed Date time", parsedDate.getTime(), calFromString.getTimeInMillis());

        // ---------- 3. Fallback to Converter for unknown type ----------
        Object unknown = new Object();
        Calendar expectedCal = Calendar.getInstance();
        expectedCal.setTimeInMillis(555_555L);

        Converter mockConverter = Mockito.mock(Converter.class);
        // Note: Converter.convert(Object source, Class<T> targetClass)
        Mockito.when(mockConverter.convert(Mockito.eq(unknown), Mockito.eq(Calendar.class)))
               .thenReturn(expectedCal);

        Calendar calFromUnknown = MapConversions.toCalendar(unknown, mockConverter);
        assertSame("When type is unknown, the Converter's result should be returned directly", expectedCal, calFromUnknown);
        Mockito.verify(mockConverter).convert(Mockito.eq(unknown), Mockito.eq(Calendar.class));
    }
}
