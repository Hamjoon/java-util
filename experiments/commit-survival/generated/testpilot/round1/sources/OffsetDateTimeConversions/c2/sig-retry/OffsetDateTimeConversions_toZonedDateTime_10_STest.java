package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.Instant;

import static org.junit.Assert.*;

/**
 * Tests for {@link OffsetDateTimeConversions#toZonedDateTime(Object, Converter)}.
 */
public class OffsetDateTimeConversions_toZonedDateTime_10_STest {

    @Test
    public void testToZonedDateTime() {
        // a Converter instance is required – the conversion logic does not depend on any
        // specific options for the scenarios covered in this test, so a plain instance is enough.
        Converter converter = new Converter();

        // ----- Scenario 1: direct OffsetDateTime instance -----
        OffsetDateTime offsetDateTime = OffsetDateTime.of(
                2023, 5, 10,
                12, 30, 45, 0,
                ZoneOffset.ofHours(-5)); // UTC‑05:00

        // Convert using the static method (converter not needed for this simple case)
        ZonedDateTime resultFromOffset = OffsetDateTimeConversions.toZonedDateTime(offsetDateTime, converter);

        assertNotNull("Resulting ZonedDateTime should not be null", resultFromOffset);
        // The instant (point on the timeline) must be identical
        assertEquals("Instant should be preserved when converting from OffsetDateTime",
                offsetDateTime.toInstant(), resultFromOffset.toInstant());
        // The zone should reflect the original offset
        assertEquals("Zone offset should be preserved",
                offsetDateTime.getOffset(), resultFromOffset.getOffset());

        // ----- Scenario 2: ISO‑8601 string representation -----
        String isoString = "2023-05-10T12:30:45-05:00";

        ZonedDateTime resultFromString = OffsetDateTimeConversions.toZonedDateTime(isoString, converter);

        assertNotNull("Resulting ZonedDateTime from String should not be null", resultFromString);
        // Parse the same string via the JDK for expected value
        ZonedDateTime expectedFromString = ZonedDateTime.parse(isoString);
        assertEquals("Parsed ZonedDateTime should match the conversion result",
                expectedFromString.toInstant(), resultFromString.toInstant());
        assertEquals("Zone offset should match the parsed value",
                expectedFromString.getOffset(), resultFromString.getOffset());

        // ----- Scenario 3: java.util.Date (legacy) -----
        java.util.Date legacyDate = java.util.Date.from(Instant.parse("2023-05-10T17:30:45Z"));
        ZonedDateTime resultFromDate = OffsetDateTimeConversions.toZonedDateTime(legacyDate, converter);

        assertNotNull("Resulting ZonedDateTime from Date should not be null", resultFromDate);
        assertEquals("Instant from Date should be preserved",
                legacyDate.toInstant(), resultFromDate.toInstant());
    }
}
