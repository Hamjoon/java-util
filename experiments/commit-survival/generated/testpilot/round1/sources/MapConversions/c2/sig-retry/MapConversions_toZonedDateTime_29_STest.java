package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link MapConversions#toZonedDateTime(Object, Converter)}.
 *
 * The original test passed a {@link java.util.Date} directly to the method.
 * {@code MapConversions.toZonedDateTime} expects a {@link java.util.Map}
 * representation of the date‑time components, so the call caused a
 * {@code ClassCastException}. This fixed test supplies a proper map and also
 * verifies conversion from an ISO‑8601 string (which the method handles
 * specially).
 */
public class MapConversions_toZonedDateTime_29_STest {

    @Test
    public void testToZonedDateTimeFromMap() {
        // Arrange – a mock Converter (the implementation under test does not use it for the
        // types we are exercising, but the method signature requires it)
        Converter converter = Mockito.mock(Converter.class);

        // ---- 1. Convert a map representing the epoch (1970‑01‑01T00:00:00) ----
        Map<String, Object> epochMap = new HashMap<>();
        epochMap.put("year",   1970);
        epochMap.put("month",  1);
        epochMap.put("day",    1);
        epochMap.put("hour",   0);
        epochMap.put("minute", 0);
        epochMap.put("second", 0);
        epochMap.put("zone",   ZoneId.systemDefault().toString());

        ZonedDateTime expectedFromMap = ZonedDateTime.ofInstant(
                java.time.Instant.ofEpochMilli(0L), ZoneId.systemDefault());

        ZonedDateTime actualFromMap = MapConversions.toZonedDateTime(epochMap, converter);

        assertEquals("Conversion from map should produce the epoch ZonedDateTime in the system default zone",
                expectedFromMap, actualFromMap);
    }

    @Test
    public void testToZonedDateTimeFromString() {
        // Arrange – a mock Converter
        Converter converter = Mockito.mock(Converter.class);

        // ---- 2. Convert an ISO‑8601 String with an explicit offset ---------------
        String isoString = "2023-08-15T12:34:56+02:00";
        ZonedDateTime expectedFromString = ZonedDateTime.parse(isoString);
        ZonedDateTime actualFromString = MapConversions.toZonedDateTime(isoString, converter);

        assertEquals("Conversion from ISO‑8601 string should produce the exact ZonedDateTime",
                expectedFromString, actualFromString);
    }
}
