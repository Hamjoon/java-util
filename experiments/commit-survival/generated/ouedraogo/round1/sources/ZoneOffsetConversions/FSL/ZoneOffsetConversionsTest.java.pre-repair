package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZoneOffsetConversions;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import java.time.ZoneOffset;
import java.time.ZoneId;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ZoneOffsetConversionsTest {

    // Helper to retrieve map values safely
    private static Integer getInt(Map<String, Object> map, String key) {
        Object v = map.get(key);
        return v == null ? null : (Integer) v;
    }

    @Test
    public void testToMap_ZeroOffset_NoSecondsEntry() {
        ZoneOffset utc = ZoneOffset.UTC; // totalSeconds = 0
        Map<String, Object> result = ZoneOffsetConversions.toMap(utc, null);

        assertEquals(2, result.size()); // only HOURS and MINUTES
        assertEquals(Integer.valueOf(0), getInt(result, MapConversions.HOURS));
        assertEquals(Integer.valueOf(0), getInt(result, MapConversions.MINUTES));
        assertNull(result.get(MapConversions.SECONDS));
    }

    @Test
    public void testToMap_PositiveWholeHours() {
        ZoneOffset offset = ZoneOffset.ofHours(5); // +05:00
        Map<String, Object> result = ZoneOffsetConversions.toMap(offset, null);

        assertEquals(2, result.size());
        assertEquals(Integer.valueOf(5), getInt(result, MapConversions.HOURS));
        assertEquals(Integer.valueOf(0), getInt(result, MapConversions.MINUTES));
        assertNull(result.get(MapConversions.SECONDS));
    }

    @Test
    public void testToMap_PositiveHoursAndMinutes() {
        ZoneOffset offset = ZoneOffset.ofHoursMinutes(2, 30); // +02:30
        Map<String, Object> result = ZoneOffsetConversions.toMap(offset, null);

        assertEquals(2, result.size());
        assertEquals(Integer.valueOf(2), getInt(result, MapConversions.HOURS));
        assertEquals(Integer.valueOf(30), getInt(result, MapConversions.MINUTES));
        assertNull(result.get(MapConversions.SECONDS));
    }

    @Test
    public void testToMap_PositiveWithSeconds() {
        ZoneOffset offset = ZoneOffset.ofHoursMinutesSeconds(1, 2, 3); // +01:02:03
        Map<String, Object> result = ZoneOffsetConversions.toMap(offset, null);

        assertEquals(3, result.size());
        assertEquals(Integer.valueOf(1), getInt(result, MapConversions.HOURS));
        assertEquals(Integer.valueOf(2), getInt(result, MapConversions.MINUTES));
        assertEquals(Integer.valueOf(3), getInt(result, MapConversions.SECONDS));
    }

    @Test
    public void testToMap_NegativeWholeHours() {
        ZoneOffset offset = ZoneOffset.ofHours(-4); // -04:00
        Map<String, Object> result = ZoneOffsetConversions.toMap(offset, null);

        assertEquals(2, result.size());
        assertEquals(Integer.valueOf(-4), getInt(result, MapConversions.HOURS));
        assertEquals(Integer.valueOf(0), getInt(result, MapConversions.MINUTES));
        assertNull(result.get(MapConversions.SECONDS));
    }

    @Test
    public void testToMap_NegativeWithMinutesAndSeconds() {
        // -02:15:30  (hours, minutes, seconds must share sign)
        ZoneOffset offset = ZoneOffset.ofHoursMinutesSeconds(-2, -15, -30);
        Map<String, Object> result = ZoneOffsetConversions.toMap(offset, null);

        assertEquals(3, result.size());
        assertEquals(Integer.valueOf(-2), getInt(result, MapConversions.HOURS));
        assertEquals(Integer.valueOf(-15), getInt(result, MapConversions.MINUTES));
        assertEquals(Integer.valueOf(-30), getInt(result, MapConversions.SECONDS));
    }

    @Test
    public void testToMap_DoesNotIncludeSecondsWhenZero() {
        // +03:45:00 -> seconds = 0, should not be present
        ZoneOffset offset = ZoneOffset.ofHoursMinutesSeconds(3, 45, 0);
        Map<String, Object> result = ZoneOffsetConversions.toMap(offset, null);

        assertEquals(2, result.size());
        assertEquals(Integer.valueOf(3), getInt(result, MapConversions.HOURS));
        assertEquals(Integer.valueOf(45), getInt(result, MapConversions.MINUTES));
        assertNull(result.get(MapConversions.SECONDS));
    }

    @Test(expected = ClassCastException.class)
    public void testToMap_InvalidSourceThrowsClassCastException() {
        // The method casts the source to ZoneOffset without checking.
        ZoneOffsetConversions.toMap("not a zone offset", null);
    }

    @Test
    public void testToZoneId_ReturnsSameInstance_ForZoneId() {
        ZoneId zone = ZoneId.of("Europe/Paris");
        ZoneId result = ZoneOffsetConversions.toZoneId(zone, null);
        assertSame(zone, result);
    }

    @Test
    public void testToZoneId_ReturnsSameInstance_ForZoneOffset() {
        ZoneOffset offset = ZoneOffset.ofHoursMinutesSeconds(-5, -30, -15);
        ZoneId result = ZoneOffsetConversions.toZoneId(offset, null);
        assertSame(offset, result);
    }

    @Test
    public void testToZoneId_NullInputReturnsNull() {
        ZoneId result = ZoneOffsetConversions.toZoneId(null, null);
        assertNull(result);
    }

    @Test
    public void testToMap_ReturnsConcreteCompactLinkedMap() {
        ZoneOffset offset = ZoneOffset.ofHours(1);
        Map<String, Object> result = ZoneOffsetConversions.toMap(offset, null);
        // The concrete type is required by the implementation
        assertThat(result, instanceOf(CompactLinkedMap.class));
    }
}
