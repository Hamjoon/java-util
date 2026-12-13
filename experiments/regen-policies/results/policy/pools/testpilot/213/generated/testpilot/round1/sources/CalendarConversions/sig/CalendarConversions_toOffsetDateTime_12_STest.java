package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Calendar;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class CalendarConversions_toOffsetDateTime_12_STest {

    @Test
    public void testToOffsetDateTime() {
        // ---------- 1. Calendar conversion (no Converter interaction) ----------
        // 2021‑01‑01T00:00:00Z in milliseconds since epoch
        long epochMillis = 1609459200000L;
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(epochMillis);

        // Mock Converter – should NOT be used for Calendar input
        Converter mockConverter = Mockito.mock(Converter.class);

        OffsetDateTime fromCalendar = CalendarConversions.toOffsetDateTime(cal, mockConverter);
        OffsetDateTime expectedFromCalendar = OffsetDateTime.ofInstant(Instant.ofEpochMilli(epochMillis), ZoneOffset.UTC);

        assertEquals("OffsetDateTime derived from Calendar does not match expected value",
                expectedFromCalendar, fromCalendar);
        // Verify that the mock Converter was never called
        Mockito.verifyZeroInteractions(mockConverter);

        // ---------- 2. Fallback conversion using Converter ----------
        Object unknownObject = new Object();
        OffsetDateTime expectedFallback = OffsetDateTime.now();

        // Configure the mock to return the expected value when called
        Mockito.when(mockConverter.convert(Mockito.eq(unknownObject), Mockito.eq(OffsetDateTime.class)))
               .thenReturn(expectedFallback);

        OffsetDateTime fromUnknown = CalendarConversions.toOffsetDateTime(unknownObject, mockConverter);

        assertSame("Fallback conversion should return the value supplied by the Converter",
                expectedFallback, fromUnknown);
        // Verify that convert was invoked exactly once with the correct arguments
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(unknownObject, OffsetDateTime.class);
    }
}
