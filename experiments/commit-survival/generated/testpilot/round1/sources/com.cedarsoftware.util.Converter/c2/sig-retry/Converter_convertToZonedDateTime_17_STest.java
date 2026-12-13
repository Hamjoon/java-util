package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.ZonedDateTime;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.Instant;
import java.util.Date;

/**
 * Tests for {@link Converter#convertToZonedDateTime(Object)}.
 */
public class Converter_convertToZonedDateTime_17_STest {

    @Test
    public void testConvertToZonedDateTime() {
        // 1. Direct ZonedDateTime instance should be returned unchanged (equal)
        ZonedDateTime originalZdt = ZonedDateTime.of(2023, 5, 10, 15, 30, 45, 0, ZoneId.of("Europe/Paris"));
        ZonedDateTime fromZdt = Converter.convertToZonedDateTime(originalZdt);
        assertNotNull("Conversion of a ZonedDateTime should not be null", fromZdt);
        assertEquals("Conversion of a ZonedDateTime should return an equal value", originalZdt, fromZdt);

        // 2. LocalDateTime should be converted using the system default zone
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 10, 15, 30, 45);
        ZonedDateTime fromLdt = Converter.convertToZonedDateTime(ldt);
        assertNotNull("Conversion of a LocalDateTime should not be null", fromLdt);
        ZonedDateTime expectedFromLdt = ldt.atZone(ZoneId.systemDefault());
        assertEquals("LocalDateTime should be converted to ZonedDateTime with system default zone",
                expectedFromLdt, fromLdt);

        // 3. ISO‑8601 string with zone should be parsed according to Converter's behaviour:
        //    the offset part of the string is ignored and the local date‑time is interpreted
        //    in the supplied zone ID.
        String isoString = "2023-05-10T15:30:45+01:00[Europe/Paris]";
        ZonedDateTime fromString = Converter.convertToZonedDateTime(isoString);
        assertNotNull("Conversion of an ISO‑8601 string should not be null", fromString);
        // Expected: same local date‑time (15:30:45) in Europe/Paris, which on this date has offset +02:00
        ZonedDateTime expectedFromString = ZonedDateTime.of(
                LocalDateTime.of(2023, 5, 10, 15, 30, 45),
                ZoneId.of("Europe/Paris"));
        assertEquals("ISO‑8601 string should be parsed to the correct ZonedDateTime according to Converter",
                expectedFromString, fromString);

        // 4. java.util.Date should be converted to an instant in the system default zone
        Date date = Date.from(Instant.parse("2023-05-10T13:30:45Z"));
        ZonedDateTime fromDate = Converter.convertToZonedDateTime(date);
        assertNotNull("Conversion of a java.util.Date should not be null", fromDate);
        ZonedDateTime expectedFromDate = ZonedDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());
        assertEquals("Date should be converted to ZonedDateTime with system default zone",
                expectedFromDate, fromDate);

        // 5. Null input should return null
        assertNull("Conversion of null should return null", Converter.convertToZonedDateTime(null));
    }
}
