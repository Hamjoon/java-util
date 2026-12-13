package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.*;
import java.util.Date;

public class Converter_convertToZonedDateTime_19_SBDTest {

    @Test
    public void testConvertToZonedDateTime() {
        // 1. Null input should return null
        assertNull("Null input must return null", Converter.convertToZonedDateTime(null));

        // 2. Passing a ZonedDateTime should return the same instance (or an equal one)
        ZonedDateTime originalZdt = ZonedDateTime.of(
                2023, 5, 10,
                14, 45, 30, 0,
                ZoneId.of("America/New_York"));
        ZonedDateTime fromZdt = Converter.convertToZonedDateTime(originalZdt);
        assertEquals("ZonedDateTime input should be returned unchanged", originalZdt, fromZdt);

        // 3. ISO‑8601 string with zone information
        String isoString = "2023-01-02T15:30:00+02:00[Europe/Paris]";
        ZonedDateTime expectedFromString = ZonedDateTime.of(
                2023, 1, 2,
                15, 30, 0, 0,
                ZoneId.of("Europe/Paris"));
        ZonedDateTime fromString = Converter.convertToZonedDateTime(isoString);
        assertEquals("String ISO‑8601 should be parsed correctly", expectedFromString, fromString);

        // 4. java.util.Date (interpreted as an instant in the system default zone)
        Instant instant = Instant.parse("2023-03-15T12:00:00Z");
        Date date = Date.from(instant);
        ZonedDateTime expectedFromDate = ZonedDateTime.ofInstant(instant, ZoneId.systemDefault());
        ZonedDateTime fromDate = Converter.convertToZonedDateTime(date);
        assertEquals("Date should be converted to ZonedDateTime using system default zone",
                expectedFromDate, fromDate);

        // 5. java.time.LocalDateTime (converted using system default zone)
        LocalDateTime ldt = LocalDateTime.of(2022, 12, 31, 23, 59, 59);
        ZonedDateTime expectedFromLdt = ldt.atZone(ZoneId.systemDefault());
        ZonedDateTime fromLdt = Converter.convertToZonedDateTime(ldt);
        assertEquals("LocalDateTime should be converted to ZonedDateTime using system default zone",
                expectedFromLdt, fromLdt);
    }
}
