package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.convert.ZoneOffsetConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Map;

import static org.junit.Assert.*;

public class ZoneOffsetConversions_toZoneId_2_STest {

    @Test
    public void testToZoneId() {
        // -------------------------------------------------
        // 1. Direct ZoneOffset instance – should be returned unchanged
        // -------------------------------------------------
        ZoneOffset offset = ZoneOffset.ofHoursMinutes(2, 30);
        ZoneId fromOffset = ZoneOffsetConversions.toZoneId(offset, Mockito.mock(Converter.class));
        assertSame("When a ZoneOffset is supplied the same instance should be returned", offset, fromOffset);

        // -------------------------------------------------
        // 2. String representation of an offset – should be parsed
        // -------------------------------------------------
        String offsetString = "+02:30";
        ZoneId fromString = ZoneOffsetConversions.toZoneId(offsetString, Mockito.mock(Converter.class));
        assertEquals("String offset should be parsed to a ZoneOffset", ZoneOffset.of(offsetString), fromString);

        // -------------------------------------------------
        // 3. Map containing an "offset" entry – should be interpreted
        // -------------------------------------------------
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("offset", "+01:00");
        ZoneId fromMap = ZoneOffsetConversions.toZoneId(map, Mockito.mock(Converter.class));
        assertEquals("Map with an 'offset' key should be parsed to a ZoneOffset", ZoneOffset.ofHours(1), fromMap);
    }
}
