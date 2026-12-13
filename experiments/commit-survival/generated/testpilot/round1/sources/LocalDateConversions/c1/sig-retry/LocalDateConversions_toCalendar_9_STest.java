package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.time.LocalDate;
import java.util.Calendar;

/**
 * Tests for {@link LocalDateConversions#toCalendar(Object, Converter)}.
 */
public class LocalDateConversions_toCalendar_9_STest {

    @Test
    public void testToCalendar() {
        // Arrange: a known LocalDate
        LocalDate localDate = LocalDate.of(2021, 12, 31);

        // Act: convert the LocalDate to a Calendar (provide a non‑null Converter instance)
        Converter converter = new Converter();               // <-- non‑null Converter to avoid NPE
        Calendar calendar = LocalDateConversions.toCalendar(localDate, converter);

        // Assert: the Calendar reflects the same date with time set to start of day
        assertNotNull("Resulting Calendar should not be null", calendar);
        assertEquals("Year should match", 2021, calendar.get(Calendar.YEAR));
        assertEquals("Month should match (Calendar months are zero‑based)", Calendar.DECEMBER, calendar.get(Calendar.MONTH));
        assertEquals("Day of month should match", 31, calendar.get(Calendar.DAY_OF_MONTH));

        // Time fields should be cleared (midnight)
        assertEquals("Hour of day should be zero", 0, calendar.get(Calendar.HOUR_OF_DAY));
        assertEquals("Minute should be zero", 0, calendar.get(Calendar.MINUTE));
        assertEquals("Second should be zero", 0, calendar.get(Calendar.SECOND));
        assertEquals("Millisecond should be zero", 0, calendar.get(Calendar.MILLISECOND));
    }
}
