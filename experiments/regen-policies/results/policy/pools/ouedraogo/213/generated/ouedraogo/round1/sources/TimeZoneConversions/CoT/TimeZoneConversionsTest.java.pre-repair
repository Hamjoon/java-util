package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimeZoneConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;

import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class TimeZoneConversionsTest {

    // ------------------------------------------------------------------------
    // Helper – a dummy Converter instance (the methods under test do not use it)
    // ------------------------------------------------------------------------
    private static final Converter DUMMY_CONVERTER = new Converter(new ConverterOptions());

    // ------------------------------------------------------------------------
    // 1. Tests for toString(Object, Converter)
    // ------------------------------------------------------------------------

    @Test
    public void testToString_Basic() {
        TimeZone tz = TimeZone.getTimeZone("UTC");
        String result = TimeZoneConversions.toString(tz, DUMMY_CONVERTER);
        assertEquals("UTC", result);
    }

    @Test(expected = NullPointerException.class)
    public void testToString_NullFrom() {
        TimeZoneConversions.toString(null, DUMMY_CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void testToString_InvalidFrom() {
        TimeZoneConversions.toString("not a TimeZone", DUMMY_CONVERTER);
    }

    // ------------------------------------------------------------------------
    // 2. Tests for toZoneId(Object, Converter)
    // ------------------------------------------------------------------------

    @Test
    public void testToZoneId_Basic() {
        TimeZone tz = TimeZone.getTimeZone("America/New_York");
        ZoneId zoneId = TimeZoneConversions.toZoneId(tz, DUMMY_CONVERTER);
        assertEquals(tz.toZoneId(), zoneId);
    }

    @Test(expected = NullPointerException.class)
    public void testToZoneId_NullFrom() {
        TimeZoneConversions.toZoneId(null, DUMMY_CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void testToZoneId_InvalidFrom() {
        TimeZoneConversions.toZoneId(12345, DUMMY_CONVERTER);
    }

    // ------------------------------------------------------------------------
    // 3. Tests for toMap(Object, Converter)
    // ------------------------------------------------------------------------

    @Test
    public void testToMap_Basic() {
        TimeZone tz = TimeZone.getTimeZone("Europe/Paris");
        Map<String, Object> map = TimeZoneConversions.toMap(tz, DUMMY_CONVERTER);
        assertNotNull(map);
        assertTrue(map.containsKey(MapConversions.ZONE));
        assertEquals(tz.getID(), map.get(MapConversions.ZONE));
    }

    @Test(expected = NullPointerException.class)
    public void testToMap_NullFrom() {
        TimeZoneConversions.toMap(null, DUMMY_CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void testToMap_InvalidFrom() {
        TimeZoneConversions.toMap(new Object(), DUMMY_CONVERTER);
    }

    // ------------------------------------------------------------------------
    // 4. Tests for toZoneOffset(Object, Converter)
    // ------------------------------------------------------------------------

    @Test
    public void testToZoneOffset_UTC() {
        TimeZone tz = TimeZone.getTimeZone("UTC");
        ZoneOffset offset = TimeZoneConversions.toZoneOffset(tz, DUMMY_CONVERTER);
        assertEquals(ZoneOffset.UTC, offset);
    }

    @Test
    public void testToZoneOffset_HalfHourOffset() {
        // Asia/Kolkata is UTC+05:30
        TimeZone tz = TimeZone.getTimeZone("Asia/Kolkata");
        ZoneOffset offset = TimeZoneConversions.toZoneOffset(tz, DUMMY_CONVERTER);
        ZoneOffset expected = ZoneOffset.ofHoursMinutes(5, 30);
        assertEquals(expected, offset);
    }

    @Test
    public void testToZoneOffset_MaxPositiveOffset() {
        // Pacific/Kiritimati is UTC+14:00 (the maximum positive offset allowed by ZoneOffset)
        TimeZone tz = TimeZone.getTimeZone("Pacific/Kiritimati");
        ZoneOffset offset = TimeZoneConversions.toZoneOffset(tz, DUMMY_CONVERTER);
        ZoneOffset expected = ZoneOffset.ofHours(14);
        assertEquals(expected, offset);
    }

    @Test
    public void testToZoneOffset_MaxNegativeOffset() {
        // Etc/GMT+12 corresponds to UTC-12:00 (the maximum negative offset allowed by ZoneOffset)
        TimeZone tz = TimeZone.getTimeZone("Etc/GMT+12");
        ZoneOffset offset = TimeZoneConversions.toZoneOffset(tz, DUMMY_CONVERTER);
        ZoneOffset expected = ZoneOffset.ofHours(-12);
        assertEquals(expected, offset);
    }

    @Test(expected = NullPointerException.class)
    public void testToZoneOffset_NullFrom() {
        TimeZoneConversions.toZoneOffset(null, DUMMY_CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void testToZoneOffset_InvalidFrom() {
        TimeZoneConversions.toZoneOffset(Boolean.TRUE, DUMMY_CONVERTER);
    }

    // ------------------------------------------------------------------------
    // 5. Edge case: raw offset that would produce a ZoneOffset outside the allowed range.
    //    Java's ZoneOffset.ofTotalSeconds throws an exception if the total seconds
    //    are not in the range [-18:00, +18:00]. We simulate this by creating a
    //    custom TimeZone subclass (via reflection) whose getRawOffset returns a value
    //    beyond the allowed range.
    // ------------------------------------------------------------------------
    @Test(expected = java.time.DateTimeException.class)
    public void testToZoneOffset_OffsetBeyondRange() {
        // Create an anonymous subclass of TimeZone that returns an illegal offset
        TimeZone illegalTz = new TimeZone() {
            @Override
            public String getID() {
                return "Illegal/Offset";
            }

            @Override
            public int getRawOffset() {
                // 20 hours in milliseconds -> 20*3600*1000 = 72_000_000 (beyond +18:00)
                return 20 * 3600 * 1000;
            }

            @Override
            public void setRawOffset(int offsetMillis) { /* no‑op */ }

            @Override
            public int getOffset(long date) { return getRawOffset(); }

            @Override
            public boolean useDaylightTime() { return false; }

            @Override
            public boolean inDaylightTime(java.util.Date date) { return false; }

            @Override
            public Object clone() { return this; }
        };
        // This call should trigger ZoneOffset.ofTotalSeconds throwing DateTimeException
        TimeZoneConversions.toZoneOffset(illegalTz, DUMMY_CONVERTER);
    }
}
