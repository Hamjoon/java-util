package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;

/**
 * Tests for {@link CalendarConversions#toLocalDate(Object, Converter)}.
 */
public class CalendarConversions_toLocalDate_10_STest {

    @Test
    public void testToLocalDate() {
        // Arrange – a Calendar instance set to a known UTC date
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.clear();                     // clear all fields (including time)
        cal.set(2023, Calendar.MAY, 15); // year, month (0‑based), day
        Date dateFromCal = cal.getTime();

        // Arrange – a mock Converter (the method should not need to call it for these inputs)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – convert from Calendar
        LocalDate fromCalendar = CalendarConversions.toLocalDate(cal, mockConverter);
        // Act – convert from java.util.Date (which is essentially the same instant)
        LocalDate fromDate = CalendarConversions.toLocalDate(dateFromCal, mockConverter);
        // Act – convert from an already‑LocalDate instance
        LocalDate original = LocalDate.of(2022, 12, 31);
        LocalDate fromLocalDate = CalendarConversions.toLocalDate(original, mockConverter);

        // Assert – Calendar conversion yields the expected LocalDate
        assertEquals(LocalDate.of(2023, 5, 15), fromCalendar);
        // Assert – Date conversion yields the same LocalDate as the Calendar source
        assertEquals(LocalDate.of(2023, 5, 15), fromDate);
        // Assert – passing a LocalDate returns the same instance (or an equal one)
        assertEquals(original, fromLocalDate);

        // Verify that the mock Converter was never interacted with
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
