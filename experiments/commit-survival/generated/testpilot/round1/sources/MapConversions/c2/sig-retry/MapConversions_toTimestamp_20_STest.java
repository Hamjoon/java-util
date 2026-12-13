package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;

import java.sql.Timestamp;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Tests for {@link MapConversions#toTimestamp(Object, Converter)}.
 *
 * The original test attempted to pass a {@link Date} directly to {@code toTimestamp},
 * which caused a {@code ClassCastException} because the implementation expects a
 * {@link Map} representation when the {@code Converter} argument is {@code null}.
 * This fixed version supplies a proper {@code Map} with the expected keys
 * {@code "seconds"} and {@code "nanos"} and also verifies that an existing
 * {@link Timestamp} is returned unchanged.
 */
public class MapConversions_toTimestamp_20_STest {

    @Test
    public void testToTimestampFromMap() {
        // -----------------------------------------------------------------
        // 1. Convert a map representing a date/time to a java.sql.Timestamp
        // -----------------------------------------------------------------
        Date date = new Date(1622548800123L); // 2021‑06‑01 12:00:00.123 UTC

        // Map format expected by MapConversions.toTimestamp:
        //   "seconds" -> whole seconds since epoch
        //   "nanos"   -> nanosecond adjustment within the second
        long seconds = date.getTime() / 1000L;
        int nanos = (int) ((date.getTime() % 1000L) * 1_000_000L);

        Map<String, Object> map = new HashMap<>();
        map.put("seconds", seconds);
        map.put("nanos", nanos);

        Timestamp tsFromMap = MapConversions.toTimestamp(map, null);
        assertNotNull("Timestamp conversion from map should not be null", tsFromMap);
        assertEquals("Timestamp should have the same epoch millis as the source Date",
                     date.getTime(), tsFromMap.getTime());
    }

    @Test
    public void testToTimestampFromTimestamp() {
        // -----------------------------------------------------------------
        // 2. Pass an existing java.sql.Timestamp – the method should return an
        //    equal Timestamp (it may return the same instance or a new one,
        //    but the value must be identical).
        // -----------------------------------------------------------------
        Timestamp original = new Timestamp(1622548800456L); // 2021‑06‑01 12:00:00.456 UTC
        Timestamp tsFromTimestamp = MapConversions.toTimestamp(original, null);
        assertNotNull("Timestamp conversion from Timestamp should not be null", tsFromTimestamp);
        assertEquals("Resulting Timestamp must be equal to the original Timestamp",
                     original, tsFromTimestamp);
    }
}
