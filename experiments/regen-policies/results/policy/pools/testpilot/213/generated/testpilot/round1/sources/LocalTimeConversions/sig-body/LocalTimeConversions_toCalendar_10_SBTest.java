package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.Options;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalTime;
import java.util.Calendar;
import java.util.TimeZone;
import org.mockito.Mockito;

public class LocalTimeConversions_toCalendar_10_SBTest {

    @Test
    public void testToCalendar() {
        // Arrange: create a LocalTime with known values (including nanoseconds)
        LocalTime localTime = LocalTime.of(13, 45, 30, 123_456_789); // 13:45:30.123456789

        // Mock the Converter and its Options to supply a deterministic TimeZone (UTC)
        Converter converter = Mockito.mock(Converter.class);
        Options options = Mockito.mock(Options.class);
        TimeZone utc = TimeZone.getTimeZone("UTC");

        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getTimeZone()).thenReturn(utc);

        // Act: invoke the method under test
        Calendar cal = LocalTimeConversions.toCalendar(localTime, converter);

        // Assert: Calendar is not null and uses the supplied TimeZone
        assertNotNull("Calendar should not be null", cal);
        assertEquals("Calendar should use the UTC time zone", utc, cal.getTimeZone());

        // Assert: hour, minute, second are correctly transferred
        assertEquals(13, cal.get(Calendar.HOUR_OF_DAY));
        assertEquals(45, cal.get(Calendar.MINUTE));
        assertEquals(30, cal.get(Calendar.SECOND));

        // Assert: milliseconds are derived from nanoseconds (123_456_789 ns -> 123 ms)
        assertEquals(123, cal.get(Calendar.MILLISECOND));

        // Assert: the date part of the Calendar corresponds to "today" in the same time zone
        Calendar now = Calendar.getInstance(utc);
        assertEquals(now.get(Calendar.YEAR), cal.get(Calendar.YEAR));
        assertEquals(now.get(Calendar.MONTH), cal.get(Calendar.MONTH));
        assertEquals(now.get(Calendar.DAY_OF_MONTH), cal.get(Calendar.DAY_OF_MONTH));
    }
}
