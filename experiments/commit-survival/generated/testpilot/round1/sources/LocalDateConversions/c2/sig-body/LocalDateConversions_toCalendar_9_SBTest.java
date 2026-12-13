package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Calendar;
import java.util.TimeZone;

/**
 * Tests the {@code LocalDateConversions.toCalendar(Object, Converter)} method.
 */
public class LocalDateConversions_toCalendar_9_SBTest {

    @Test
    public void testToCalendar() {
        // ----- arrange -------------------------------------------------------
        // Mock the Converter hierarchy so that the conversion uses a known TimeZone.
        Converter converter = Mockito.mock(Converter.class);
        Options options = Mockito.mock(Options.class);
        TimeZone utc = TimeZone.getTimeZone("UTC");

        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getTimeZone()).thenReturn(utc);

        // Create a ZonedDateTime that we will pass to the method.
        ZonedDateTime source = ZonedDateTime.of(
                2023, 5, 10,               // year, month, day
                15, 30, 45, 0,             // hour, minute, second, nano
                ZoneId.of("America/New_York") // original zone (will be ignored for the Calendar's zone)
        );

        // ----- act -----------------------------------------------------------
        Calendar result = LocalDateConversions.toCalendar(source, converter);

        // ----- assert --------------------------------------------------------
        // The Calendar must use the TimeZone supplied by the Converter's Options.
        assert result.getTimeZone().equals(utc) :
                "Calendar time zone should be UTC as supplied by the Converter options";

        // The instant (epoch milli) stored in the Calendar must match the source ZonedDateTime.
        long expectedMillis = source.toInstant().toEpochMilli();
        assert result.getTimeInMillis() == expectedMillis :
                "Calendar epoch millis (" + result.getTimeInMillis() + ") does not match expected (" + expectedMillis + ")";
    }
}
