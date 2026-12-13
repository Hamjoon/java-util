package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneId;

/**
 * Tests for {@link DoubleConversions#toOffsetDateTime(Object, Converter)}.
 */
public class DoubleConversions_toOffsetDateTime_9_SBTest {

    @Test
    public void testToOffsetDateTime() {
        // Arrange – create a mock Converter that returns a known ZoneId via its options.
        // Use deep stubs so we don't need to reference the (non‑public) Options type.
        Converter converter = Mockito.mock(Converter.class, Mockito.RETURNS_DEEP_STUBS);
        ZoneId zoneId = ZoneId.of("America/New_York");
        Mockito.when(converter.getOptions().getZoneId()).thenReturn(zoneId);

        // Act – convert a known Instant.
        Instant instant = Instant.parse("2023-01-01T12:34:56Z");
        OffsetDateTime actual = DoubleConversions.toOffsetDateTime(instant, converter);

        // Assert – the result should be the Instant at the mocked ZoneId, expressed as OffsetDateTime.
        OffsetDateTime expected = instant.atZone(zoneId).toOffsetDateTime();
        assertEquals("OffsetDateTime should match the expected value for the given ZoneId",
                     expected, actual);

        // Also verify that a null source returns null (no NPE).
        assertNull("Null input should produce null output",
                   DoubleConversions.toOffsetDateTime(null, converter));
    }
}
