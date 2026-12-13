package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.sql.Timestamp;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * Tests for {@link TimestampConversions#toOffsetDateTime(Object, Converter)}.
 */
public class TimestampConversions_toOffsetDateTime_6_SBTest {

    @Test
    public void testToOffsetDateTime() {
        // Arrange: a known timestamp (2023‑03‑15T12:34:56.789Z)
        long epochMilli = 1678889696789L; // corresponds to 2023-03-15T12:34:56.789Z
        Timestamp timestamp = new Timestamp(epochMilli);

        // Create a real ZoneId (no mocking needed for ZoneId)
        ZoneId zoneId = ZoneId.of("America/New_York");

        // Mock a Converter and its Options, but do NOT mock ZoneId itself.
        Converter converter = Mockito.mock(Converter.class);
        Options options = Mockito.mock(Options.class);
        Mockito.when(options.getZoneId()).thenReturn(zoneId);
        Mockito.when(converter.getOptions()).thenReturn(options);

        // Act: invoke the method under test.
        OffsetDateTime result = TimestampConversions.toOffsetDateTime(timestamp, converter);

        // Build the expected OffsetDateTime manually.
        ZonedDateTime expectedZdt = ZonedDateTime.ofInstant(timestamp.toInstant(), zoneId);
        OffsetDateTime expected = expectedZdt.toOffsetDateTime();

        // Assert: the conversion matches the expected value.
        assertEquals("OffsetDateTime conversion should respect the Converter's ZoneId",
                     expected, result);
    }
}
