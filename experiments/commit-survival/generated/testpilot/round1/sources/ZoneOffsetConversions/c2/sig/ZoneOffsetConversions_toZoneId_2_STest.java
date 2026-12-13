package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.convert.ZoneOffsetConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Map;

/**
 * Tests for {@link ZoneOffsetConversions#toZoneId(Object, Converter)}.
 */
public class ZoneOffsetConversions_toZoneId_2_STest {

    @Test
    public void testToZoneId() {
        // 1. Direct ZoneOffset instance – should be returned unchanged (ZoneOffset is a ZoneId)
        ZoneOffset offset = ZoneOffset.ofHoursMinutes(2, 0);
        ZoneId fromOffset = ZoneOffsetConversions.toZoneId(offset, null);
        assertSame("When a ZoneOffset is supplied it should be returned unchanged", offset, fromOffset);

        // 2. String representation of an offset – should be parsed to a ZoneOffset (which is a ZoneId)
        String offsetString = "+02:00";
        ZoneId fromString = ZoneOffsetConversions.toZoneId(offsetString, null);
        assertEquals("String offset should be parsed to the correct ZoneOffset",
                ZoneOffset.ofHoursMinutes(2, 0), fromString);

        // 3. Map containing an offset value – the Converter should be used to turn the map value
        //    into a ZoneOffset, which is then returned as a ZoneId.
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("offset", "+03:00");

        // Mock a Converter that knows how to convert the string "+03:00" to a ZoneOffset
        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        ZoneOffset expectedOffset = ZoneOffset.ofHours(3);
        Mockito.when(mockConverter.convert(Mockito.eq("+03:00"), Mockito.eq(ZoneOffset.class)))
               .thenReturn(expectedOffset);

        ZoneId fromMap = ZoneOffsetConversions.toZoneId(map, mockConverter);
        assertEquals("Map conversion should yield the ZoneOffset produced by the Converter",
                expectedOffset, fromMap);

        // Verify that the mock Converter was actually invoked with the expected arguments
        Mockito.verify(mockConverter).convert("+03:00", ZoneOffset.class);
    }
}
