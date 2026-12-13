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
        // Prepare a map that contains epoch-millis and nanos entries
        Map<String, Object> mapWithNanos = new CompactLinkedMap<>();
        long epochMillis = 1622548800123L;          // 2021‑06‑01T12:00:00.123Z
        int nanos = 123_456_789;                    // additional nanosecond part
        mapWithNanos.put("epoch-millis", epochMillis);
        mapWithNanos.put("nanos", nanos);

        // Mock a Converter that simply returns the supplied values when asked to convert
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(epochMillis, long.class)).thenReturn(epochMillis);
        Mockito.when(converter.convert(nanos, int.class)).thenReturn(nanos);

        // Call the method under test
        Timestamp tsWithNanos = MapConversions.toTimestamp(mapWithNanos, converter);

        // Verify the timestamp reflects both the epoch millis and the nanos value
        assertEquals("Timestamp milliseconds part should match epoch-millis", epochMillis, tsWithNanos.getTime());
        assertEquals("Timestamp nanos part should match supplied nanos", nanos, tsWithNanos.getNanos());

        // -----------------------------------------------------------------
        // Now test the path where the map contains only epoch-millis (no nanos)
        Map<String, Object> mapWithoutNanos = new CompactLinkedMap<>();
        long epochMillisOnly = 1622548800456L;      // 2021‑06‑01T12:00:00.456Z
        mapWithoutNanos.put("epoch-millis", epochMillisOnly);

        // Adjust the mock for the new value
        Mockito.when(converter.convert(epochMillisOnly, long.class)).thenReturn(epochMillisOnly);
        // No call for nanos is expected, but we can safely return 0 if it happens
        Mockito.when(converter.convert(Mockito.any(), Mockito.eq(int.class))).thenReturn(0);

        Timestamp tsWithoutNanos = MapConversions.toTimestamp(mapWithoutNanos, converter);

        // Verify the timestamp has the correct milliseconds and a nanos value of 0
        assertEquals("Timestamp milliseconds part should match epoch-millis", epochMillisOnly, tsWithoutNanos.getTime());
        assertEquals("Timestamp nanos part should be 0 when not supplied", 0, tsWithoutNanos.getNanos());

        // Verify that the converter was asked to convert the epoch-millis values exactly twice
        Mockito.verify(converter).convert(epochMillis, long.class);
        Mockito.verify(converter).convert(epochMillisOnly, long.class);
    }
}
