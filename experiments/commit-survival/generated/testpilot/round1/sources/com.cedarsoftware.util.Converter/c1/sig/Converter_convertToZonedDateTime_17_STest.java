package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.*;
import java.util.Date;

/**
 * Tests for {@link Converter#convertToZonedDateTime(Object)}.
 */
public class Converter_convertToZonedDateTime_17_STest {

    @Test
    public void testConvertToZonedDateTime() {
        // 1. Convert an ISO‑8601 string with an explicit offset.
        String isoString = "2022-12-31T23:59:59+02:00";
        ZonedDateTime fromString = Converter.convertToZonedDateTime(isoString);
        assertNotNull("Conversion from ISO string should not be null", fromString);
        assertEquals(2022, fromString.getYear());
        assertEquals(12,   fromString.getMonthValue());
        assertEquals(31,   fromString.getDayOfMonth());
        assertEquals(23,   fromString.getHour());
        assertEquals(59,   fromString.getMinute());
        assertEquals(59,   fromString.getSecond());
        assertEquals(ZoneOffset.ofHours(2), fromString.getOffset());

        // 2. Convert a java.util.Date (epoch) – should become the same instant in the system default zone.
        Date epochDate = new Date(0L); // 1970‑01‑01T00:00:00Z
        ZonedDateTime fromDate = Converter.convertToZonedDateTime(epochDate);
        assertNotNull("Conversion from java.util.Date should not be null", fromDate);
        ZonedDateTime expectedFromDate = ZonedDateTime.ofInstant(Instant.ofEpochMilli(0L), ZoneId.systemDefault());
        assertEquals("Date conversion should preserve the instant", expectedFromDate.toInstant(), fromDate.toInstant());
        assertEquals("Date conversion should use the system default zone", ZoneId.systemDefault(), fromDate.getZone());

        // 3. Pass an already‑ZonedDateTime – the method should return an equal value (not necessarily the same instance).
        ZonedDateTime now = ZonedDateTime.now();
        ZonedDateTime fromZdt = Converter.convertToZonedDateTime(now);
        assertNotNull("Conversion of a ZonedDateTime should not be null", fromZdt);
        assertEquals("Conversion of a ZonedDateTime should be equal to the original", now, fromZdt);
    }
}
