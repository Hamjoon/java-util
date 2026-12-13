package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZoneOffset;
import org.mockito.Mockito;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link MapConversions#toZoneOffset(Object, Converter)}.
 */
public class MapConversions_toZoneOffset_39_STest {

    @Test
    public void testToZoneOffset() {
        // Arrange – a mock Converter (not used for the simple cases we test)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Null input should return null
        assertNull("Null input must produce null", MapConversions.toZoneOffset(null, mockConverter));

        // 2. Direct ZoneOffset instance should be returned unchanged
        ZoneOffset utc = ZoneOffset.UTC;
        assertSame("Already a ZoneOffset should be returned unchanged", utc,
                MapConversions.toZoneOffset(utc, mockConverter));

        // 3. String representations
        assertEquals("String \"Z\" should map to UTC", ZoneOffset.UTC,
                MapConversions.toZoneOffset("Z", mockConverter));

        assertEquals("String \"+02:00\" should map to +02:00", ZoneOffset.ofHours(2),
                MapConversions.toZoneOffset("+02:00", mockConverter));

        assertEquals("String \"+05:30\" should map to +05:30", ZoneOffset.ofHoursMinutes(5, 30),
                MapConversions.toZoneOffset("+05:30", mockConverter));

        assertEquals("String \"-03:00\" should map to -03:00", ZoneOffset.ofHours(-3),
                MapConversions.toZoneOffset("-03:00", mockConverter));

        // 4. Numeric representations (seconds from UTC)
        assertEquals("Integer 3600 should map to +01:00", ZoneOffset.ofHours(1),
                MapConversions.toZoneOffset(Integer.valueOf(3600), mockConverter));

        assertEquals("Long -7200 should map to -02:00", ZoneOffset.ofHours(-2),
                MapConversions.toZoneOffset(Long.valueOf(-7200L), mockConverter));

        // 5. Fallback to Converter when type is unknown
        //    Use a non‑null Map that does not contain any of the keys that MapConversions looks for.
        Map<String, Object> unknown = new HashMap<>();
        ZoneOffset fallbackOffset = ZoneOffset.ofHoursMinutes(9, 45);
        Mockito.when(mockConverter.convert(unknown, ZoneOffset.class)).thenReturn(fallbackOffset);

        assertSame("Unknown type should be delegated to the Converter",
                fallbackOffset,
                MapConversions.toZoneOffset(unknown, mockConverter));

        // Verify that the mock was called exactly once for the unknown case
        Mockito.verify(mockConverter, Mockito.times(1)).convert(unknown, ZoneOffset.class);
    }
}
