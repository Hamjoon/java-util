package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import java.time.ZoneOffset;
import java.util.Map;
import static org.junit.Assert.*;

public class ZoneOffsetConversions_toMap_1_SBTest {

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

        assertEquals("Hours entry mismatch", expectedHours, mapWithSeconds.get(ZoneOffsetConversions.HOURS));
        assertEquals("Minutes entry mismatch", expectedMinutes, mapWithSeconds.get(ZoneOffsetConversions.MINUTES));
        assertEquals("Seconds entry mismatch", expectedSeconds, mapWithSeconds.get(ZoneOffsetConversions.SECONDS));
        // All three keys should be present
        assertTrue("Map should contain HOURS key", mapWithSeconds.containsKey(ZoneOffsetConversions.HOURS));
        assertTrue("Map should contain MINUTES key", mapWithSeconds.containsKey(ZoneOffsetConversions.MINUTES));
        assertTrue("Map should contain SECONDS key", mapWithSeconds.containsKey(ZoneOffsetConversions.SECONDS));
        assertEquals("Map size should be 3 when seconds are non‑zero", 3, mapWithSeconds.size());

        // ----- scenario 2: offset with zero seconds -----
        ZoneOffset offsetNoSeconds = ZoneOffset.ofHoursMinutes(2, 45);
        Map<String, Object> mapNoSeconds = ZoneOffsetConversions.toMap(offsetNoSeconds, null);

        assertNotNull(mapNoSeconds);
        int expectedHours2 = 2;
        int expectedMinutes2 = 45;

        assertEquals("Hours entry mismatch (no seconds)", expectedHours2, mapNoSeconds.get(ZoneOffsetConversions.HOURS));
        assertEquals("Minutes entry mismatch (no seconds)", expectedMinutes2, mapNoSeconds.get(ZoneOffsetConversions.MINUTES));
        // Seconds key must be absent when seconds == 0
        assertFalse("Map should not contain SECONDS key when seconds are zero", mapNoSeconds.containsKey(ZoneOffsetConversions.SECONDS));
        // Only HOURS and MINUTES should be present
        assertEquals("Map size should be 2 when seconds are zero", 2, mapNoSeconds.size());
    }
}
