package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.*;
import java.util.Date;

public class Converter_convertToZonedDateTime_17_SDTest {

    @Test
    public void testConvertToZonedDateTime() {
        // Prepare a known instant for comparison
        Instant instant = Instant.parse("2023-01-02T03:04:05Z");

        // 1. Convert from java.util.Date
        Date date = Date.from(instant);
        ZonedDateTime fromDate = Converter.convertToZonedDateTime(date);
        assertNotNull("Conversion from Date should not be null", fromDate);
        assertEquals("Instant from Date conversion must match original instant", instant, fromDate.toInstant());

        // 2. Convert from java.time.LocalDateTime (system default zone is used)
        LocalDateTime ldt = LocalDateTime.of(2023, 1, 2, 3, 4, 5);
        ZonedDateTime fromLdt = Converter.convertToZonedDateTime(ldt);
        assertNotNull("Conversion from LocalDateTime should not be null", fromLdt);
        // The resulting instant should be the same as the original instant when interpreted in the system default zone
        ZonedDateTime expectedFromLdt = ldt.atZone(ZoneId.systemDefault());
        assertEquals("Instant from LocalDateTime conversion must match expected instant",
                expectedFromLdt.toInstant(), fromLdt.toInstant());

        // 3. Convert from ISO‑8601 String (UTC)
        String isoString = "2023-01-02T03:04:05Z";
        ZonedDateTime fromString = Converter.convertToZonedDateTime(isoString);
        assertNotNull("Conversion from String should not be null", fromString);
        assertEquals("Instant from String conversion must match original instant", instant, fromString.toInstant());

        // 4. Convert from an existing ZonedDateTime (should be returned unchanged)
        ZonedDateTime originalZdt = ZonedDateTime.ofInstant(instant, ZoneId.of("America/New_York"));
        ZonedDateTime fromZdt = Converter.convertToZonedDateTime(originalZdt);
        assertNotNull("Conversion from ZonedDateTime should not be null", fromZdt);
        assertEquals("ZonedDateTime conversion should preserve the original value", originalZdt, fromZdt);

        // 5. Convert from null (should return null)
        assertNull("Conversion of null should return null", Converter.convertToZonedDateTime(null));
    }
}
