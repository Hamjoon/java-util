package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import org.mockito.Mockito;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * Tests for {@link DoubleConversions#toZonedDateTime(Object, Converter)}.
 */
public class DoubleConversions_toZonedDateTime_8_SBTest {

    @Test
    public void testToZonedDateTime() {
        // Arrange – a known instant and a real ZoneId
        Instant instant = Instant.parse("2023-01-01T12:34:56Z");
        ZoneId zoneId = ZoneId.of("America/New_York");

        // Create a mock Converter and a mock for its Options (or ConverterOptions) object.
        // We avoid deep‑stubs because Mockito would try to mock ZoneId, which is not mockable.
        Converter converter = Mockito.mock(Converter.class);
        ConverterOptions options = Mockito.mock(ConverterOptions.class);

        // Stub the interactions: converter.getOptions() returns the mocked options,
        // and options.getZoneId() returns the real ZoneId we want to use.
        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getZoneId()).thenReturn(zoneId);

        // Act – convert the instant to a ZonedDateTime using the mocked converter
        ZonedDateTime result = DoubleConversions.toZonedDateTime(instant, converter);

        // Assert – the result should be the same instant expressed in the supplied zone
        ZonedDateTime expected = ZonedDateTime.ofInstant(instant, zoneId);
        assertEquals("ZonedDateTime should be converted using the Converter's ZoneId", expected, result);

        // Additional sanity check: converting a java.util.Date should yield the same outcome
        java.util.Date date = java.util.Date.from(instant);
        ZonedDateTime resultFromDate = DoubleConversions.toZonedDateTime(date, converter);
        assertEquals("Conversion from java.util.Date must match conversion from Instant", expected, resultFromDate);
    }
}
