package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.OffsetTime;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link MapConversions#toOffsetTime(Object, Converter)}.
 */
public class MapConversions_toOffsetTime_26_STest {

    @Test
    public void testToOffsetTime() {
        // Create a mock Converter – we only need it to return a Map when the
        // source is a String, because the real implementation of
        // MapConversions.toOffsetTime first tries to convert the source to a Map.
        Converter converter = Mockito.mock(Converter.class);

        // 1. Null input should yield null.
        assertNull("Null source must return null", MapConversions.toOffsetTime(null, converter));

        // 2. A correctly formatted ISO‑8601 string should be parsed into an OffsetTime.
        //    The mock Converter is stubbed to return a Map that contains the
        //    individual components required by the conversion logic.
        String isoString = "10:15:30+01:00";
        Map<String, Object> timeMap = new HashMap<>();
        timeMap.put("hour",   10);
        timeMap.put("minute", 15);
        timeMap.put("second", 30);
        timeMap.put("nano",   0);
        timeMap.put("offset", "+01:00");   // the offset as a String is accepted by the conversion code

        Mockito.when(converter.convert(isoString, Map.class)).thenReturn(timeMap);

        OffsetTime expected = OffsetTime.of(10, 15, 30, 0, ZoneOffset.ofHours(1));
        OffsetTime fromString = MapConversions.toOffsetTime(isoString, converter);
        assertEquals("String should be converted to the expected OffsetTime", expected, fromString);

        // 3. An existing OffsetTime instance should be returned unchanged (same reference).
        OffsetTime now = OffsetTime.now();
        OffsetTime fromOffsetTime = MapConversions.toOffsetTime(now, converter);
        assertSame("Already an OffsetTime – the same instance must be returned", now, fromOffsetTime);
    }
}
