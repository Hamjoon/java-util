package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.DateUtilities;
import org.junit.Test;

import java.util.Date;
import java.util.Map;

import static org.junit.Assert.*;

public class MapConversions_toDate_19_SBTest {

    @Test
    public void testToDate() {
        // ---------- Branch 1: epoch_millis map ----------
        // Map containing the "epoch_millis" key should be converted directly to a Date.
        Map<String, Object> epochMap = new CompactLinkedMap<>();
        long expectedMillis = 1_622_548_800_123L; // corresponds to 2021-06-01T12:00:00.123Z
        epochMap.put("epoch_millis", expectedMillis);

        Date epochResult = MapConversions.toDate(epochMap, null);
        assertNotNull("Resulting Date should not be null for epoch_millis map", epochResult);
        assertEquals("Date from epoch_millis map should match the supplied milliseconds",
                new Date(expectedMillis), epochResult);

        // ---------- Branch 2: date/time/zone map ----------
        // When the map does not contain "epoch_millis", MapConversions should fall back to
        // fromMap which builds a Date from separate date, time and optional zone fields.
        Map<String, Object> dateMap = new CompactLinkedMap<>();
        dateMap.put("date", "2021-06-01");
        dateMap.put("time", "12:00:00");
        dateMap.put("zone", "UTC");

        // Expected Date built from the ISO‑8601 representation.
        Date expectedDate = DateUtilities.parseDateTime("2021-06-01T12:00:00Z");

        Date dateResult = MapConversions.toDate(dateMap, null);
        assertNotNull("Resulting Date should not be null for date/time/zone map", dateResult);
        assertEquals("Date built from date/time/zone map should match expected value",
                expectedDate, dateResult);
    }
}
