package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * Tests for NumberConversions.toZonedDateTime(Object, Converter).
 */
public class NumberConversions_toZonedDateTime_35_SBTest {

    @Test
    public void testToZonedDateTime() {
        // Arrange: create a mock Converter and a mock Options that returns a real ZoneId
        Converter converter = Mockito.mock(Converter.class);
        Converter.Options options = Mockito.mock(Converter.Options.class);
        ZoneId expectedZone = ZoneId.of("America/New_York");

        // Stub the interactions
        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getZoneId()).thenReturn(expectedZone);

        // Use an Instant as the source value – NumberConversions.toInstant should return it unchanged
        Instant sourceInstant = Instant.parse("2023-01-01T12:34:56Z");

        // Act: invoke the method under test
        ZonedDateTime result = NumberConversions.toZonedDateTime(sourceInstant, converter);

        // Assert: the resulting ZonedDateTime has the expected zone and represents the same instant
        assertEquals("ZoneId should be the one supplied by the Converter's Options",
                     expectedZone, result.getZone());
        assertEquals("Instant value should be preserved",
                     sourceInstant, result.toInstant());
    }
}
