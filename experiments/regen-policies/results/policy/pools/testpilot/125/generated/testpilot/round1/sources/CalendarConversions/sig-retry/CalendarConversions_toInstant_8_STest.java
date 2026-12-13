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

        // 2. Instant → Instant (pass‑through) – use a mock Converter to avoid ClassCastException
        Instant now = Instant.now();
        Converter instantPassThroughConverter = Mockito.mock(Converter.class);
        Mockito.when(instantPassThroughConverter.convert(now, Instant.class)).thenReturn(now);

        Instant fromInstant = CalendarConversions.toInstant(now, instantPassThroughConverter);
        assertSame("Passing an Instant should return the same instance", now, fromInstant);
        Mockito.verify(instantPassThroughConverter).convert(now, Instant.class);

        // 3. Fallback to supplied Converter for an unsupported type
        Object unknown = new Object();
        Converter fallbackConverter = Mockito.mock(Converter.class);
        Mockito.when(fallbackConverter.convert(unknown, Instant.class)).thenReturn(expected);

        Instant fromUnknown = CalendarConversions.toInstant(unknown, fallbackConverter);
        assertEquals("Converter should be used for unknown types", expected, fromUnknown);
        Mockito.verify(fallbackConverter).convert(unknown, Instant.class);
    }
}
