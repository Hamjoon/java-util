package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.convert.TimeZoneConversions;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import java.util.Map;
import java.util.TimeZone;
import java.time.ZoneId;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class TimeZoneConversionsTest {

    // -----------------------------------------------------------------
    // Helper to create a dummy Converter – the conversion methods do
    // not actually use the Converter, but the signature requires it.
    // -----------------------------------------------------------------
    private Converter dummyConverter() {
        return new Converter(new ConverterOptions());
    }

    // -----------------------------------------------------------------
    // toString(Object, Converter) tests
    // -----------------------------------------------------------------
    @Test
    public void toString_ShouldReturnTimeZoneId_ForStandardZone() {
        TimeZone tz = TimeZone.getTimeZone("America/New_York");
        String result = TimeZoneConversions.toString(tz, dummyConverter());

        assertEquals("America/New_York", result);
    }

    @Test
    public void toString_ShouldReturnTimeZoneId_ForGMTOffset() {
        TimeZone tz = TimeZone.getTimeZone("GMT+02:00");
        String result = TimeZoneConversions.toString(tz, dummyConverter());

        // TimeZone normalises the ID format; for GMT offsets it returns the same string
        assertEquals("GMT+02:00", result);
    }

    @Test(expected = NullPointerException.class)
    public void toString_ShouldThrowNPE_WhenSourceIsNull() {
        TimeZoneConversions.toString(null, dummyConverter());
    }

    // -----------------------------------------------------------------
    // toZoneId(Object, Converter) tests
    // -----------------------------------------------------------------
    @Test
    public void toZoneId_ShouldConvertToEquivalentZoneId() {
        TimeZone tz = TimeZone.getTimeZone("Europe/Paris");
        ZoneId zoneId = TimeZoneConversions.toZoneId(tz, dummyConverter());

        assertEquals(ZoneId.of("Europe/Paris"), zoneId);
    }

    @Test
    public void toZoneId_ShouldHandleGMTOffset() {
        TimeZone tz = TimeZone.getTimeZone("GMT-05:00");
        ZoneId zoneId = TimeZoneConversions.toZoneId(tz, dummyConverter());

        // ZoneId.of will produce the same offset based ID
        assertEquals(ZoneId.of("GMT-05:00"), zoneId);
    }

    @Test(expected = NullPointerException.class)
    public void toZoneId_ShouldThrowNPE_WhenSourceIsNull() {
        TimeZoneConversions.toZoneId(null, dummyConverter());
    }

    // -----------------------------------------------------------------
    // toMap(Object, Converter) tests
    // -----------------------------------------------------------------
    @Test
    public void toMap_ShouldContainSingleEntry_WithZoneKeyAndIdValue() {
        TimeZone tz = TimeZone.getTimeZone("Asia/Tokyo");
        Map<String, Object> map = TimeZoneConversions.toMap(tz, dummyConverter());

        // Verify map type – it should be a CompactLinkedMap (subclass of Map)
        assertTrue(map instanceof CompactLinkedMap);

        // Verify content
        assertThat(map.entrySet(), hasSize(1));
        assertThat(map, hasEntry(MapConversions.ZONE, (Object) tz.getID()));
    }

    @Test
    public void toMap_ShouldWorkWithGMTOffsetId() {
        TimeZone tz = TimeZone.getTimeZone("GMT+03:30");
        Map<String, Object> map = TimeZoneConversions.toMap(tz, dummyConverter());

        assertThat(map, hasEntry(MapConversions.ZONE, (Object) "GMT+03:30"));
        assertThat(map.entrySet(), hasSize(1));
    }

    @Test(expected = NullPointerException.class)
    public void toMap_ShouldThrowNPE_WhenSourceIsNull() {
        TimeZoneConversions.toMap(null, dummyConverter());
    }

    // -----------------------------------------------------------------
    // Additional sanity check – ensure that the same Converter instance
    // can be reused across multiple conversions without side‑effects.
    // -----------------------------------------------------------------
    @Test
    public void multipleConversions_WithSameConverter_ShouldSucceed() {
        Converter converter = dummyConverter();

        TimeZone tz1 = TimeZone.getTimeZone("Europe/London");
        TimeZone tz2 = TimeZone.getTimeZone("America/Los_Angeles");

        // toString
        assertEquals("Europe/London", TimeZoneConversions.toString(tz1, converter));
        assertEquals("America/Los_Angeles", TimeZoneConversions.toString(tz2, converter));

        // toZoneId
        assertEquals(ZoneId.of("Europe/London"), TimeZoneConversions.toZoneId(tz1, converter));
        assertEquals(ZoneId.of("America/Los_Angeles"), TimeZoneConversions.toZoneId(tz2, converter));

        // toMap
        Map<String, Object> map1 = TimeZoneConversions.toMap(tz1, converter);
        Map<String, Object> map2 = TimeZoneConversions.toMap(tz2, converter);

        assertThat(map1, hasEntry(MapConversions.ZONE, (Object) "Europe/London"));
        assertThat(map2, hasEntry(MapConversions.ZONE, (Object) "America/Los_Angeles"));
    }
}
