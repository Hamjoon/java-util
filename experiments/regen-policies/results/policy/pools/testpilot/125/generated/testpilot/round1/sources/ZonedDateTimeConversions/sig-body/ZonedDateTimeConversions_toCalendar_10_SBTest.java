package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.Options;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.TimeZone;
import org.mockito.Mockito;

/**
 * Tests for {@link ZonedDateTimeConversions#toCalendar(Object, Converter)}.
 */
public class ZonedDateTimeConversions_toCalendar_10_SBTest {

    @Test
    public void testToCalendar() {
        // Arrange – a known ZonedDateTime in UTC
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 10, 15, 30, 45, 0, ZoneId.of("UTC"));

        // Mock the Converter and its Options to supply a specific TimeZone
        Converter converter = Mockito.mock(Converter.class);
        Options options = Mockito.mock(Options.class);
        TimeZone expectedTimeZone = TimeZone.getTimeZone("America/New_York");

        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getTimeZone()).thenReturn(expectedTimeZone);

        // Act – invoke the method under test
        Calendar cal = ZonedDateTimeConversions.toCalendar(zdt, converter);

        // Assert – Calendar is not null
        assertNotNull("Calendar should not be null", cal);

        // Assert – Calendar uses the TimeZone supplied by the Converter's Options
        assertEquals("Calendar should use the TimeZone from Options",
                expectedTimeZone.getID(), cal.getTimeZone().getID());

        // Assert – Calendar's instant (millis) matches the ZonedDateTime's instant
        long expectedMillis = zdt.toInstant().toEpochMilli();
        assertEquals("Calendar time (millis) should match ZonedDateTime instant",
                expectedMillis, cal.getTimeInMillis());
    }
}
