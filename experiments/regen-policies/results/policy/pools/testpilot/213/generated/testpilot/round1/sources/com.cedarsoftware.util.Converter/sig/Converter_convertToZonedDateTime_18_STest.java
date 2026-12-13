package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

/**
 * Tests for {@link Converter#convertToZonedDateTime(Object)}.
 * The test verifies that a well‑formed ISO‑8601 string is correctly converted
 * to a {@link ZonedDateTime} instance with the expected zone and instant.
 */
public class Converter_convertToZonedDateTime_18_STest {

    @Test
    public void testConvertToZonedDateTime() {
        // Arrange – an ISO‑8601 string that includes date, time, offset and zone ID
        String isoString = "2023-08-15T12:34:56+02:00[Europe/Paris]";
        ZonedDateTime expected = ZonedDateTime.parse(isoString, DateTimeFormatter.ISO_ZONED_DATE_TIME);

        // Act – invoke the method under test
        ZonedDateTime actual = Converter.convertToZonedDateTime(isoString);

        // Assert – the conversion should produce an equal ZonedDateTime
        assertNotNull("Result should not be null", actual);
        assertEquals("Converted ZonedDateTime does not match expected value", expected, actual);

        // Additional sanity checks
        assertEquals("Zone ID should be Europe/Paris", ZoneId.of("Europe/Paris"), actual.getZone());
        assertEquals("Year should be 2023", 2023, actual.getYear());
        assertEquals("Month should be August (8)", 8, actual.getMonthValue());
        assertEquals("Day should be 15", 15, actual.getDayOfMonth());
        assertEquals("Hour should be 12", 12, actual.getHour());
        assertEquals("Minute should be 34", 34, actual.getMinute());
        assertEquals("Second should be 56", 56, actual.getSecond());
    }
}
