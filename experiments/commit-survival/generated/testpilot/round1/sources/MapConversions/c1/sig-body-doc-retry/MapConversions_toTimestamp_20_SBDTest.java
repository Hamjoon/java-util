package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.sql.Timestamp;
import java.util.Map;

import static org.junit.Assert.*;

public class MapConversions_toTimestamp_20_SBDTest {

    @Test
    public void testToTimestamp() {
        // --------------------------------------------------------------
        // 1) Map that contains both epochMillis and nanos entries
        // --------------------------------------------------------------
        Map<String, Object> mapWithNanos = new CompactLinkedMap<>();
        long epochMillis = 1622548800123L;          // 2021‑06‑01T12:00:00.123Z
        int nanos = 123_456_789;                    // additional nanosecond part
        // NOTE: MapConversions expects the key name "epochMillis" (no hyphen)
        mapWithNanos.put("epochMillis", epochMillis);
        mapWithNanos.put("nanos", nanos);

        // Mock a Converter that simply returns the supplied values when asked to convert
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(epochMillis, long.class)).thenReturn(epochMillis);
        Mockito.when(converter.convert(nanos, int.class)).thenReturn(nanos);

        // Call the method under test
        Timestamp tsWithNanos = MapConversions.toTimestamp(mapWithNanos, converter);

        // Verify the timestamp reflects both the epoch millis and the nanos value
        assertEquals("Timestamp milliseconds part should match epochMillis", epochMillis, tsWithNanos.getTime());
        assertEquals("Timestamp nanos part should match supplied nanos", nanos, tsWithNanos.getNanos());

        // --------------------------------------------------------------
        // 2) Map that contains only epochMillis (no nanos)
        // --------------------------------------------------------------
        Map<String, Object> mapWithoutNanos = new CompactLinkedMap<>();
        long epochMillisOnly = 1622548800456L;      // 2021‑06‑01T12:00:00.456Z
        mapWithoutNanos.put("epochMillis", epochMillisOnly);

        // Adjust the mock for the new value
        Mockito.when(converter.convert(epochMillisOnly, long.class)).thenReturn(epochMillisOnly);
        // If a nanos conversion is (unexpectedly) attempted, return 0
        Mockito.when(converter.convert(Mockito.any(), Mockito.eq(int.class))).thenReturn(0);

        Timestamp tsWithoutNanos = MapConversions.toTimestamp(mapWithoutNanos, converter);

        // Verify the timestamp has the correct milliseconds and a nanos value of 0
        assertEquals("Timestamp milliseconds part should match epochMillis", epochMillisOnly, tsWithoutNanos.getTime());
        assertEquals("Timestamp nanos part should be 0 when not supplied", 0, tsWithoutNanos.getNanos());

        // Verify that the converter was asked to convert the epochMillis values exactly twice
        Mockito.verify(converter).convert(epochMillis, long.class);
        Mockito.verify(converter).convert(epochMillisOnly, long.class);
    }
}
