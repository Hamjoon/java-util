package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * Tests for {@link InstantConversions#toZonedDateTime(Object, Converter)}.
 */
public class InstantConversions_toZonedDateTime_2_SBTest {

    @Test
    public void testToZonedDateTime() {
        // Arrange – create a mock Converter that returns a mock Options with a known ZoneId
        Converter converter = Mockito.mock(Converter.class);
        Options options = Mockito.mock(Options.class);
        ZoneId expectedZone = ZoneId.of("America/New_York");

        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getZoneId()).thenReturn(expectedZone);

        // Act – convert a valid Instant
        Instant instant = Instant.parse("2023-01-01T12:34:56Z");
        ZonedDateTime result = InstantConversions.toZonedDateTime(instant, converter);

        // Assert – the ZonedDateTime has the same instant and the expected zone
        assertEquals("ZoneId should match the one supplied by the Converter's Options",
                     expectedZone, result.getZone());
        assertEquals("Instant should be preserved during conversion",
                     instant, result.toInstant());

        // Act & Assert – passing a non‑Instant should result in a ClassCastException
        try {
            InstantConversions.toZonedDateTime("not an instant", converter);
            fail("Expected ClassCastException when converting a non‑Instant object");
        } catch (ClassCastException expected) {
            // expected path – nothing to do
        }
    }
}
