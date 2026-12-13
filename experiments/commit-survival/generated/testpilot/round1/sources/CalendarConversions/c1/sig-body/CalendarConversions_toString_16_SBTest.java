package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.ArgumentCaptor;
import static org.mockito.Mockito.*;

import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.Date;
import java.util.TimeZone;

/**
 * Tests for {@link CalendarConversions#toString(Object, Converter)}.
 */
public class CalendarConversions_toString_16_SBTest {

    @Test
    public void testToString() {
        // Arrange: a known calendar instance (UTC) and a mock Converter
        Calendar calendar = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        calendar.set(2020, Calendar.JANUARY, 2, 3, 4, 5);
        calendar.set(Calendar.MILLISECOND, 0);
        Date expectedDate = calendar.getTime();

        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(any(Date.class), eq(String.class))).thenReturn("EXPECTED");

        // Act: invoke the method under test
        String result = CalendarConversions.toString(calendar, mockConverter);

        // Assert: the result is the string supplied by the mock
        assertEquals("EXPECTED", result);

        // Verify that the mock was called with the exact Date instance from the calendar
        ArgumentCaptor<Date> dateCaptor = ArgumentCaptor.forClass(Date.class);
        verify(mockConverter, times(1)).convert(dateCaptor.capture(), eq(String.class));
        assertEquals(expectedDate, dateCaptor.getValue());
    }
}
