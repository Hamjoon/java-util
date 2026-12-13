package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDate;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;
import org.mockito.Mockito;

public class CalendarConversions_toLocalDate_10_STest {

    @Test
    public void testToLocalDate() {
        // Arrange: create a Calendar set to a known date (UTC to avoid timezone side‑effects)
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        cal.set(2022, Calendar.MARCH, 15, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);

        // Act: invoke the static conversion method (converter is not needed for Calendar → LocalDate)
        LocalDate result = CalendarConversions.toLocalDate(cal, Mockito.mock(Converter.class));

        // Assert: the resulting LocalDate matches the calendar's date fields
        assertEquals(LocalDate.of(2022, 3, 15), result);
    }
}
