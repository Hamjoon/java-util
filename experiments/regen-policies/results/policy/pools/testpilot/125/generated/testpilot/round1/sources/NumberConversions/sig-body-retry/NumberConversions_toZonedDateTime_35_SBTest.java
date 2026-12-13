package com.cedarsoftware.util.convert;

import org.junit.Test;
import org.mockito.Mockito;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import static org.junit.Assert.*;

public class NumberConversions_toZonedDateTime_35_SBTest {

    @Test
    public void testToZonedDateTime() {
        // Arrange – mock a Converter that returns a known ZoneId
        // Use deep stubs so we don't need to reference the concrete Options class
        Converter converter = Mockito.mock(Converter.class, Mockito.RETURNS_DEEP_STUBS);
        ZoneId testZone = ZoneId.of("Europe/Paris");
        Mockito.when(converter.getOptions().getZoneId()).thenReturn(testZone);

        // Act – convert a known Instant
        Instant instant = Instant.parse("2023-01-01T12:34:56Z");
        ZonedDateTime expected = instant.atZone(testZone);
        ZonedDateTime actual = NumberConversions.toZonedDateTime(instant, converter);

        // Assert – the ZonedDateTime matches the expected value
        assertEquals(expected, actual);

        // Also verify that a null source yields null (no NPE)
        assertNull(NumberConversions.toZonedDateTime(null, converter));
    }
}
