package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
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
        // Arrange – a known instant and a mock Converter that supplies a specific ZoneId
        Instant instant = Instant.parse("2023-01-01T12:34:56Z");
        ZoneId zoneId = ZoneId.of("America/New_York");

        // Use a deep‑stubbed mock so we can stub getOptions().getZoneId()
        Converter converter = Mockito.mock(Converter.class, Mockito.RETURNS_DEEP_STUBS);
        Mockito.when(converter.getOptions().getZoneId()).thenReturn(zoneId);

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
