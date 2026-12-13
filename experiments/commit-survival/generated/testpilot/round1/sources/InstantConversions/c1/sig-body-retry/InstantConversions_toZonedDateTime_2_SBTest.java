package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.Options;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import static org.junit.Assert.assertEquals;

public class InstantConversions_toZonedDateTime_2_SBTest {

    @Test
    public void testToZonedDateTime() {
        // Arrange: create a known Instant
        Instant instant = Instant.parse("2023-01-01T12:34:56Z");

        // Create a real ZoneId that we expect to be used
        ZoneId expectedZone = ZoneId.of("America/New_York");

        // Mock a Converter and its Options, but do NOT deep‑stub the ZoneId
        Converter converter = Mockito.mock(Converter.class);
        Options options = Mockito.mock(Options.class);

        // Wire the mocks together
        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getZoneId()).thenReturn(expectedZone);

        // Act: invoke the method under test
        ZonedDateTime result = InstantConversions.toZonedDateTime(instant, converter);

        // Assert: the result should be the instant at the expected zone
        ZonedDateTime expected = instant.atZone(expectedZone);
        assertEquals("The ZonedDateTime should be the instant at the converter's zone", expected, result);
    }
}
