package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.hamcrest.Matchers;
import org.mockito.Mockito;

import java.time.ZoneId;
import java.time.DateTimeException;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link MapConversions#toZoneId(Object, Converter)}.
 */
public class MapConversions_toZoneId_36_STest {

    @Test
    public void testToZoneId() {
        // Arrange – a mock Converter (the implementation under test does not use it for the cases below)
        Converter converter = Mockito.mock(Converter.class);

        // 1. Convert a valid zone ID supplied inside a Map (the method expects a Map with an "id" entry)
        String zoneString = "America/New_York";
        Map<String, Object> mapWithString = new HashMap<>();
        mapWithString.put("id", zoneString);
        ZoneId fromString = MapConversions.toZoneId(mapWithString, converter);
        assertEquals("Map with a valid zone ID string should be converted to the correct ZoneId",
                ZoneId.of(zoneString), fromString);

        // 2. Convert a java.util.TimeZone supplied inside a Map (the method extracts the ID from the map)
        String tzId = "Europe/Paris";
        Map<String, Object> mapWithTimeZone = new HashMap<>();
        mapWithTimeZone.put("id", tzId);
        ZoneId fromTimeZone = MapConversions.toZoneId(mapWithTimeZone, converter);
        assertEquals("Map with a TimeZone ID should be converted to the same ZoneId",
                ZoneId.of(tzId), fromTimeZone);

        // 3. Pass an already‑converted ZoneId (should be returned unchanged)
        ZoneId original = ZoneId.of("Asia/Tokyo");
        ZoneId fromZoneId = MapConversions.toZoneId(original, converter);
        assertSame("If the object is already a ZoneId it should be returned as‑is", original, fromZoneId);

        // 4. Null input should yield null (the method is documented to behave this way)
        ZoneId fromNull = MapConversions.toZoneId(null, converter);
        assertNull("Null input should result in null output", fromNull);

        // 5. Invalid zone ID supplied inside a Map should cause a DateTimeException (or a subclass)
        Map<String, Object> mapInvalid = new HashMap<>();
        mapInvalid.put("id", "Invalid/Zone");
        try {
            MapConversions.toZoneId(mapInvalid, converter);
            fail("Expected a DateTimeException for an invalid zone ID string");
        } catch (Exception e) {
            // The exact exception type may vary (DateTimeException, IllegalArgumentException, etc.)
            assertThat("Exception should be a DateTimeException or its subclass",
                    e, Matchers.instanceOf(DateTimeException.class));
        }
    }
}
