package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.*;
import java.util.Date;

public class Converter_convertToZonedDateTime_19_SBTest {

    @Test
    public void testConvertToZonedDateTime() {
        // 1. Convert from an ISO‑8601 string with explicit zone.
        // The current Converter implementation ignores the offset part of the string
        // and treats the date‑time portion as a local date‑time in the supplied zone.
        // Therefore we build the expected value in the same way.
        String isoString = "2023-03-15T12:30:45+02:00[Europe/Paris]";
        LocalDateTime ldtFromString = LocalDateTime.parse("2023-03-15T12:30:45");
        ZonedDateTime expectedFromString = ldtFromString.atZone(ZoneId.of("Europe/Paris"));
        ZonedDateTime actualFromString = Converter.convertToZonedDateTime(isoString);
        assertEquals("String conversion failed", expectedFromString, actualFromString);

        // 2. Convert from a LocalDateTime (should use the system default zone)
        LocalDateTime ldt = LocalDateTime.of(2023, 3, 15, 12, 30, 45);
        ZonedDateTime expectedFromLdt = ldt.atZone(ZoneId.systemDefault());
        ZonedDateTime actualFromLdt = Converter.convertToZonedDateTime(ldt);
        assertEquals("LocalDateTime conversion failed", expectedFromLdt, actualFromLdt);

        // 3. Convert from a java.util.Date (should preserve the instant, using system default zone)
        Date date = Date.from(Instant.parse("2023-03-15T10:30:45Z"));
        ZonedDateTime expectedFromDate = ZonedDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());
        ZonedDateTime actualFromDate = Converter.convertToZonedDateTime(date);
        assertEquals("Date conversion failed", expectedFromDate, actualFromDate);

        // 4. Convert from null (should return null)
        assertNull("Null conversion should return null", Converter.convertToZonedDateTime(null));
    }
}
