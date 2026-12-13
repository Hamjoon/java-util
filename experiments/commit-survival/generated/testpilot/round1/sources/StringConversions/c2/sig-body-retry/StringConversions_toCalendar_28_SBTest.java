package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.Instant;
import java.time.ZoneId;
import java.util.Calendar;

import static org.junit.Assert.*;

public class StringConversions_toCalendar_28_SBTest {

    @Test
    public void testToCalendar() {
        // Arrange – mock a Converter that reports a specific target ZoneId
        Converter converter = Mockito.mock(Converter.class);
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        ZoneId targetZone = ZoneId.of("America/New_York");

        // Stub the converter hierarchy: converter.getOptions().getZoneId() -> targetZone
        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getZoneId()).thenReturn(targetZone);

        // Input – an ISO‑8601 instant in UTC
        String isoInstant = "2023-01-02T12:00:00Z";

        // Act – invoke the method under test
        Calendar result = StringConversions.toCalendar(isoInstant, converter);

        // Assert – a non‑null Calendar is returned
        assertNotNull("Calendar should not be null", result);

        // The Calendar must use the target time‑zone supplied by the Converter
        assertEquals("Calendar time‑zone ID must match the Converter's zone",
                targetZone.getId(),
                result.getTimeZone().getID());

        // The instant represented by the Calendar must be identical to the input instant
        long expectedMillis = Instant.parse(isoInstant).toEpochMilli();
        assertEquals("Calendar milliseconds must equal the parsed instant",
                expectedMillis,
                result.getTimeInMillis());
    }
}
