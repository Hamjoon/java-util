package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import static org.junit.Assert.*;

public class ZonedDateTimeConversions_toInstant_3_STest {

    @Test
    public void testToInstant() {
        // 1. Direct ZonedDateTime conversion
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 10, 15, 30, 45, 123_456_789, ZoneId.of("UTC"));
        Instant expectedInstant = zdt.toInstant();
        Instant actualInstant = ZonedDateTimeConversions.toInstant(zdt, null);
        assertEquals("Instant from ZonedDateTime should match", expectedInstant, actualInstant);

        // 2. String conversion (ISO‑8601 format)
        // The conversion utility does not accept a raw String, so we parse it first.
        String isoString = "2023-05-10T15:30:45.123456789Z";
        ZonedDateTime parsed = ZonedDateTime.parse(isoString);
        Instant instantFromString = ZonedDateTimeConversions.toInstant(parsed, null);
        assertEquals("Instant from ISO‑8601 string should match", expectedInstant, instantFromString);

        // 3. Map conversion using CompactMap
        CompactMap map = new CompactMap();
        map.put("year", 2023);
        map.put("month", 5);
        map.put("day", 10);
        map.put("hour", 15);
        map.put("minute", 30);
        map.put("second", 45);
        map.put("nano", 123_456_789);
        map.put("zoneId", "UTC"); // zone can be a String or a ZoneId; the conversion logic handles both
        Instant instantFromMap = ZonedDateTimeConversions.toInstant(map, null);
        assertEquals("Instant from map should match", expectedInstant, instantFromMap);
    }
}
