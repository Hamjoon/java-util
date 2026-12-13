package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Date;

import static org.junit.Assert.*;

public class Converter_convertToZonedDateTime_19_STest {

    @Test
    public void testConvertToZonedDateTime() {
        // Prepare a known ZonedDateTime in UTC
        ZonedDateTime utcNow = ZonedDateTime.now(ZoneId.of("UTC")).withNano(0); // truncate nanos for stable comparison

        // 1. Converting a ZonedDateTime should return an equal instance
        ZonedDateTime fromZdt = utcNow;
        ZonedDateTime resultFromZdt = Converter.convertToZonedDateTime(fromZdt);
        assertNotNull("Result should not be null for ZonedDateTime input", resultFromZdt);
        assertEquals("Converted ZonedDateTime should be equal to the original", utcNow, resultFromZdt);

        // 2. Converting a java.util.Date should preserve the instant (zone may differ)
        Date date = Date.from(utcNow.toInstant());
        ZonedDateTime resultFromDate = Converter.convertToZonedDateTime(date);
        assertNotNull("Result should not be null for Date input", resultFromDate);
        assertEquals("Instant of converted ZonedDateTime should match the Date's instant",
                utcNow.toInstant(), resultFromDate.toInstant());

        // 3. Converting an ISO‑8601 string should produce the same instant
        String isoString = utcNow.toString(); // e.g. 2023-08-30T12:34:56Z[UTC]
        ZonedDateTime resultFromString = Converter.convertToZonedDateTime(isoString);
        assertNotNull("Result should not be null for ISO‑8601 String input", resultFromString);
        assertEquals("Instant of converted ZonedDateTime should match the String's instant",
                utcNow.toInstant(), resultFromString.toInstant());

        // 4. Converting null should return null (graceful handling)
        assertNull("Converting null should return null", Converter.convertToZonedDateTime(null));
    }
}
