package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.time.OffsetTime;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link MapConversions#toOffsetTime(Object, Converter)}.
 */
public class MapConversions_toOffsetTime_26_STest {

    @Test
    public void testToOffsetTimeFromMap() {
        // 1. Convert a well‑formed map that represents an offset‑time.
        Map<String, Object> timeMap = new HashMap<>();
        timeMap.put("hour", 12);
        timeMap.put("minute", 34);
        timeMap.put("second", 56);
        timeMap.put("nano", 0);
        timeMap.put("offset", "+02:00");

        OffsetTime expected = OffsetTime.of(12, 34, 56, 0, ZoneOffset.ofHours(2));
        OffsetTime actual = MapConversions.toOffsetTime(timeMap, null);

        assertEquals("Map should be converted to the correct OffsetTime", expected, actual);
    }

    @Test
    public void testToOffsetTimeFromOffsetTimeInstance() {
        // 2. Pass an OffsetTime instance – the method should return the same instance (or an equal one).
        OffsetTime now = OffsetTime.now();
        OffsetTime actual = MapConversions.toOffsetTime(now, null);
        assertEquals("OffsetTime input should be returned unchanged", now, actual);
    }

    @Test
    public void testToOffsetTimeWithNull() {
        // 3. Null input should yield null output.
        assertNull("Null input must produce null output", MapConversions.toOffsetTime(null, null));
    }
}
