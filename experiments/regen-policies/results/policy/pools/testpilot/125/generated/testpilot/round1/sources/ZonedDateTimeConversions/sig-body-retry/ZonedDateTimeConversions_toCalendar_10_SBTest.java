package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.util.Calendar;
import org.mockito.Mockito;

/**
 * Tests for {@link ZonedDateTimeConversions#toCalendar(Object, Converter)}.
 */
public class ZonedDateTimeConversions_toCalendar_10_SBTest {

    @Test
    public void testToCalendar() {
        // Arrange – a known ZonedDateTime in UTC
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 10, 15, 30, 45, 0, ZoneId.of("UTC"));

        // Mock the Converter – we do not need any Options object for this test
        Converter converter = Mockito.mock(Converter.class);
        // The current implementation of ZonedDateTimeConversions falls back to UTC
        // when no Options (or no TimeZone) are supplied.
        Mockito.when(converter.getOptions()).thenReturn(null);

        // Act – invoke the method under test
        Calendar cal = ZonedDateTimeConversions.toCalendar(zdt, converter);

        // Assert – Calendar is not null
        assertNotNull("Calendar should not be null", cal);

        // Assert – Calendar uses UTC (the default when no Options are provided)
        assertEquals("Calendar should use UTC when no TimeZone is supplied via Options",
                "UTC", cal.getTimeZone().getID());

        // Assert – Calendar's instant (millis) matches the ZonedDateTime's instant
        long expectedMillis = zdt.toInstant().toEpochMilli();
        assertEquals("Calendar time (millis) should match ZonedDateTime instant",
                expectedMillis, cal.getTimeInMillis());
    }
}
