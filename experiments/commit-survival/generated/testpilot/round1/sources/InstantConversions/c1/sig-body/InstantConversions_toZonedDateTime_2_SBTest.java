package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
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

        // Mock a Converter that returns a specific ZoneId via its options
        Converter converter = Mockito.mock(Converter.class, Mockito.RETURNS_DEEP_STUBS);
        ZoneId expectedZone = ZoneId.of("America/New_York");
        Mockito.when(converter.getOptions().getZoneId()).thenReturn(expectedZone);

        // Act: invoke the method under test
        ZonedDateTime result = InstantConversions.toZonedDateTime(instant, converter);

        // Assert: the result should be the instant at the expected zone
        ZonedDateTime expected = instant.atZone(expectedZone);
        assertEquals("The ZonedDateTime should be the instant at the converter's zone", expected, result);
    }
}
