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
public class Converter_convertToZonedDateTime_17_SBDTest {

    @Test
    public void testConvertToZonedDateTime() {
        // 1. Null input should return null.
        assertNull("Null input must produce null", Converter.convertToZonedDateTime(null));

        // 2. ISO‑8601 string with UTC zone.
        String isoUtc = "2023-03-15T12:30:00Z";
        ZonedDateTime expectedUtc = ZonedDateTime.parse(isoUtc);
        ZonedDateTime actualUtc = Converter.convertToZonedDateTime(isoUtc);
        assertEquals("ISO‑8601 UTC string conversion failed", expectedUtc, actualUtc);

        // 3. Direct ZonedDateTime instance should be returned unchanged.
        ZoneId newYork = ZoneId.of("America/New_York");
        ZonedDateTime sourceZdt = ZonedDateTime.of(2023, 3, 15, 12, 30, 0, 0, newYork);
        ZonedDateTime resultZdt = Converter.convertToZonedDateTime(sourceZdt);
        assertEquals("ZonedDateTime instance should be returned unchanged", sourceZdt, resultZdt);

        // 4. LocalDateTime conversion – the converter falls back to the system default zone.
        //    We verify that the resulting ZonedDateTime has the same instant as the original LocalDateTime
        //    interpreted in the system default zone.
        LocalDateTime ldt = LocalDateTime.of(2023, 3, 15, 12, 30);
        ZonedDateTime expectedFromLdt = ldt.atZone(ZoneId.systemDefault());
        ZonedDateTime actualFromLdt = Converter.convertToZonedDateTime(ldt);
        assertEquals("LocalDateTime conversion should use system default zone",
                expectedFromLdt.toInstant(), actualFromLdt.toInstant());
    }
}
