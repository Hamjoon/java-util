package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZoneOffsetConversions;
import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.ExpectedException;

import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.TimeZone;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ZoneOffsetConversionsTest {

    // ------------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------------
    private static final Converter DUMMY_CONVERTER = null; // not used by the methods under test

    @Rule
    public ExpectedException thrown = ExpectedException.none();

    // ------------------------------------------------------------------------
    // toMap() – normal behaviour
    // ------------------------------------------------------------------------
    @Test
    public void testToMapNormal() {
        ZoneOffset offset = ZoneOffset.ofHoursMinutes(5, 30); // +05:30
        Map<String, Object> result = ZoneOffsetConversions.toMap(offset, DUMMY_CONVERTER);

        assertNotNull("Result map must not be null", result);
        assertTrue("Result map must contain the zone‑offset key", result.containsKey(MapConversions.ZONE_OFFSET));
        assertEquals("Map value must be the ISO‑8601 id of the offset",
                offset.getId(),
                result.get(MapConversions.ZONE_OFFSET));
    }

    // ------------------------------------------------------------------------
    // toMap() – null source
    // ------------------------------------------------------------------------
    @Test
    public void testToMapNullSource() {
        thrown.expect(NullPointerException.class);
        ZoneOffsetConversions.toMap(null, DUMMY_CONVERTER);
    }

    // ------------------------------------------------------------------------
    // toMap() – invalid source type
    // ------------------------------------------------------------------------
    @Test
    public void testToMapInvalidSource() {
        thrown.expect(ClassCastException.class);
        ZoneOffsetConversions.toMap("not a ZoneOffset", DUMMY_CONVERTER);
    }

    // ------------------------------------------------------------------------
    // toZoneId() – normal behaviour
    // ------------------------------------------------------------------------
    @Test
    public void testToZoneIdNormal() {
        ZoneId zoneId = ZoneId.of("Europe/Paris");
        ZoneId result = ZoneOffsetConversions.toZoneId(zoneId, DUMMY_CONVERTER);
        assertSame("Method should return the same ZoneId instance", zoneId, result);
    }

    // ------------------------------------------------------------------------
    // toZoneId() – null source (should return null, no exception)
    // ------------------------------------------------------------------------
    @Test
    public void testToZoneIdNullSource() {
        ZoneId result = ZoneOffsetConversions.toZoneId(null, DUMMY_CONVERTER);
        assertNull("Null source must result in null", result);
    }

    // ------------------------------------------------------------------------
    // toZoneId() – invalid source type
    // ------------------------------------------------------------------------
    @Test
    public void testToZoneIdInvalidSource() {
        thrown.expect(ClassCastException.class);
        ZoneOffsetConversions.toZoneId("not a ZoneId", DUMMY_CONVERTER);
    }

    // ------------------------------------------------------------------------
    // toTimeZone() – UTC offset (special handling)
    // ------------------------------------------------------------------------
    @Test
    public void testToTimeZoneUtc() {
        ZoneOffset utc = ZoneOffset.UTC;
        TimeZone tz = ZoneOffsetConversions.toTimeZone(utc, DUMMY_CONVERTER);
        assertEquals("UTC must be converted to \"GMT\"", "GMT", tz.getID());
        assertEquals("Raw offset for UTC must be zero", 0, tz.getRawOffset());
    }

    // ------------------------------------------------------------------------
    // toTimeZone() – positive offset with minutes
    // ------------------------------------------------------------------------
    @Test
    public void testToTimeZonePositiveOffset() {
        ZoneOffset offset = ZoneOffset.ofHoursMinutes(2, 45); // +02:45
        TimeZone tz = ZoneOffsetConversions.toTimeZone(offset, DUMMY_CONVERTER);
        assertEquals("ID must include GMT prefix", "GMT+02:45", tz.getID());
        assertEquals("Raw offset must match the offset in milliseconds",
                offset.getTotalSeconds() * 1000L,
                tz.getRawOffset());
    }

    // ------------------------------------------------------------------------
    // toTimeZone() – negative offset with seconds
    // ------------------------------------------------------------------------
    @Test
    public void testToTimeZoneNegativeOffsetWithSeconds() {
        ZoneOffset offset = ZoneOffset.ofHoursMinutesSeconds(-3, -15, -30); // -03:15:30
        TimeZone tz = ZoneOffsetConversions.toTimeZone(offset, DUMMY_CONVERTER);
        assertEquals("ID must include GMT prefix", "GMT-03:15:30", tz.getID());
        assertEquals("Raw offset must match the offset in milliseconds",
                offset.getTotalSeconds() * 1000L,
                tz.getRawOffset());
    }

    // ------------------------------------------------------------------------
    // toTimeZone() – null source
    // ------------------------------------------------------------------------
    @Test
    public void testToTimeZoneNullSource() {
        thrown.expect(NullPointerException.class);
        ZoneOffsetConversions.toTimeZone(null, DUMMY_CONVERTER);
    }

    // ------------------------------------------------------------------------
    // toTimeZone() – invalid source type
    // ------------------------------------------------------------------------
    @Test
    public void testToTimeZoneInvalidSource() {
        thrown.expect(ClassCastException.class);
        ZoneOffsetConversions.toTimeZone("not a ZoneOffset", DUMMY_CONVERTER);
    }
}
