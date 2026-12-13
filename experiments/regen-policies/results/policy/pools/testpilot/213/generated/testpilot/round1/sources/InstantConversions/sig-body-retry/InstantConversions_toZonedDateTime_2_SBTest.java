package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.Converter.Options;
import org.junit.Test;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class InstantConversions_toZonedDateTime_2_SBTest {

    @Test
    public void testToZonedDateTime() {
        // Arrange: create a known Instant and a ZoneId we expect to be used
        Instant instant = Instant.parse("2023-01-02T03:04:05Z");
        ZoneId expectedZone = ZoneId.of("America/New_York");

        // Mock the Converter and its Options to return the expected ZoneId
        Converter mockConverter = mock(Converter.class);
        Options mockOptions = mock(Options.class);
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getZoneId()).thenReturn(expectedZone);

        // Act: invoke the method under test
        ZonedDateTime result = InstantConversions.toZonedDateTime(instant, mockConverter);

        // Assert: the result should have the same instant and the zone supplied by the options
        assertEquals("ZoneId should match the one provided by Converter.Options", expectedZone, result.getZone());
        assertEquals("Instant should be unchanged after conversion", instant, result.toInstant());
    }
}
