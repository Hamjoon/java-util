package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.sql.Timestamp;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

public class MapConversions_toTimestamp_20_SBTest {

    @Test
    public void testToTimestamp() {
        // ----- scenario 1: map contains epochMillis and nanos -----
        Map<String, Object> mapWithNanos = new CompactMap<>();
        long epochMillis = 1609459200000L;               // 2021‑01‑01T00:00:00Z
        int nanos = 123_456_789;                         // 0.123456789 seconds
        mapWithNanos.put(MapConversions.EPOCH_MILLIS, epochMillis);
        mapWithNanos.put(MapConversions.NANOS, nanos);

        // mock a Converter that simply returns the supplied value when asked to convert
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(eq(epochMillis), eq(long.class))).thenReturn(epochMillis);
        when(mockConverter.convert(eq(nanos), eq(int.class))).thenReturn(nanos);

        Timestamp ts1 = MapConversions.toTimestamp(mapWithNanos, mockConverter);
        assertNotNull("Timestamp should not be null", ts1);
        // Timestamp#getTime() returns the millisecond part, i.e. epochMillis plus the whole‑millisecond portion of nanos
        long expectedTime = epochMillis + nanos / 1_000_000L;
        assertEquals("Epoch millis (including whole‑millisecond part of nanos) should be correct",
                     expectedTime, ts1.getTime());
        // The nanos field should contain the original nanos value (the full 0‑999,999,999 range)
        assertEquals("Nanos should be set from map", nanos, ts1.getNanos());

        // verify that the converter was called exactly twice (once for each key)
        verify(mockConverter, times(1)).convert(eq(epochMillis), eq(long.class));
        verify(mockConverter, times(1)).convert(eq(nanos), eq(int.class));
        verifyNoMoreInteractions(mockConverter);

        // ----- scenario 2: map contains only epochMillis (no nanos) -----
        Map<String, Object> mapWithoutNanos = new CompactMap<>();
        long epochMillis2 = 1622505600123L; // 2021‑06‑01T00:00:00.123Z
        mapWithoutNanos.put(MapConversions.EPOCH_MILLIS, epochMillis2);

        // reset mock for a clean slate
        reset(mockConverter);
        when(mockConverter.convert(eq(epochMillis2), eq(long.class))).thenReturn(epochMillis2);
        // No call for nanos expected

        Timestamp ts2 = MapConversions.toTimestamp(mapWithoutNanos, mockConverter);
        assertNotNull("Timestamp should not be null", ts2);
        assertEquals("Epoch millis should be preserved when no nanos are supplied",
                     epochMillis2, ts2.getTime());
        assertEquals("Nanos should be zero when not supplied", 0, ts2.getNanos());

        verify(mockConverter, times(1)).convert(eq(epochMillis2), eq(long.class));
        verifyNoMoreInteractions(mockConverter);
    }
}
