package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import java.time.OffsetTime;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link MapConversions#toOffsetTime(Object, Converter)}.
 *
 * The original test passed an {@code OffsetTime} directly, but the current
 * implementation of {@code MapConversions.toOffsetTime} expects the source
 * object to be a {@code Map}.  Supplying a map with the appropriate keys
 * (hour, minute, second, nano and offset) allows the conversion to succeed.
 */
public class MapConversions_toOffsetTime_29_STest {

    @Test
    public void testToOffsetTimeFromMap() {
        // Build a map that represents the OffsetTime 12:34:56+03:00
        Map<String, Object> map = new HashMap<>();
        map.put("hour",   12);
        map.put("minute", 34);
        map.put("second", 56);
        map.put("nano",   0);
        map.put("offset", "+03:00");

        OffsetTime expected = OffsetTime.of(12, 34, 56, 0, ZoneOffset.ofHours(3));
        OffsetTime result   = MapConversions.toOffsetTime(map, null);

        assertEquals("Map should be converted into the correct OffsetTime", expected, result);
    }
}
