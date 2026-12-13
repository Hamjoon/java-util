package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;

public class CalendarConversions_toString_16_SUTest {

    @Test
    public void testToString() {
        // Arrange: create a known Calendar instance in UTC
        Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        calendar.clear(); // clear all fields
        calendar.set(2020, Calendar.JANUARY, 2, 3, 4, 5); // 2020-01-02 03:04:05
        Date expectedDate = calendar.getTime();

        // Mock a Converter that converts the Date to a specific String representation
        @SuppressWarnings("unchecked")
        Converter<String> mockConverter = (Converter<String>) Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.eq(expectedDate), Mockito.eq(String.class)))
               .thenReturn("2020-01-02T03:04:05Z");

        // Act: invoke the method under test
        String result = CalendarConversions.toString(calendar, mockConverter);

        // Assert: verify the conversion result and interaction with the mock
        assertEquals("2020-01-02T03:04:05Z", result);
        Mockito.verify(mockConverter).convert(expectedDate, String.class);
    }
}
