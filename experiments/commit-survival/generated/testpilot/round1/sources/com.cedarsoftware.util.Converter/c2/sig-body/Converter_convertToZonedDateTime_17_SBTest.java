package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.time.Instant;
import java.util.Date;

public class Converter_convertToZonedDateTime_17_SBTest {

    @Test
    public void testConvertToZonedDateTime() {
        // 1. Convert from an ISO‑8601 string with an explicit offset
        String isoString = "2022-12-31T23:59:59+02:00";
        ZonedDateTime expectedFromString = ZonedDateTime.parse(isoString);
        ZonedDateTime actualFromString = Converter.convertToZonedDateTime(isoString);
        assertNotNull("Conversion from ISO string should not be null", actualFromString);
        assertEquals("ZonedDateTime from ISO string does not match expected", expectedFromString, actualFromString);

        // 2. Convert from a java.util.Date (uses system default zone)
        Instant instant = Instant.parse("2023-01-01T12:00:00Z");
        Date date = Date.from(instant);
        ZonedDateTime expectedFromDate = ZonedDateTime.ofInstant(instant, ZoneId.systemDefault());
        ZonedDateTime actualFromDate = Converter.convertToZonedDateTime(date);
        assertNotNull("Conversion from Date should not be null", actualFromDate);
        assertEquals("ZonedDateTime from Date does not match expected", expectedFromDate, actualFromDate);

        // 3. Convert from null – should return null
        assertNull("Conversion of null should return null", Converter.convertToZonedDateTime(null));
    }
}
