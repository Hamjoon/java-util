package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;

import java.util.Date;

import static org.junit.Assert.*;

public class MapConversions_toDate_19_SBTest {

    // Provide a non‑null Converter instance required by MapConversions.toDate(...)
    private final Converter converter = new Converter();

    @Test
    public void testToDate() {
        // -------------------------------------------------
        // 1) Map input containing the "epochMillis" key.
        // -------------------------------------------------
        CompactLinkedMap<String, Object> map = new CompactLinkedMap<>();
        long expectedMillis = 1609459200000L; // 2021-01-01T00:00:00Z
        map.put("epochMillis", expectedMillis);

        Date dateFromMap = MapConversions.toDate(map, converter);
        assertNotNull("Date returned from map should not be null", dateFromMap);
        assertEquals("Date derived from map should match the epochMillis value",
                expectedMillis, dateFromMap.getTime());

        // -------------------------------------------------
        // 2) ISO‑8601 string input.
        // -------------------------------------------------
        String isoString = "2021-01-01T00:00:00Z";
        Date dateFromString = MapConversions.toDate(isoString, converter);
        assertNotNull("Date returned from ISO string should not be null", dateFromString);
        assertEquals("Date derived from ISO string should match the expected epoch millis",
                expectedMillis, dateFromString.getTime());
    }
}
