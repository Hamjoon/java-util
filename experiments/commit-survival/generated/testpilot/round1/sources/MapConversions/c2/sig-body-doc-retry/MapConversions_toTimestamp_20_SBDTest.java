package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;

import java.sql.Timestamp;
import java.util.Map;

import static org.junit.Assert.*;

public class MapConversions_toTimestamp_20_SBDTest {

    @Test
    public void testToTimestamp() {
        // -------------------------------------------------
        // Scenario 1: map contains both epoch-millis and nanos
        // -------------------------------------------------
        Map<String, Object> map1 = new CompactLinkedMap<>();
        long epochMillis = 1_609_459_200_123L; // 2021‑01‑01 00:00:00.123 UTC
        int nanos = 456_789;                  // additional nanoseconds
        map1.put(MapConversions.EPOCH_MILLIS, epochMillis);
        map1.put(MapConversions.NANOS, nanos);

        // The Converter class now requires a ConverterOptions instance.
        Converter converter = new Converter(new ConverterOptions());
        Timestamp ts1 = MapConversions.toTimestamp(map1, converter);

        assertNotNull("Timestamp should not be null when epoch-millis is supplied", ts1);
        assertEquals("Timestamp.getTime() must match the supplied epoch-millis",
                epochMillis, ts1.getTime());

        // Expected nanos = (millis part * 1_000_000) + supplied nanos
        int expectedNanos = (int) ((epochMillis % 1000) * 1_000_000L) + nanos;
        assertEquals("Timestamp nanos must incorporate both millis‑derived and explicit nanos",
                expectedNanos, ts1.getNanos());

        // -------------------------------------------------
        // Scenario 2: map contains only epoch-millis (no nanos key)
        // -------------------------------------------------
        Map<String, Object> map2 = new CompactLinkedMap<>();
        long epochMillis2 = 1_609_459_200_999L; // 2021‑01‑01 00:00:00.999 UTC
        map2.put(MapConversions.EPOCH_MILLIS, epochMillis2);

        Timestamp ts2 = MapConversions.toTimestamp(map2, converter);

        assertNotNull("Timestamp should not be null when only epoch-millis is supplied", ts2);
        assertEquals("Timestamp.getTime() must match the supplied epoch-millis",
                epochMillis2, ts2.getTime());

        // When no explicit nanos are supplied, the nanos field should reflect only the millis part
        int expectedNanos2 = (int) ((epochMillis2 % 1000) * 1_000_000L);
        assertEquals("Timestamp nanos should equal millis‑derived nanos when no explicit nanos key",
                expectedNanos2, ts2.getNanos());

        // -------------------------------------------------
        // Scenario 3: map without epoch-millis but with a full ISO‑8601 time string
        // -------------------------------------------------
        Map<String, Object> map3 = new CompactLinkedMap<>();
        // ISO‑8601 timestamp with nanosecond precision
        String isoTime = "2021-01-01T00:00:00.123456789Z";
        map3.put(MapConversions.TIME, isoTime);
        map3.put(MapConversions.ZONE, "UTC");

        Timestamp ts3 = MapConversions.toTimestamp(map3, converter);

        assertNotNull("Timestamp should be created from ISO‑8601 time string", ts3);
        // The epoch millis part of the ISO string is the same as in scenario 1
        assertEquals("Timestamp.getTime() must match the epoch millis derived from ISO string",
                epochMillis, ts3.getTime());

        // The nanos part should be exactly the nanoseconds from the string (123456789)
        assertEquals("Timestamp nanos must reflect the nanosecond fraction from the ISO string",
                123_456_789, ts3.getNanos());
    }
}
