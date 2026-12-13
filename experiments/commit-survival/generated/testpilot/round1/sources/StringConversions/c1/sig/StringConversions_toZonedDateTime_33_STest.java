package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.Instant;
import java.util.Date;

/**
 * Tests for {@link StringConversions#toZonedDateTime(Object, Converter)}.
 */
public class StringConversions_toZonedDateTime_33_STest {

    @Test
    public void testToZonedDateTime() {
        // 1️⃣ Convert an ISO‑8601 zoned date‑time string.
        String iso = "2023-08-15T12:34:56+02:00[Europe/Paris]";
        ZonedDateTime expectedFromString = ZonedDateTime.parse(iso, DateTimeFormatter.ISO_ZONED_DATE_TIME);
        ZonedDateTime actualFromString = StringConversions.toZonedDateTime(iso, (Converter) null);
        assertEquals("String should be parsed to the correct ZonedDateTime", expectedFromString, actualFromString);

        // 2️⃣ Convert a java.util.Date – the instant must be preserved.
        Instant instant = Instant.parse("2023-08-15T10:34:56Z");
        Date date = Date.from(instant);
        ZonedDateTime actualFromDate = StringConversions.toZonedDateTime(date, (Converter) null);
        assertNotNull("Conversion from Date must not return null", actualFromDate);
        assertEquals("Instant from Date must be preserved", instant, actualFromDate.toInstant());

        // 3️⃣ Null input should yield null output.
        assertNull("Null input must return null", StringConversions.toZonedDateTime(null, (Converter) null));
    }
}
