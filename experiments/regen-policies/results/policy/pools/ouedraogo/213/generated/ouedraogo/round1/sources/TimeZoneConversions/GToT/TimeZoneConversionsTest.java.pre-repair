package com.cedarsoftware.util.convert;

import org.junit.Test;

import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class TimeZoneConversionsTest {

    /** The conversion methods ignore the {@code Converter} argument, so a {@code null}
     *  placeholder is sufficient for all tests. */
    private static final Converter DUMMY_CONVERTER = null;

    /* -------------------------------------------------------------
     *  toString(Object, Converter)
     * ------------------------------------------------------------- */

    @Test
    public void testToStringTypical() {
        TimeZone tz = TimeZone.getTimeZone("America/New_York");
        String result = TimeZoneConversions.toString(tz, DUMMY_CONVERTER);
        assertEquals("America/New_York", result);
    }

    @Test(expected = NullPointerException.class)
    public void testToStringNullInput() {
        TimeZoneConversions.toString(null, DUMMY_CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void testToStringWrongType() {
        TimeZoneConversions.toString("not-a-timezone", DUMMY_CONVERTER);
    }

    /* -------------------------------------------------------------
     *  toZoneId(Object, Converter)
     * ------------------------------------------------------------- */

    @Test
    public void testToZoneIdTypical() {
        TimeZone tz = TimeZone.getTimeZone("Europe/Paris");
        ZoneId zoneId = TimeZoneConversions.toZoneId(tz, DUMMY_CONVERTER);
        assertEquals(ZoneId.of("Europe/Paris"), zoneId);
    }

    @Test(expected = NullPointerException.class)
    public void testToZoneIdNullInput() {
        TimeZoneConversions.toZoneId(null, DUMMY_CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void testToZoneIdWrongType() {
        TimeZoneConversions.toZoneId(12345, DUMMY_CONVERTER);
    }

    /* -------------------------------------------------------------
     *  toMap(Object, Converter)
     * ------------------------------------------------------------- */

    @Test
    public void testToMapTypical() {
        TimeZone tz = TimeZone.getTimeZone("UTC");
        Map<String, Object> map = TimeZoneConversions.toMap(tz, DUMMY_CONVERTER);
        assertNotNull(map);
        assertEquals(1, map.size());
        assertEquals("UTC", map.get(MapConversions.ZONE));
    }

    @Test(expected = NullPointerException.class)
    public void testToMapNullInput() {
        TimeZoneConversions.toMap(null, DUMMY_CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void testToMapWrongType() {
        TimeZoneConversions.toMap(new Object(), DUMMY_CONVERTER);
    }

    /* -------------------------------------------------------------
     *  toZoneOffset(Object, Converter)
     * ------------------------------------------------------------- */

    @Test
    public void testToZoneOffsetWholeHourPositive() {
        TimeZone tz = TimeZone.getTimeZone("Asia/Tokyo"); // UTC+9
        ZoneOffset offset = TimeZoneConversions.toZoneOffset(tz, DUMMY_CONVERTER);
        assertEquals(ZoneOffset.ofHours(9), offset);
    }

    @Test
    public void testToZoneOffsetWholeHourNegative() {
        TimeZone tz = TimeZone.getTimeZone("America/Los_Angeles"); // UTC‑8 (standard time)
        ZoneOffset offset = TimeZoneConversions.toZoneOffset(tz, DUMMY_CONVERTER);
        assertEquals(ZoneOffset.ofHours(-8), offset);
    }

    @Test
    public void testToZoneOffsetNonWholeHour() {
        // Newfoundland has a 30‑minute offset (UTC‑3:30)
        TimeZone tz = TimeZone.getTimeZone("America/St_Johns");
        ZoneOffset offset = TimeZoneConversions.toZoneOffset(tz, DUMMY_CONVERTER);
        assertEquals(ZoneOffset.ofHoursMinutes(-3, -30), offset);
    }

    @Test(expected = NullPointerException.class)
    public void testToZoneOffsetNullInput() {
        TimeZoneConversions.toZoneOffset(null, DUMMY_CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void testToZoneOffsetWrongType() {
        TimeZoneConversions.toZoneOffset(Boolean.TRUE, DUMMY_CONVERTER);
    }
}
