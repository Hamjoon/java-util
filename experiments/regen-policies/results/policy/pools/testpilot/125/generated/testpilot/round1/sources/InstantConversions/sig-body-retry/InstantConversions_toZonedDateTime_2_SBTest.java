package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class InstantConversions_toZonedDateTime_2_SBTest {

    /**
     * Minimal stub of the library's {@code Options} class.
     * It only implements the {@code getZoneId()} method that the
     * {@code InstantConversions.toZonedDateTime} implementation needs.
     */
    static class Options {
        private final ZoneId zoneId;

        Options(ZoneId zoneId) {
            this.zoneId = zoneId;
        }

        ZoneId getZoneId() {
            return zoneId;
        }
    }

    @Test
    public void testToZonedDateTime() {
        // Arrange – a known instant and a mock converter that supplies a known ZoneId
        Instant instant = Instant.parse("2023-01-01T12:34:56Z");
        ZoneId zoneId = ZoneId.of("America/New_York");

        Options options = new Options(zoneId);

        Converter mockConverter = mock(Converter.class);
        when(mockConverter.getOptions()).thenReturn(options);

        // Act – convert the instant to a ZonedDateTime using the mocked converter
        ZonedDateTime result = InstantConversions.toZonedDateTime(instant, mockConverter);

        // Assert – the result must be the instant at the supplied zone
        assertEquals(instant.atZone(zoneId), result);

        // Additional sanity check – passing a non‑Instant should cause a ClassCastException
        try {
            InstantConversions.toZonedDateTime("not an instant", mockConverter);
            fail("Expected ClassCastException when source object is not an Instant");
        } catch (ClassCastException expected) {
            // expected path
        }
    }
}
