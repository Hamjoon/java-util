package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import org.mockito.ArgumentMatchers;

import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;

public class CalendarConversions_toLong_2_STest {

    @Test
    public void testToLong() {
        // -------------------------------------------------
        // 1) Calendar -> Long conversion (no delegation to Converter)
        // -------------------------------------------------
        // Use UTC to avoid daylight‑saving surprises
        TimeZone utc = TimeZone.getTimeZone("UTC");
        Calendar cal = new GregorianCalendar(utc);
        cal.clear();                         // clear all fields
        cal.set(2020, Calendar.JANUARY, 1, 0, 0, 0); // 2020‑01‑01T00:00:00Z
        long expectedMillis = cal.getTimeInMillis();

        // Mock Converter – it should NOT be invoked for Calendar objects
        Converter mockConverter = Mockito.mock(Converter.class);

        Long fromCalendar = CalendarConversions.toLong(cal, mockConverter);
        assertNotNull("Result should not be null for Calendar input", fromCalendar);
        assertEquals("Calendar should be converted to its epoch milliseconds",
                     expectedMillis, fromCalendar.longValue());

        // Verify that the mock was never used for the Calendar case
        Mockito.verifyNoInteractions(mockConverter);

        // -------------------------------------------------
        // 2) Non‑Calendar input should be delegated to the Converter
        // -------------------------------------------------
        // Prepare the mock to return a known Long when asked to convert a String
        String stringInput = "123456789";
        Long expectedLong = 123456789L;
        Mockito.when(mockConverter.convert(
                ArgumentMatchers.eq(stringInput),
                ArgumentMatchers.eq(Long.class)))
                .thenReturn(expectedLong);

        Long fromString = CalendarConversions.toLong(stringInput, mockConverter);
        assertNotNull("Result should not be null for String input", fromString);
        assertEquals("String should be delegated to Converter and return its value",
                     expectedLong, fromString);

        // Verify that the converter was called exactly once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(stringInput, Long.class);
        // No further interactions should have occurred
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
