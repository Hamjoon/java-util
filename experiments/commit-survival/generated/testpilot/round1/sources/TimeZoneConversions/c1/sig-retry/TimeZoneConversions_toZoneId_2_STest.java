package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.ZoneId;
import java.util.Map;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class TimeZoneConversions_toZoneId_2_STest {

    @Test
    public void testToZoneId() {
        // The current implementation throws NPE for a null source, so we assert that behaviour.
        assertThrows(NullPointerException.class,
                () -> TimeZoneConversions.toZoneId(null, null));

        // already a ZoneId – should be returned unchanged
        ZoneId utc = ZoneId.of("UTC");
        assertSame(utc, TimeZoneConversions.toZoneId(utc, null));

        // java.util.TimeZone – should be converted via toZoneId()
        TimeZone nyTz = TimeZone.getTimeZone("America/New_York");
        ZoneId nyZoneId = TimeZoneConversions.toZoneId(nyTz, null);
        assertEquals(ZoneId.of("America/New_York"), nyZoneId);

        // String – should be parsed as a ZoneId
        ZoneId london = TimeZoneConversions.toZoneId("Europe/London", null);
        assertEquals(ZoneId.of("Europe/London"), london);

        // Map with an "id" entry – should be interpreted as a ZoneId id
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("id", "Asia/Tokyo");
        ZoneId tokyo = TimeZoneConversions.toZoneId(map, null);
        assertEquals(ZoneId.of("Asia/Tokyo"), tokyo);

        // Fallback to the provided Converter when the type is not directly handled
        Converter mockConverter = Mockito.mock(Converter.class);
        ZoneId sydney = ZoneId.of("Australia/Sydney");
        Mockito.when(mockConverter.convert("CustomZone", ZoneId.class)).thenReturn(sydney);

        ZoneId result = TimeZoneConversions.toZoneId("CustomZone", mockConverter);
        assertSame(sydney, result);
        Mockito.verify(mockConverter).convert("CustomZone", ZoneId.class);
    }
}
