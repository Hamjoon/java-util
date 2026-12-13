package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class Converter_convertToZonedDateTime_18_SDTest {

    @Test
    public void testConvertToZonedDateTime() {
        // Preserve the original default time zone and force UTC for deterministic results
        TimeZone originalTZ = TimeZone.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        try {
            // 1. Null input should return null
            assertNull(Converter.convertToZonedDateTime(null));

            // 2. Input is already a ZonedDateTime – should be returned unchanged
            ZonedDateTime zdtOriginal = ZonedDateTime.of(
                    2021, 5, 15, 10, 30, 45, 0, ZoneId.of("Europe/Paris"));
            ZonedDateTime zdtResult = Converter.convertToZonedDateTime(zdtOriginal);
            assertEquals(zdtOriginal, zdtResult);

            // 3. java.util.Date – interpreted as an instant in the default zone (UTC here)
            long epochMilli = 1609459200000L; // 2021-01-01T00:00:00Z
            Date date = new Date(epochMilli);
            ZonedDateTime expectedFromDate = ZonedDateTime.ofInstant(
                    Instant.ofEpochMilli(epochMilli), ZoneId.of("UTC"));
            assertEquals(expectedFromDate, Converter.convertToZonedDateTime(date));

            // 4. java.time.LocalDateTime – treated as being in the default zone (UTC)
            LocalDateTime ldt = LocalDateTime.of(2022, 3, 10, 14, 20, 30);
            ZonedDateTime expectedFromLdt = ldt.atZone(ZoneId.of("UTC"));
            assertEquals(expectedFromLdt, Converter.convertToZonedDateTime(ldt));

            // 5. String in ISO‑ZONED‑DATE‑TIME format – should be parsed correctly
            String isoString = "2023-07-04T12:15:30+02:00[Europe/Paris]";
            ZonedDateTime parsed = ZonedDateTime.parse(isoString, DateTimeFormatter.ISO_ZONED_DATE_TIME);
            assertEquals(parsed, Converter.convertToZonedDateTime(isoString));

        } finally {
            // Restore the original default time zone
            TimeZone.setDefault(originalTZ);
        }
    }
}
