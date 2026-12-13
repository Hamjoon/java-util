package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimeZoneConversions;
import com.cedarsoftware.util.CompactMap;
import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.time.ZoneId;
import java.util.HashMap;
import java.util.Map;
import java.util.TimeZone;

/**
 * Tests for {@link TimeZoneConversions#toZoneId(Object, Converter)}.
 */
public class TimeZoneConversions_toZoneId_2_STest {

    @Test
    public void testToZoneId() {
        // Mock a Converter that will be used for the fallback case.
        Converter mockConverter = Mockito.mock(Converter.class);
        ZoneId fallbackZone = ZoneId.of("UTC");
        // When the converter is asked to convert an Integer to ZoneId, return the fallback zone.
        Mockito.when(mockConverter.convert(Mockito.eq(42), Mockito.eq(ZoneId.class))).thenReturn(fallbackZone);
        // For any other unexpected conversion, just return null (the method under test should never call it).
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(ZoneId.class))).thenReturn(null);

        // 1. Null input should return null without invoking the converter.
        assertNull(TimeZoneConversions.toZoneId(null, mockConverter));
        Mockito.verifyNoInteractions(mockConverter);

        // 2. Input already a ZoneId should be returned unchanged.
        ZoneId original = ZoneId.of("Asia/Tokyo");
        ZoneId resultZoneId = TimeZoneConversions.toZoneId(original, mockConverter);
        assertSame("ZoneId instance should be returned unchanged", original, resultZoneId);
        Mockito.verifyNoMoreInteractions(mockConverter);

        // 3. java.util.TimeZone should be converted via its toZoneId() method.
        TimeZone tz = TimeZone.getTimeZone("Europe/Paris");
        resultZoneId = TimeZoneConversions.toZoneId(tz, mockConverter);
        assertEquals("TimeZone should be converted to its ZoneId", tz.toZoneId(), resultZoneId);
        Mockito.verifyNoMoreInteractions(mockConverter);

        // 4. String representation of a zone ID should be parsed.
        String zoneString = "America/Los_Angeles";
        resultZoneId = TimeZoneConversions.toZoneId(zoneString, mockConverter);
        assertEquals("String should be parsed to ZoneId", ZoneId.of(zoneString), resultZoneId);
        Mockito.verifyNoMoreInteractions(mockConverter);

        // 5. Map containing an "id" entry should be interpreted as a zone ID.
        Map<String, Object> map = new HashMap<>();
        map.put("id", "Europe/London");
        resultZoneId = TimeZoneConversions.toZoneId(map, mockConverter);
        assertEquals("Map with key 'id' should be converted to ZoneId", ZoneId.of("Europe/London"), resultZoneId);
        Mockito.verifyNoMoreInteractions(mockConverter);

        // 6. Fallback: an unsupported type should trigger the Converter.
        Integer unsupported = 42;
        resultZoneId = TimeZoneConversions.toZoneId(unsupported, mockConverter);
        assertEquals("Converter should supply the ZoneId for unsupported types", fallbackZone, resultZoneId);
        Mockito.verify(mockConverter, Mockito.times(1)).convert(unsupported, ZoneId.class);
    }
}
