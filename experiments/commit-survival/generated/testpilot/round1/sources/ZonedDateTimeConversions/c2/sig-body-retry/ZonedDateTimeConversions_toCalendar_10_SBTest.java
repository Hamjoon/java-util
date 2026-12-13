package com.cedarsoftware.util.convert;

import org.junit.Test;
import org.mockito.Mockito;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Calendar;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class ZonedDateTimeConversions_toCalendar_10_SBTest {

    @Test
    public void testToCalendar() {
        // Arrange – create a known ZonedDateTime (UTC)
        ZonedDateTime zdt = ZonedDateTime.ofInstant(
                java.time.Instant.ofEpochMilli(1_600_000_000_000L),
                ZoneId.of("UTC")
        );

        // Mock the Converter with deep stubs so we can stub the chained call getOptions().getTimeZone()
        Converter mockConverter = Mockito.mock(Converter.class, Mockito.RETURNS_DEEP_STUBS);
        TimeZone utc = TimeZone.getTimeZone("UTC");
        Mockito.when(mockConverter.getOptions().getTimeZone()).thenReturn(utc);

        // Act – invoke the method under test
        Calendar cal = ZonedDateTimeConversions.toCalendar(zdt, mockConverter);

        // Assert – verify the Calendar reflects the ZonedDateTime and the supplied TimeZone
        assertNotNull("Calendar should not be null", cal);
        assertEquals("Calendar should use the TimeZone supplied by the Converter", utc, cal.getTimeZone());
        assertEquals(
                "Calendar time (ms) should match ZonedDateTime epoch millis",
                zdt.toInstant().toEpochMilli(),
                cal.getTimeInMillis()
        );
    }
}
