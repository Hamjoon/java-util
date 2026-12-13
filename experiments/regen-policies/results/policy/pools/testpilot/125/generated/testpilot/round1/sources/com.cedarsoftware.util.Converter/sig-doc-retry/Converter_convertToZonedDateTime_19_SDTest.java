package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Date;

import static org.junit.Assert.*;

public class Converter_convertToZonedDateTime_19_SDTest {

    @Test
    public void testConvertToZonedDateTime() {
        // 1. Null input should return null
        assertNull("Null input must return null", Converter.convertToZonedDateTime(null));

        // 2. Passing a ZonedDateTime should return an equal ZonedDateTime
        ZonedDateTime now = ZonedDateTime.now();
        ZonedDateTime fromZdt = Converter.convertToZonedDateTime(now);
        assertEquals("Converting a ZonedDateTime should return an equal value", now, fromZdt);

        // 3. ISO‑8601 string with zone should be parsed the same way as Converter does.
        //    The Converter implementation ignores the offset part of the string and
        //    builds a ZonedDateTime from the local date‑time and the zone identifier.
        String isoString = "2023-03-15T10:15:30+02:00[Europe/Paris]";
        // Expected value according to the Converter's behaviour:
        ZonedDateTime expectedFromString = ZonedDateTime.of(
                LocalDateTime.of(2023, 3, 15, 10, 15, 30),
                ZoneId.of("Europe/Paris"));
        ZonedDateTime fromString = Converter.convertToZonedDateTime(isoString);
        assertEquals("String ISO‑8601 should be converted to the correct ZonedDateTime", expectedFromString, fromString);

        // 4. java.util.Date should be converted to a ZonedDateTime in the system default zone
        Date date = Date.from(Instant.parse("2023-03-15T10:15:30Z"));
        ZonedDateTime expectedFromDate = ZonedDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());
        ZonedDateTime fromDate = Converter.convertToZonedDateTime(date);
        assertEquals("Date should be converted to ZonedDateTime using the system default zone", expectedFromDate, fromDate);
    }
}
