package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.TimeZone;

import static com.cedarsoftware.util.convert.MapConversions.HOURS;
import static com.cedarsoftware.util.convert.MapConversions.MINUTES;
import static com.cedarsoftware.util.convert.MapConversions.SECONDS;
import static org.junit.Assert.*;

public class ZoneOffsetConversionsTest {

    /*** ----------------------------------------------------------------------
     *  Tests for ZoneOffsetConversions.toMap(...)
     *  ---------------------------------------------------------------------- */

    @Test
    public void testToMap_PositiveOffset_NoSeconds() {
        ZoneOffset offset = ZoneOffset.ofHoursMinutes(5, 30); // +05:30
        Map<String, Object> map = ZoneOffsetConversions.toMap(offset, null);

        assertEquals("Hours should be 5", 5, map.get(HOURS));
        assertEquals("Minutes should be 30", 30, map.get(MINUTES));
        assertFalse("Seconds entry must be absent when zero", map.containsKey(SECONDS));
        assertEquals("Map should contain exactly 2 entries", 2, map.size());
    }

    @Test
    public void testToMap_PositiveOffset_WithSeconds() {
        ZoneOffset offset = ZoneOffset.ofHoursMinutesSeconds(2, 0, 45); // +02:00:45
        Map<String, Object> map = ZoneOffsetConversions.toMap(offset, null);

        assertEquals("Hours should be 2", 2, map.get(HOURS));
        assertEquals("Minutes should be 0", 0, map.get(MINUTES));
        assertEquals("Seconds should be 45", 45, map.get(SECONDS));
        assertEquals("Map should contain exactly 3 entries", 3, map.size());
    }

    @Test
    public void testToMap_NegativeOffset() {
        ZoneOffset offset = ZoneOffset.of("-03:15"); // -03:15
        Map<String, Object> map = ZoneOffsetConversions.toMap(offset, null);

        // totalSeconds = -11700 -> hours = -3, minutes = -15, seconds = 0
        assertEquals("Hours should be -3", -3, map.get(HOURS));
        assertEquals("Minutes should be -15", -15, map.get(MINUTES));
        assertFalse("Seconds entry must be absent when zero", map.containsKey(SECONDS));
        assertEquals("Map should contain exactly 2 entries", 2, map.size());
    }

    @Test
    public void testToMap_ZeroOffset() {
        ZoneOffset offset = ZoneOffset.UTC;
        Map<String, Object> map = ZoneOffsetConversions.toMap(offset, null);

        assertEquals("Hours should be 0", 0, map.get(HOURS));
        assertEquals("Minutes should be 0", 0, map.get(MINUTES));
        assertFalse("Seconds entry must be absent for UTC", map.containsKey(SECONDS));
        assertEquals("Map should contain exactly 2 entries", 2, map.size());
    }

    @Test(expected = NullPointerException.class)
    public void testToMap_NullOffset() {
        ZoneOffsetConversions.toMap(null, null);
    }

    /*** ----------------------------------------------------------------------
     *  Tests for ZoneOffsetConversions.toZoneId(...)
     *  ---------------------------------------------------------------------- */

    @Test
    public void testToZoneId_ReturnsSameInstance() {
        ZoneId zoneId = ZoneId.of("Europe/Paris");
        ZoneId result = ZoneOffsetConversions.toZoneId(zoneId, null);
        assertSame("Returned ZoneId should be the same instance supplied", zoneId, result);
    }

    @Test(expected = NullPointerException.class)
    public void testToZoneId_NullInput() {
        ZoneOffsetConversions.toZoneId(null, null);
    }

    /*** ----------------------------------------------------------------------
     *  Tests for ZoneOffsetConversions.toTimeZone(...)
     *  ---------------------------------------------------------------------- */

    @Test
    public void testToTimeZone_Utc() {
        ZoneOffset offset = ZoneOffset.UTC;
        TimeZone tz = ZoneOffsetConversions.toTimeZone(offset, null);
        assertEquals("TimeZone ID for UTC must be 'GMT'", "GMT", tz.getID());
    }

    @Test
    public void testToTimeZone_PositiveOffset() {
        ZoneOffset offset = ZoneOffset.ofHours(2); // +02:00
        TimeZone tz = ZoneOffsetConversions.toTimeZone(offset, null);
        assertEquals("TimeZone ID must reflect positive offset", "GMT+02:00", tz.getID());
    }

    @Test
    public void testToTimeZone_NegativeOffset() {
        ZoneOffset offset = ZoneOffset.ofHours(-5); // -05:00
        TimeZone tz = ZoneOffsetConversions.toTimeZone(offset, null);
        assertEquals("TimeZone ID must reflect negative offset", "GMT-05:00", tz.getID());
    }

    @Test
    public void testToTimeZone_WithMinutesAndSeconds() {
        // Offset with minutes and seconds: +01:30:15
        ZoneOffset offset = ZoneOffset.ofHoursMinutesSeconds(1, 30, 15);
        TimeZone tz = ZoneOffsetConversions.toTimeZone(offset, null);
        // TimeZone.getTimeZone normalises the ID; the string after "GMT" must match offset.getId()
        assertEquals("TimeZone ID must match GMT+01:30:15", "GMT+01:30:15", tz.getID());
    }

    @Test(expected = NullPointerException.class)
    public void testToTimeZone_NullInput() {
        ZoneOffsetConversions.toTimeZone(null, null);
    }

    /*** ----------------------------------------------------------------------
     *  Additional sanity test – ensure the returned map is a CompactMap with
     *  insertion‑order semantics (the builder is exercised indirectly).
     *  ---------------------------------------------------------------------- */

    @Test
    public void testToMap_ReturnsCompactMapInsertionOrder() {
        ZoneOffset offset = ZoneOffset.ofHoursMinutesSeconds(1, 2, 3);
        Map<String, Object> map = ZoneOffsetConversions.toMap(offset, null);
        assertTrue("Returned map should be an instance of CompactMap",
                map instanceof CompactMap);
        // Verify insertion order: HOURS, MINUTES, SECONDS
        String[] expectedOrder = {HOURS, MINUTES, SECONDS};
        int idx = 0;
        for (String key : map.keySet()) {
            assertEquals("Key order should be insertion order", expectedOrder[idx++], key);
        }
        assertEquals("All expected keys should be present", expectedOrder.length, map.size());
    }
}
