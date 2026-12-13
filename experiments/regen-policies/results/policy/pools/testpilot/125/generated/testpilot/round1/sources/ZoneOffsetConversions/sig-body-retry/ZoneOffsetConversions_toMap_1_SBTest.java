package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import java.time.ZoneOffset;
import java.util.Map;
import static org.junit.Assert.*;

public class ZoneOffsetConversions_toMap_1_SBTest {

    // Expected map keys used by ZoneOffsetConversions.toMap()
    private static final String HOURS_KEY = "hours";
    private static final String MINUTES_KEY = "minutes";
    private static final String SECONDS_KEY = "seconds";

    @Test
    public void testToMap() {
        // ----- scenario 1: offset with non‑zero seconds -----
        ZoneOffset offsetWithSeconds = ZoneOffset.ofHoursMinutesSeconds(5, 30, 15);
        Map<String, Object> mapWithSeconds = ZoneOffsetConversions.toMap(offsetWithSeconds, null);

        // Verify map type (CompactMap is used internally, but we only need Map contract)
        assertNotNull(mapWithSeconds);
        // Expected values
        int expectedHours = 5;
        int expectedMinutes = 30;
        int expectedSeconds = 15;

        assertEquals("Hours entry mismatch", expectedHours, mapWithSeconds.get(HOURS_KEY));
        assertEquals("Minutes entry mismatch", expectedMinutes, mapWithSeconds.get(MINUTES_KEY));
        assertEquals("Seconds entry mismatch", expectedSeconds, mapWithSeconds.get(SECONDS_KEY));
        // All three keys should be present
        assertTrue("Map should contain HOURS key", mapWithSeconds.containsKey(HOURS_KEY));
        assertTrue("Map should contain MINUTES key", mapWithSeconds.containsKey(MINUTES_KEY));
        assertTrue("Map should contain SECONDS key", mapWithSeconds.containsKey(SECONDS_KEY));
        assertEquals("Map size should be 3 when seconds are non‑zero", 3, mapWithSeconds.size());

        // ----- scenario 2: offset with zero seconds -----
        ZoneOffset offsetNoSeconds = ZoneOffset.ofHoursMinutes(2, 45);
        Map<String, Object> mapNoSeconds = ZoneOffsetConversions.toMap(offsetNoSeconds, null);

        assertNotNull(mapNoSeconds);
        int expectedHours2 = 2;
        int expectedMinutes2 = 45;

        assertEquals("Hours entry mismatch (no seconds)", expectedHours2, mapNoSeconds.get(HOURS_KEY));
        assertEquals("Minutes entry mismatch (no seconds)", expectedMinutes2, mapNoSeconds.get(MINUTES_KEY));
        // Seconds key must be absent when seconds == 0
        assertFalse("Map should not contain SECONDS key when seconds are zero", mapNoSeconds.containsKey(SECONDS_KEY));
        // Only HOURS and MINUTES should be present
        assertEquals("Map size should be 2 when seconds are zero", 2, mapNoSeconds.size());
    }
}
