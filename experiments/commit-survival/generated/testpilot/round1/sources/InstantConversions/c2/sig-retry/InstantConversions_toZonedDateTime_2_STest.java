package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Date;

/**
 * Tests for {@link InstantConversions#toZonedDateTime(Object, Converter)}.
 * The test verifies that the method correctly converts an {@link Instant}
 * and a {@link java.util.Date} to a {@link ZonedDateTime} using the system
 * default time‑zone. Both conversions are exercised in a single @Test method
 * as required.
 */
public class InstantConversions_toZonedDateTime_2_STest {

    @Test
    public void testToZonedDateTime() {
        // Arrange – a known instant
        Instant instant = Instant.parse("2023-01-01T12:34:56.789Z");
        ZoneId systemZone = ZoneId.systemDefault();
        ZonedDateTime expected = ZonedDateTime.ofInstant(instant, systemZone);

        // Use a non‑null Converter – the library provides a default instance.
        Converter converter = Converter.getInstance();

        // Act – convert directly from Instant
        ZonedDateTime fromInstant = InstantConversions.toZonedDateTime(instant, converter);

        // Assert – the result matches the expected ZonedDateTime
        assertEquals("Conversion from Instant should produce the correct ZonedDateTime",
                     expected, fromInstant);

        // Act – convert from java.util.Date (which wraps the same instant)
        Date date = Date.from(instant);
        ZonedDateTime fromDate = InstantConversions.toZonedDateTime(date, converter);

        // Assert – the result matches the same expected ZonedDateTime
        assertEquals("Conversion from java.util.Date should produce the same ZonedDateTime",
                     expected, fromDate);
    }
}
