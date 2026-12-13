package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.sql.Timestamp;
import java.util.Map;

import static org.junit.Assert.*;

public class MapConversions_toTimestamp_20_SBTest {

    @Test
    public void testToTimestamp() {
        // -------------------------------------------------
        // Mock a Converter that will be used by MapConversions
        // -------------------------------------------------
        Converter converter = Mockito.mock(Converter.class);

        // -------------------------------------------------
        // 1) Map that contains both epochMillis and nanos
        // -------------------------------------------------
        Map<String, Object> mapWithNanos = new CompactLinkedMap<>();
        mapWithNanos.put("epochMillis", "1000");   // value as String to force conversion
        mapWithNanos.put("nanos", "500");          // value as String to force conversion

        // Stub the converter behaviour for the above values.
        // MapConversions.toTimestamp expects Long.class for epochMillis and Integer.class for nanos.
        Mockito.when(converter.convert("1000", Long.class)).thenReturn(1000L);
        Mockito.when(converter.convert("500", Integer.class)).thenReturn(500);

        Timestamp tsWithNanos = MapConversions.toTimestamp(mapWithNanos, converter);

        // Verify that the Timestamp reflects both the epoch millis and the nanos
        assertEquals(1000L, tsWithNanos.getTime());
        assertEquals(500, tsWithNanos.getNanos());

        // -------------------------------------------------
        // 2) Map that contains only epochMillis (no nanos)
        // -------------------------------------------------
        Map<String, Object> mapWithoutNanos = new CompactLinkedMap<>();
        mapWithoutNanos.put("epochMillis", 2000L); // already a Long

        // Stub conversion for the long value; nanos conversion is never called
        Mockito.when(converter.convert(2000L, Long.class)).thenReturn(2000L);

        Timestamp tsWithoutNanos = MapConversions.toTimestamp(mapWithoutNanos, converter);

        // Verify that the Timestamp has the correct time and a nanos value of 0
        assertEquals(2000L, tsWithoutNanos.getTime());
        assertEquals(0, tsWithoutNanos.getNanos());
    }
}
