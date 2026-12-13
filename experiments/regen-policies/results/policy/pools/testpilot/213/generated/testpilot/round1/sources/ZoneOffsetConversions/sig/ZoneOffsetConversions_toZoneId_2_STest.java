package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZoneOffsetConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link ZoneOffsetConversions#toZoneId(Object, Converter)}.
 */
public class ZoneOffsetConversions_toZoneId_2_STest {

    @Test
    public void testToZoneId() {
        // Mock Converter – only needed for the Map‑to‑ZoneId path.
        Converter converter = Mockito.mock(Converter.class);

        // 1. Input already a ZoneId – should be returned unchanged.
        ZoneId zoneId = ZoneId.of("Europe/Paris");
        assertSame("When the source is already a ZoneId it must be returned unchanged",
                zoneId, ZoneOffsetConversions.toZoneId(zoneId, converter));

        // 2. Input a ZoneOffset – ZoneOffset is a subclass of ZoneId, so the same instance should be returned.
        ZoneOffset offset = ZoneOffset.ofHoursMinutes(2, 0);
        ZoneId fromOffset = ZoneOffsetConversions.toZoneId(offset, converter);
        assertSame("ZoneOffset should be returned as‑is because it already is a ZoneId", offset, fromOffset);

        // 3. Input a String – the method should parse the string via ZoneId.of().
        ZoneId fromString = ZoneOffsetConversions.toZoneId("Z", converter);
        assertEquals("String \"Z\" must be converted to UTC ZoneOffset", ZoneOffset.UTC, fromString);

        // 4. Input a Map – the method delegates to the supplied Converter.
        Map<String, String> map = new HashMap<>();
        map.put("offset", "+03:00");
        ZoneId expectedFromMap = ZoneId.of("+03:00");
        Mockito.when(converter.convertIfNecessary(map, ZoneId.class)).thenReturn(expectedFromMap);

        ZoneId fromMap = ZoneOffsetConversions.toZoneId(map, converter);
        assertSame("When a Map is supplied the conversion should be delegated to the Converter",
                expectedFromMap, fromMap);
    }
}
