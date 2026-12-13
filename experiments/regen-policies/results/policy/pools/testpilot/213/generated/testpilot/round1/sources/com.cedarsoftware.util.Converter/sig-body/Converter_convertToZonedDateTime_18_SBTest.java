package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZonedDateTime;
import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * Tests for {@link Converter#convertToZonedDateTime(Object)}.
 */
public class Converter_convertToZonedDateTime_18_SBTest {

    @Test
    public void testConvertToZonedDateTime() {
        // 1. Convert an ISO‑8601 string that already contains a zone.
        String isoString = "2023-08-15T12:34:56+02:00[Europe/Paris]";
        ZonedDateTime expectedFromString = ZonedDateTime.parse(isoString);
        ZonedDateTime actualFromString = Converter.convertToZonedDateTime(isoString);
        assertEquals("String → ZonedDateTime conversion failed", expectedFromString, actualFromString);

        // 2. Convert a LocalDateTime – the converter should apply the system default zone.
        LocalDateTime ldt = LocalDateTime.of(2023, 8, 15, 12, 34, 56);
        ZonedDateTime expectedFromLdt = ldt.atZone(ZoneId.systemDefault());
        ZonedDateTime actualFromLdt = Converter.convertToZonedDateTime(ldt);
        assertEquals("LocalDateTime → ZonedDateTime conversion failed", expectedFromLdt, actualFromLdt);

        // 3. Null input should return null rather than throwing an exception.
        assertNull("Null input should produce null", Converter.convertToZonedDateTime(null));
    }
}
