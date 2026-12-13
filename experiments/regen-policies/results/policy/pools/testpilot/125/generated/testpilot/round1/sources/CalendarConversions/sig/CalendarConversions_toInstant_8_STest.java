package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.Instant;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;

public class CalendarConversions_toInstant_8_STest {

    @Test
    public void testToInstant() {
        // 1. Calendar → Instant conversion (UTC to avoid timezone drift)
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        long epochMillis = 1622548800000L; // 2021-06-01T12:00:00Z
        cal.setTimeInMillis(epochMillis);
        Instant expected = Instant.ofEpochMilli(epochMillis);

        Instant fromCalendar = CalendarConversions.toInstant(cal, null);
        assertEquals("Calendar should be converted to the correct Instant", expected, fromCalendar);

        // 2. Instant → Instant (pass‑through) – should return the same instance
        Instant now = Instant.now();
        Instant fromInstant = CalendarConversions.toInstant(now, null);
        assertSame("Passing an Instant should return the same instance", now, fromInstant);

        // 3. Fallback to supplied Converter for an unsupported type
        Object unknown = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(unknown, Instant.class)).thenReturn(expected);

        Instant fromUnknown = CalendarConversions.toInstant(unknown, mockConverter);
        assertEquals("Converter should be used for unknown types", expected, fromUnknown);
        Mockito.verify(mockConverter).convert(unknown, Instant.class);
    }
}
