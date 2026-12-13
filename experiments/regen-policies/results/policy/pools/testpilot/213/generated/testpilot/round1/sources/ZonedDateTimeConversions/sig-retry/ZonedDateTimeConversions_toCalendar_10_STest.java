package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Calendar;
import java.util.TimeZone;

import org.mockito.Mockito;

/**
 * Tests for {@link ZonedDateTimeConversions#toCalendar(Object, Converter)}.
 */
public class ZonedDateTimeConversions_toCalendar_10_STest {

    @Test
    public void testToCalendar() {
        // Arrange – a known ZonedDateTime instance
        ZonedDateTime zdt = ZonedDateTime.of(
                2023, 5, 15,               // year, month, day
                10, 30, 45, 123_456_789,   // hour, minute, second, nano
                ZoneId.of("America/New_York")
        );

        // A mock Converter – it should never be invoked for a ZonedDateTime input,
        // but its getOptions() method must return a non‑null ConverterOptions to avoid NPE.
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = new ConverterOptions(); // default options are fine
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);

        // Act – convert the ZonedDateTime to a Calendar
        Calendar cal = ZonedDateTimeConversions.toCalendar(zdt, mockConverter);

        // Assert – the conversion produced a non‑null Calendar
        assertNotNull("Calendar should not be null", cal);

        // The instant (millis since epoch) must match the ZonedDateTime instant
        long expectedMillis = zdt.toInstant().toEpochMilli();
        assertEquals("Calendar millis should match ZonedDateTime instant",
                expectedMillis, cal.getTimeInMillis());

        // The Calendar's time‑zone must correspond to the ZonedDateTime's zone
        TimeZone expectedTz = TimeZone.getTimeZone(zdt.getZone());
        assertThat("Calendar time‑zone should match ZonedDateTime zone",
                cal.getTimeZone(), is(expectedTz));

        // Verify that the mock Converter was never used for conversion
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
