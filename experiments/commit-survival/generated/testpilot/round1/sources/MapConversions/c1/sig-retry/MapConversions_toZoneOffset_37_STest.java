package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Tests for {@link MapConversions#toZoneOffset(Object, Converter)}.
 *
 * The original test passed raw {@code String} and {@code Number} values directly to
 * {@code MapConversions.toZoneOffset}.  The implementation, however, expects a
 * {@code Map} that contains the data to be converted (e.g. an {@code "offset"}
 * string or a numeric {@code "totalSeconds"} value).  Supplying a raw value caused a
 * {@code ClassCastException} because the method tried to cast the argument to a
 * {@code Map}.  This fixed test builds the appropriate {@code Map} structures
 * before invoking the conversion method.
 */
public class MapConversions_toZoneOffset_37_STest {

    @Test
    public void testToZoneOffset() {
        // Arrange – a mock Converter (the implementation of toZoneOffset does not use it,
        // but the signature requires it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Simple hour offset expressed as a string
        Map<String, Object> mapHourOnly = new HashMap<>();
        mapHourOnly.put("offset", "+02:00");
        ZoneOffset result = MapConversions.toZoneOffset(mapHourOnly, mockConverter);
        assertEquals(ZoneOffset.ofHours(2), result);

        // 2. Hour‑minute offset expressed as a string
        Map<String, Object> mapHourMinute = new HashMap<>();
        mapHourMinute.put("offset", "+05:30");
        assertEquals(ZoneOffset.ofHoursMinutes(5, 30),
                MapConversions.toZoneOffset(mapHourMinute, mockConverter));

        // 3. Numeric offset (seconds) – 3600 seconds = +01:00
        Map<String, Object> mapSeconds = new HashMap<>();
        mapSeconds.put("totalSeconds", 3600);
        assertEquals(ZoneOffset.ofHours(1),
                MapConversions.toZoneOffset(mapSeconds, mockConverter));

        // 4. Numeric offset (minutes) – 90 minutes = +01:30
        // The conversion routine also accepts seconds, so we convert minutes to seconds.
        Map<String, Object> mapMinutes = new HashMap<>();
        mapMinutes.put("totalSeconds", 90 * 60);
        assertEquals(ZoneOffset.ofHoursMinutes(1, 30),
                MapConversions.toZoneOffset(mapMinutes, mockConverter));

        // 5. Null input should yield null
        assertNull(MapConversions.toZoneOffset(null, mockConverter));
    }
}
