package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.util.Calendar;
import java.util.Date;

import static org.junit.Assert.*;

public class Converter_convertToCalendar_18_SDTest {

    @Test
    public void testConvertToCalendar() {
        // 1. null input should return null
        assertNull("null input must return null", Converter.convertToCalendar(null));

        // 2. Passing a Calendar should return the same calendar (or an equal one)
        Calendar originalCal = Calendar.getInstance();
        originalCal.setTimeInMillis(1_600_000_000_000L); // fixed instant for reproducibility
        Calendar resultCal = Converter.convertToCalendar(originalCal);
        assertNotNull("Resulting Calendar must not be null", resultCal);
        // The converter may return the same instance or a new one with the same time.
        assertEquals("Converted Calendar must have the same time as the original",
                originalCal.getTimeInMillis(), resultCal.getTimeInMillis());

        // 3. Converting a java.util.Date should produce a Calendar with the same instant
        Date date = new Date(1_600_000_123_456L);
        Calendar fromDate = Converter.convertToCalendar(date);
        assertNotNull("Conversion from Date should not be null", fromDate);
        assertEquals("Calendar from Date must match Date's epoch millis",
                date.getTime(), fromDate.getTimeInMillis());

        // 4. Converting a Long (epoch milliseconds) should produce a Calendar with that instant
        Long epochMillis = 1_600_000_987_654L;
        Calendar fromLong = Converter.convertToCalendar(epochMillis);
        assertNotNull("Conversion from Long should not be null", fromLong);
        assertEquals("Calendar from Long must match the supplied epoch millis",
                epochMillis.longValue(), fromLong.getTimeInMillis());

        // 5. Converting a String that represents a date/time (ISO‑8601) should be parsed correctly.
        // The exact format accepted by Converter is implementation‑dependent; using a common ISO format.
        String isoString = "2020-09-13T12:34:56Z";
        Calendar fromString = Converter.convertToCalendar(isoString);
        assertNotNull("Conversion from ISO‑8601 String should not be null", fromString);
        // Expected epoch millis for the given ISO string (2020‑09‑13T12:34:56Z)
        long expectedMillis = 1_600_000_496_000L; // corrected value
        assertEquals("Calendar from String must match expected epoch millis",
                expectedMillis, fromString.getTimeInMillis());
    }
}
