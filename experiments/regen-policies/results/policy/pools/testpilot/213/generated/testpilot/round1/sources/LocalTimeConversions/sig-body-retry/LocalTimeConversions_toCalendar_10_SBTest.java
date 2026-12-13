package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalTime;
import java.util.Calendar;
import java.util.TimeZone;
import org.mockito.Mockito;

/**
 * Fixed test for {@link LocalTimeConversions#toCalendar(java.time.LocalTime, Converter)}.
 * The original test referenced a non‑existent {@code Options} class.  The conversion
 * routine now obtains the {@link TimeZone} directly from the {@code Converter}'s
 * {@code Options} (which may be {@code null}) or falls back to the JVM default
 * time‑zone.  This test therefore sets the default time‑zone to UTC, supplies a
 * mock {@code Converter} that returns {@code null} for {@code getOptions()}, and
 * verifies that the resulting {@link Calendar} reflects the expected fields.
 */
public class LocalTimeConversions_toCalendar_10_SBTest {

    @Test
    public void testToCalendar() {
        // Arrange: create a LocalTime with known values (including nanoseconds)
        LocalTime localTime = LocalTime.of(13, 45, 30, 123_456_789); // 13:45:30.123456789

        // Force the JVM default time‑zone to UTC for deterministic behaviour
        TimeZone utc = TimeZone.getTimeZone("UTC");
        TimeZone.setDefault(utc);

        // Mock a Converter – the conversion code only asks for options, which we
        // let return null to trigger the fallback to the default time‑zone.
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.getOptions()).thenReturn(null);

        // Act: invoke the method under test
        Calendar cal = LocalTimeConversions.toCalendar(localTime, converter);

        // Assert: Calendar is not null and uses the UTC time zone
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
