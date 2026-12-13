package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import java.time.ZoneId;
import java.util.Map;
import java.util.TimeZone;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeZoneConversionsTest {

    /** Helper to create a dummy Converter – the implementation is not used by the methods under test. */
    private static Converter dummyConverter() {
        // Converter requires a ConverterOptions instance; use the default constructor.
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToString_ReturnsTimeZoneId() {
        Converter conv = dummyConverter();

        TimeZone utc = TimeZone.getTimeZone("UTC");
        assertEquals("UTC", TimeZoneConversions.toString(utc, conv));

        TimeZone ny = TimeZone.getTimeZone("America/New_York");
        assertEquals("America/New_York", TimeZoneConversions.toString(ny, conv));

        TimeZone custom = TimeZone.getTimeZone("GMT+02:00");
        assertEquals("GMT+02:00", TimeZoneConversions.toString(custom, conv));
    }

    @Test(expected = NullPointerException.class)
    public void testToString_NullInputThrowsNPE() {
        Converter conv = dummyConverter();
        TimeZoneConversions.toString(null, conv);
    }

    @Test
    public void testToZoneId_ConvertsCorrectly() {
        Converter conv = dummyConverter();

        TimeZone utc = TimeZone.getTimeZone("UTC");
        ZoneId utcId = TimeZoneConversions.toZoneId(utc, conv);
        assertEquals(ZoneId.of("UTC"), utcId);

        TimeZone tokyo = TimeZone.getTimeZone("Asia/Tokyo");
        ZoneId tokyoId = TimeZoneConversions.toZoneId(tokyo, conv);
        assertEquals(ZoneId.of("Asia/Tokyo"), tokyoId);
    }

    @Test(expected = NullPointerException.class)
    public void testToZoneId_NullInputThrowsNPE() {
        Converter conv = dummyConverter();
        TimeZoneConversions.toZoneId(null, conv);
    }

    @Test
    public void testToMap_ContainsCorrectZoneEntry() {
        Converter conv = dummyConverter();

        TimeZone london = TimeZone.getTimeZone("Europe/London");
        Map<String, Object> result = TimeZoneConversions.toMap(london, conv);

        // The map should be a CompactLinkedMap (subclass of Map)
        assertTrue(result instanceof CompactLinkedMap);

        // It must contain exactly one entry with key MapConversions.ZONE
        assertEquals(1, result.size());
        assertTrue(result.containsKey(MapConversions.ZONE));
        assertEquals("Europe/London", result.get(MapConversions.ZONE));
    }

    @Test
    public void testToMap_IndependenceFromOriginalTimeZone() {
        Converter conv = dummyConverter();

        TimeZone tz = TimeZone.getTimeZone("GMT-05:00");
        Map<String, Object> map = TimeZoneConversions.toMap(tz, conv);

        // Changing the original TimeZone does not affect the map (TimeZone is immutable wrt ID)
        // but we verify that the map value is a snapshot, not a reference to the TimeZone object.
        assertNotSame(tz, map.get(MapConversions.ZONE));
        assertEquals("GMT-05:00", map.get(MapConversions.ZONE));
    }

    @Test(expected = NullPointerException.class)
    public void testToMap_NullInputThrowsNPE() {
        Converter conv = dummyConverter();
        TimeZoneConversions.toMap(null, conv);
    }
}
