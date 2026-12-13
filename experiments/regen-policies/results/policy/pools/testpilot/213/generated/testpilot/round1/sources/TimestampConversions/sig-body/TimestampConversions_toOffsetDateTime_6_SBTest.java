package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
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

        // Mock a Converter that returns a specific ZoneId via its Options.
        Converter converter = Mockito.mock(Converter.class, Mockito.RETURNS_DEEP_STUBS);
        ZoneId zoneId = ZoneId.of("America/New_York");
        Mockito.when(converter.getOptions().getZoneId()).thenReturn(zoneId);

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
