package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.Options;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.TimeZone;
import static org.mockito.Mockito.*;

public class InstantConversions_toOffsetDateTime_3_SBTest {

    @Test
    public void testToOffsetDateTime() {
        // Arrange: create a known instant
        Instant instant = Instant.parse("2023-01-01T12:34:56Z");

        // Use a fixed time‑zone with a known offset (GMT+02:00)
        TimeZone tz = TimeZone.getTimeZone("GMT+02:00");

        // Mock the Converter hierarchy
        Converter converter = mock(Converter.class);
        Options options = mock(Options.class);
        when(converter.getOptions()).thenReturn(options);
        when(options.getTimeZone()).thenReturn(tz);

        // Expected OffsetDateTime
        int offsetSeconds = tz.getOffset(instant.toEpochMilli()) / 1000;
        ZoneOffset expectedOffset = ZoneOffset.ofTotalSeconds(offsetSeconds);
        OffsetDateTime expected = instant.atOffset(expectedOffset);

        // Act: invoke the method under test
        OffsetDateTime actual = InstantConversions.toOffsetDateTime(instant, converter);

        // Assert: the result matches the expected value
        assertEquals("OffsetDateTime should be calculated using the converter's time zone",
                     expected, actual);
    }
}
