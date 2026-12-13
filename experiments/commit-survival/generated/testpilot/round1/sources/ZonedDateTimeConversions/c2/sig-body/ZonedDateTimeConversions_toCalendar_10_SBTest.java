package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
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
        // Arrange – create a known ZonedDateTime (UTC) and a mock Converter that returns a specific TimeZone
        ZonedDateTime zdt = ZonedDateTime.ofInstant(java.time.Instant.ofEpochMilli(1_600_000_000_000L),
                                                    ZoneId.of("UTC"));

        // Mock the Converter and its Options to supply the desired TimeZone
        Converter mockConverter = Mockito.mock(Converter.class);
        Converter.Options mockOptions = Mockito.mock(Converter.Options.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        TimeZone utc = TimeZone.getTimeZone("UTC");
        Mockito.when(mockOptions.getTimeZone()).thenReturn(utc);

        // Act – invoke the method under test
        Calendar cal = ZonedDateTimeConversions.toCalendar(zdt, mockConverter);

        // Assert – verify the Calendar reflects the ZonedDateTime and the supplied TimeZone
        assertNotNull("Calendar should not be null", cal);
        assertEquals("Calendar should use the TimeZone supplied by the Converter", utc, cal.getTimeZone());
        assertEquals("Calendar time (ms) should match ZonedDateTime epoch millis",
                     zdt.toInstant().toEpochMilli(), cal.getTimeInMillis());
    }
}
