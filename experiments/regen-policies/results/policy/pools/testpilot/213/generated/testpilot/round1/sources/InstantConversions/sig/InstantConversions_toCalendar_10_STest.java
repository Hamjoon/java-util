package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Calendar;
import java.util.Date;
import java.time.Instant;

/**
 * Tests for {@link InstantConversions#toCalendar(Object, Converter)}.
 */
public class InstantConversions_toCalendar_10_STest {

    @Test
    public void testToCalendar() {
        // Create a mock Converter – the method under test does not need any conversion
        // logic for the types we are exercising, so a simple mock is sufficient.
        Converter converter = Mockito.mock(Converter.class);

        // --------------------------------------------------------------------
        // 1. Convert a java.util.Date to Calendar
        // --------------------------------------------------------------------
        long fixedEpochMillis = 1_633_072_800_000L; // 2021‑10‑01T00:00:00Z
        Date date = new Date(fixedEpochMillis);
        Calendar calFromDate = InstantConversions.toCalendar(date, converter);
        assertNotNull("Calendar should not be null when converting a Date", calFromDate);
        assertEquals("Calendar time should match the Date time",
                fixedEpochMillis, calFromDate.getTimeInMillis());

        // --------------------------------------------------------------------
        // 2. Convert a java.time.Instant to Calendar
        // --------------------------------------------------------------------
        Instant instant = Instant.ofEpochMilli(fixedEpochMillis);
        Calendar calFromInstant = InstantConversions.toCalendar(instant, converter);
        assertNotNull("Calendar should not be null when converting an Instant", calFromInstant);
        assertEquals("Calendar time should match the Instant epoch millis",
                fixedEpochMillis, calFromInstant.getTimeInMillis());

        // --------------------------------------------------------------------
        // 3. Pass an existing Calendar – should be returned unchanged (same instance)
        // --------------------------------------------------------------------
        Calendar originalCal = Calendar.getInstance();
        originalCal.setTimeInMillis(123_456_789L);
        Calendar calFromCalendar = InstantConversions.toCalendar(originalCal, converter);
        assertSame("When a Calendar is supplied, the same instance should be returned",
                originalCal, calFromCalendar);
    }
}
