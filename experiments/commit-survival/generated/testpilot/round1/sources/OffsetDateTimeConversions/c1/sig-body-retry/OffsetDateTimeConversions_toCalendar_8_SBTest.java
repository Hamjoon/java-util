package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;
import java.util.TimeZone;
import org.mockito.Mockito;
import java.time.OffsetDateTime;
import java.time.Instant;
import java.time.ZoneOffset;

/**
 * Tests the {@code OffsetDateTimeConversions.toCalendar(Object, Converter)} method.
 */
public class OffsetDateTimeConversions_toCalendar_8_SBTest {

    @Test
    public void testToCalendar() {
        // Arrange: mock a Converter that returns a specific TimeZone via its options.
        Converter converter = Mockito.mock(Converter.class, Mockito.RETURNS_DEEP_STUBS);
        TimeZone expectedTimeZone = TimeZone.getTimeZone("America/New_York");
        Mockito.when(converter.getOptions().getTimeZone()).thenReturn(expectedTimeZone);

        // Use a known epoch‑millisecond value that the conversion routine will copy verbatim.
        long epochMillis = 1_640_995_200_000L; // 2022‑01‑01T00:00:00Z

        // Convert the epoch millis to an OffsetDateTime (UTC) – this is the type expected by the method.
        OffsetDateTime offsetDateTime = OffsetDateTime.ofInstant(Instant.ofEpochMilli(epochMillis), ZoneOffset.UTC);

        // Act: invoke the method under test.
        Calendar result = OffsetDateTimeConversions.toCalendar(offsetDateTime, converter);

        // Assert: the Calendar should carry the same instant and the supplied TimeZone.
        assertNotNull("Resulting Calendar must not be null", result);
        assertEquals("Calendar time zone must match the converter's time zone",
                     expectedTimeZone, result.getTimeZone());
        assertEquals("Calendar time in millis must equal the supplied epoch millis",
                     epochMillis, result.getTimeInMillis());
    }
}
