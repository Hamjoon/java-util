package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZoneOffsetConversions;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.TimeZone;

import static com.cedarsoftware.util.convert.MapConversions.ZONE_OFFSET;
import static org.junit.Assert.*;

public class ZoneOffsetConversionsTest {

    /* -------------------------------------------------------------
     *  toMap() tests
     * ------------------------------------------------------------- */

    @Test
    public void toMap_TypicalPositiveOffset_ReturnsCorrectMap() {
        ZoneOffset offset = ZoneOffset.ofHoursMinutes(2, 0); // +02:00
        Map<String, Object> result = ZoneOffsetConversions.toMap(offset, null);

        assertNotNull("Resulting map must not be null", result);
        assertEquals("Map must contain exactly one entry", 1, result.size());
        assertTrue("Map must contain the ZONE_OFFSET key", result.containsKey(ZONE_OFFSET));
        assertEquals("Value must be the ISO‑8601 id of the offset", "+02:00", result.get(ZONE_OFFSET));
    }

    @Test
    public void toMap_ZeroOffset_UtcRepresentedAsZ() {
        ZoneOffset offset = ZoneOffset.UTC; // "Z"
        Map<String, Object> result = ZoneOffsetConversions.toMap(offset, null);

        assertNotNull(result);
        assertEquals("Z", result.get(ZONE_OFFSET));
    }

    @Test
    public void toMap_MaximumPositiveOffset() {
        ZoneOffset offset = ZoneOffset.ofHours(18); // +18:00 – the maximum allowed offset
        Map<String, Object> result = ZoneOffsetConversions.toMap(offset, null);

        assertEquals("+18:00", result.get(ZONE_OFFSET));
    }

    @Test
    public void toMap_MaximumNegativeOffset() {
        ZoneOffset offset = ZoneOffset.ofHours(-18); // -18:00 – the minimum allowed offset
        Map<String, Object> result = ZoneOffsetConversions.toMap(offset, null);

        assertEquals("-18:00", result.get(ZONE_OFFSET));
    }

    @Test(expected = NullPointerException.class)
    public void toMap_NullArgument_ThrowsNPE() {
        ZoneOffsetConversions.toMap(null, null);
    }

    /* -------------------------------------------------------------
     *  toZoneId() tests
     * ------------------------------------------------------------- */

    @Test
    public void toZoneId_WithZoneOffset_ReturnsSameInstance() {
        ZoneOffset offset = ZoneOffset.ofHoursMinutesSeconds(5, 30, 0);
        ZoneId result = ZoneOffsetConversions.toZoneId(offset, null);
        assertSame("Method must return the original ZoneOffset instance", offset, result);
    }

    @Test
    public void toZoneId_WithZoneRegionId_ReturnsSameInstance() {
        ZoneId zoneId = ZoneId.of("Europe/Paris");
        ZoneId result = ZoneOffsetConversions.toZoneId(zoneId, null);
        assertSame("Method must return the original ZoneId instance", zoneId, result);
    }

    @Test(expected = ClassCastException.class)
    public void toZoneId_InvalidObject_ThrowsClassCastException() {
        // Passing a String will cause the internal cast to fail.
        ZoneOffsetConversions.toZoneId("not-a-zone", null);
    }

    /* -------------------------------------------------------------
     *  toTimeZone() tests
     * ------------------------------------------------------------- */

    @Test
    public void toTimeZone_Utc_ReturnsGMT() {
        TimeZone tz = ZoneOffsetConversions.toTimeZone(ZoneOffset.UTC, null);
        assertEquals("GMT", tz.getID());
        assertEquals(0, tz.getRawOffset());
    }

    @Test
    public void toTimeZone_PositiveOffset_ReturnsGmtWithId() {
        ZoneOffset offset = ZoneOffset.ofHoursMinutes(2, 30); // +02:30
        TimeZone tz = ZoneOffsetConversions.toTimeZone(offset, null);
        assertEquals("GMT+02:30", tz.getID());
        assertEquals(offset.getTotalSeconds() * 1000L, tz.getRawOffset());
    }

    @Test
    public void toTimeZone_NegativeOffset_ReturnsGmtWithId() {
        ZoneOffset offset = ZoneOffset.ofHoursMinutes(-5, -45); // -05:45
        TimeZone tz = ZoneOffsetConversions.toTimeZone(offset, null);
        assertEquals("GMT-05:45", tz.getID());
        assertEquals(offset.getTotalSeconds() * 1000L, tz.getRawOffset());
    }

    @Test
    public void toTimeZone_WithSecondsComponent() {
        // ZoneOffset supports seconds as well (e.g., +01:02:03)
        ZoneOffset offset = ZoneOffset.ofHoursMinutesSeconds(1, 2, 3);
        TimeZone tz = ZoneOffsetConversions.toTimeZone(offset, null);
        assertEquals("GMT+01:02:03", tz.getID());
        assertEquals(offset.getTotalSeconds() * 1000L, tz.getRawOffset());
    }

    @Test(expected = NullPointerException.class)
    public void toTimeZone_NullArgument_ThrowsNPE() {
        ZoneOffsetConversions.toTimeZone(null, null);
    }
}
