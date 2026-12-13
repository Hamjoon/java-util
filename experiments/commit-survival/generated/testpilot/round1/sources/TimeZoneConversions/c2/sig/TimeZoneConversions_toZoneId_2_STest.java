package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.convert.TimeZoneConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.TimeZone;
import org.mockito.Mockito;

/**
 * Tests for {@link TimeZoneConversions#toZoneId(Object, Converter)}.
 */
public class TimeZoneConversions_toZoneId_2_STest {

    @Test
    public void testToZoneId() {
        // 1. Convert from a String zone ID
        assertEquals(ZoneId.of("America/New_York"),
                TimeZoneConversions.toZoneId("America/New_York", null));

        // 2. Convert from a java.util.TimeZone instance
        TimeZone tz = TimeZone.getTimeZone("UTC");
        assertEquals(ZoneId.of("UTC"),
                TimeZoneConversions.toZoneId(tz, null));

        // 3. Convert from a ZoneOffset (which already implements ZoneId)
        ZoneOffset offset = ZoneOffset.ofHours(-5);
        assertEquals(offset,
                TimeZoneConversions.toZoneId(offset, null));

        // 4. Convert from a Map that contains an "id" entry
        CompactLinkedMap map = new CompactLinkedMap();
        map.put("id", "Europe/Paris");
        assertEquals(ZoneId.of("Europe/Paris"),
                TimeZoneConversions.toZoneId(map, null));

        // 5. Fallback conversion via a supplied Converter for an unsupported type
        Converter mockConverter = Mockito.mock(Converter.class);
        ZoneId fallbackZone = ZoneId.of("GMT");
        Mockito.when(mockConverter.convert(ZoneId.class, 5)).thenReturn(fallbackZone);
        assertEquals(fallbackZone,
                TimeZoneConversions.toZoneId(5, mockConverter));

        // 6. Null input should return null
        assertNull(TimeZoneConversions.toZoneId(null, null));
    }
}
