package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.Map;

public class MapConversions_toZonedDateTime_29_STest {

    // Helper method to provide a non‑null options map (empty is sufficient for these tests)
    private static Map<String, Object> emptyOptions() {
        return Collections.emptyMap();
    }

    @Test
    public void testToZonedDateTime() {
        // 1. Null input should return null
        assertNull(MapConversions.toZonedDateTime(null, emptyOptions()));

        // 2. ISO‑8601 string with a specific offset
        String isoWithOffset = "2021-08-15T12:30:45-04:00";
        ZonedDateTime expectedWithOffset = ZonedDateTime.parse(isoWithOffset, DateTimeFormatter.ISO_ZONED_DATE_TIME);
        ZonedDateTime actualWithOffset = MapConversions.toZonedDateTime(isoWithOffset, emptyOptions());
        assertEquals(expectedWithOffset, actualWithOffset);

        // 3. ISO‑8601 string in UTC (Zulu)
        String isoUtc = "2022-01-01T00:00:00Z";
        ZonedDateTime expectedUtc = ZonedDateTime.parse(isoUtc, DateTimeFormatter.ISO_ZONED_DATE_TIME);
        ZonedDateTime actualUtc = MapConversions.toZonedDateTime(isoUtc, emptyOptions());
        assertEquals(expectedUtc, actualUtc);
    }
}
