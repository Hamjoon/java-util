package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class MapConversions_toZoneId_36_SBTest {

    @Test
    public void testToZoneId() {
        // Mock the Converter that MapConversions will delegate to
        Converter converter = mock(Converter.class);

        // -----------------------------------------------------------------
        // Scenario 1: map contains a "zone" entry – it should be used.
        // -----------------------------------------------------------------
        ZoneId expectedFromZone = ZoneId.of("UTC");
        Map<String, Object> mapWithZone = new HashMap<>();
        mapWithZone.put("zone", "any-zone-string");   // lower‑case key as required by MapConversions

        // Stub the converter to return the expected ZoneId when called with the zone value
        when(converter.convert("any-zone-string", ZoneId.class)).thenReturn(expectedFromZone);

        ZoneId resultFromZone = MapConversions.toZoneId(mapWithZone, converter);
        assertSame("When 'zone' key is present, the converted ZoneId should be returned",
                expectedFromZone, resultFromZone);
        verify(converter, times(1)).convert("any-zone-string", ZoneId.class);

        // Reset interactions for the next scenario
        reset(converter);

        // -----------------------------------------------------------------
        // Scenario 2: map does NOT contain "zone" but contains an "id" entry – it should be used.
        // -----------------------------------------------------------------
        ZoneId expectedFromId = ZoneId.of("America/New_York");
        Map<String, Object> mapWithId = new HashMap<>();
        mapWithId.put("id", "any-id-string");       // lower‑case key as required by MapConversions

        // Stub the converter for the id value
        when(converter.convert("any-id-string", ZoneId.class)).thenReturn(expectedFromId);

        ZoneId resultFromId = MapConversions.toZoneId(mapWithId, converter);
        assertSame("When 'zone' is absent but 'id' is present, the converted ZoneId should be returned",
                expectedFromId, resultFromId);
        verify(converter, times(1)).convert("any-id-string", ZoneId.class);
    }
}
