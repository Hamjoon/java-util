package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.DateUtilities;
import org.junit.Test;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Map;

import static org.junit.Assert.*;

public class MapConversions_toOffsetDateTime_27_STest {

    @Test
    public void testToOffsetDateTime() {
        // --------------------------------------------------------------------
        // 1. Null input – the current implementation throws NPE, so we assert that.
        // --------------------------------------------------------------------
        try {
            MapConversions.toOffsetDateTime(null, null);
            fail("Expected NullPointerException for null source");
        } catch (NullPointerException ignored) {
            // expected behaviour
        }

        // --------------------------------------------------------------------
        // 2. Passing an OffsetDateTime should return the same instance (identity)
        // --------------------------------------------------------------------
        OffsetDateTime now = OffsetDateTime.now();
        assertSame("Already an OffsetDateTime should be returned unchanged",
                now,
                MapConversions.toOffsetDateTime(now, null));

        // --------------------------------------------------------------------
        // 3. ISO‑8601 string conversion – the most common use case
        // --------------------------------------------------------------------
        String isoString = "2023-05-10T12:34:56+03:00";
        OffsetDateTime expectedFromString = OffsetDateTime.parse(isoString);
        OffsetDateTime actualFromString = MapConversions.toOffsetDateTime(isoString, null);
        assertEquals("String should be parsed to the correct OffsetDateTime",
                expectedFromString,
                actualFromString);

        // --------------------------------------------------------------------
        // 4. java.util.Date conversion – should keep the same instant, defaulting to UTC offset
        // --------------------------------------------------------------------
        // Create a deterministic Date instance
        Instant instant = Instant.parse("2023-05-10T12:34:56Z");
        java.util.Date date = java.util.Date.from(instant);
        OffsetDateTime resultFromDate = MapConversions.toOffsetDateTime(date, null);
        // The instant must be identical; offset is expected to be UTC (Z) because no zone info is present
        assertEquals("Date should be converted to an OffsetDateTime with the same instant",
                instant,
                resultFromDate.toInstant());
        assertEquals("When converting from Date, the offset should be UTC (Z)",
                ZoneOffset.UTC,
                resultFromDate.getOffset());

        // --------------------------------------------------------------------
        // 5. Map conversion – map containing epochSecond and offset keys
        // --------------------------------------------------------------------
        Map<String, Object> map = new CompactLinkedMap<>();
        long epochSecond = 1683710096L; // corresponds to 2023-05-10T12:34:56Z
        String offsetId = "+02:00";
        map.put("epochSecond", epochSecond);
        map.put("offset", offsetId);

        OffsetDateTime expectedFromMap = OffsetDateTime.ofInstant(Instant.ofEpochSecond(epochSecond), ZoneOffset.of(offsetId));
        OffsetDateTime actualFromMap = MapConversions.toOffsetDateTime(map, null);
        assertEquals("Map with epochSecond/offset should be converted correctly",
                expectedFromMap,
                actualFromMap);
    }
}
