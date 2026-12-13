package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import java.time.ZoneId;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.Date;

public class CalendarConversions_toString_16_STest {

    @Test
    public void testToString() {
        // Prepare a deterministic Calendar instance
        Calendar cal = new GregorianCalendar();
        cal.setLenient(false);
        cal.clear(); // clear all fields
        cal.set(2023, Calendar.MARCH, 15, 12, 30, 45); // 2023-03-15T12:30:45
        Date expectedDate = cal.getTime();

        // Mock a Converter and its options that will be called by CalendarConversions.toString
        @SuppressWarnings("unchecked")
        Converter mockConverter = mock(Converter.class);
        ConverterOptions mockOptions = mock(ConverterOptions.class);

        // The CalendarConversions implementation accesses converter.getOptions().getZoneId()
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getZoneId()).thenReturn(ZoneId.systemDefault());

        // Stub the conversion of the Date to a String
        when(mockConverter.convert(expectedDate, String.class)).thenReturn("2023-03-15T12:30:45");

        // Call the method under test
        String result = CalendarConversions.toString(cal, mockConverter);

        // Verify that the converter was invoked with the correct Date instance
        verify(mockConverter, times(1)).convert(expectedDate, String.class);

        // Assert that the returned string matches the mock's response
        assertEquals("2023-03-15T12:30:45", result);

        // Additional sanity check: passing a non‑Calendar object should return null
        assertNull(CalendarConversions.toString("not a calendar", mockConverter));
    }
}
