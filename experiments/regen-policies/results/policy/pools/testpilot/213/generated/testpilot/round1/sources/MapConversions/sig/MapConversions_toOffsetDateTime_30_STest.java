package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Date;
import static org.junit.Assert.*;

public class MapConversions_toOffsetDateTime_30_STest {

    @Test
    public void testToOffsetDateTime() {
        // 1. Null input should return null (no conversion needed)
        assertNull("Null source must produce null result", MapConversions.toOffsetDateTime(null, null));

        // 2. ISO‑8601 string with offset should be parsed correctly
        String isoString = "2023-08-15T12:34:56+02:00";
        OffsetDateTime expectedFromString = OffsetDateTime.parse(isoString);
        OffsetDateTime actualFromString = MapConversions.toOffsetDateTime(isoString, null);
        assertEquals("String conversion failed", expectedFromString, actualFromString);

        // 3. java.util.Date should be converted to the same instant with the system default offset (UTC for test stability)
        // Force UTC offset to avoid platform‑dependent results
        OffsetDateTime expectedFromDate = expectedFromString.withOffsetSameInstant(ZoneOffset.UTC);
        Date date = Date.from(expectedFromString.toInstant());
        OffsetDateTime actualFromDate = MapConversions.toOffsetDateTime(date, null);
        // Normalise both to UTC for comparison
        assertEquals("Date conversion failed", expectedFromDate, actualFromDate.withOffsetSameInstant(ZoneOffset.UTC));

        // 4. Invalid input should result in an IllegalArgumentException (or a DateTimeParseException wrapped)
        String badInput = "not-a-date";
        try {
            MapConversions.toOffsetDateTime(badInput, null);
            fail("Expected an exception for invalid input");
        } catch (Exception e) {
            // The exact exception type may vary between implementations; we only require it to be a RuntimeException.
            assertTrue("Unexpected exception type: " + e.getClass(),
                    e instanceof RuntimeException);
        }
    }
}
