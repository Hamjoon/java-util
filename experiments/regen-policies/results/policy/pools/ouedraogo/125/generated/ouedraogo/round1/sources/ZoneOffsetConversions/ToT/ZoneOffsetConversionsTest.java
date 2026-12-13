package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.TimeZone;

import static com.cedarsoftware.util.convert.MapConversions.HOURS;
import static com.cedarsoftware.util.convert.MapConversions.MINUTES;
import static com.cedarsoftware.util.convert.MapConversions.SECONDS;
import static org.junit.Assert.*;

public class ZoneOffsetConversionsTest {

    /* -----------------------------------------------------------------------
     * Helper to create a minimal, non‑null Converter instance required by the
     * static methods.  The implementation of Converter is not exercised here,
     * therefore the default options are sufficient.
     * ----------------------------------------------------------------------- */
    private static final Converter DUMMY_CONVERTER = new Converter(new ConverterOptions());

    /* -----------------------------------------------------------------------
     * toMap() – typical positive offset without seconds.
     * ----------------------------------------------------------------------- */
    @Test
    public void testToMap_PositiveOffset_NoSeconds() {
        ZoneOffset offset = ZoneOffset.ofHoursMinutes(2, 30); // +02:30
        Map<String, Object> map = ZoneOffsetConversions.toMap(offset, DUMMY_CONVERTER);

        assertEquals(2, map.get(HOURS));
        assertEquals(30, map.get(MINUTES));
        assertFalse("SECONDS entry must be omitted when value is zero", map.containsKey(SECONDS));
        assertEquals(2, map.size()); // only HOURS & MINUTES
    }

    /* -----------------------------------------------------------------------
     * toMap() – zero offset (UTC).  Edge case: all fields zero, SECONDS omitted.
     * ----------------------------------------------------------------------- */
    @Test
    public void testToMap_ZeroOffset() {
        ZoneOffset offset = ZoneOffset.UTC;
        Map<String, Object> map = ZoneOffsetConversions.toMap(offset, DUMMY_CONVERTER);

        assertEquals(0, map.get(HOURS));
        assertEquals(0, map.get(MINUTES));
        assertFalse(map.containsKey(SECONDS));
        assertEquals(2, map.size());
    }

    /* -----------------------------------------------------------------------
     * toMap() – negative offset with non‑zero seconds.
     * The method uses integer division/remainder which yields a negative minutes
     * value when seconds are present.  The test documents the actual behaviour.
     * ----------------------------------------------------------------------- */
    @Test
    public void testToMap_NegativeOffset_WithSeconds() {
        // -05:15:20  → total seconds = -(5*3600 + 15*60 + 20) = -18320
        ZoneOffset offset = ZoneOffset.of("-05:15:20");
        Map<String, Object> map = ZoneOffsetConversions.toMap(offset, DUMMY_CONVERTER);

        // Expected values according to the algorithm in the source class
        assertEquals(-5, map.get(HOURS));
        // Java's % retains the sign of the dividend
        // -18320 % 3600 = -1520 → -1520 / 60 = -25
        assertEquals(-25, map.get(MINUTES));
        assertEquals(-20, map.get(SECONDS));
        assertEquals(3, map.size());
    }

    /* -----------------------------------------------------------------------
     * toMap() – null argument must raise NPE (the method casts without check).
     * ----------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testToMap_NullArgument() {
        ZoneOffsetConversions.toMap(null, DUMMY_CONVERTER);
    }

    /* -----------------------------------------------------------------------
     * toZoneId() – simply returns the supplied ZoneId instance.
     * ----------------------------------------------------------------------- */
    @Test
    public void testToZoneId_ReturnsSameInstance() {
        ZoneId zoneId = ZoneId.of("America/New_York");
        ZoneId result = ZoneOffsetConversions.toZoneId(zoneId, DUMMY_CONVERTER);
        assertSame("The method must return the exact same ZoneId instance", zoneId, result);
    }

    /* -----------------------------------------------------------------------
     * toZoneId() – null argument should throw NPE.
     * ----------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testToZoneId_NullArgument() {
        ZoneOffsetConversions.toZoneId(null, DUMMY_CONVERTER);
    }

    /* -----------------------------------------------------------------------
     * toTimeZone() – UTC should map to the literal "GMT".
     * ----------------------------------------------------------------------- */
    @Test
    public void testToTimeZone_Utc() {
        ZoneOffset offset = ZoneOffset.UTC;
        TimeZone tz = ZoneOffsetConversions.toTimeZone(offset, DUMMY_CONVERTER);
        assertEquals("GMT", tz.getID());
        assertEquals(0, tz.getRawOffset());
    }

    /* -----------------------------------------------------------------------
     * toTimeZone() – positive offset (+02:00) -> "GMT+02:00".
     * ----------------------------------------------------------------------- */
    @Test
    public void testToTimeZone_PositiveOffset() {
        ZoneOffset offset = ZoneOffset.ofHours(2); // +02:00
        TimeZone tz = ZoneOffsetConversions.toTimeZone(offset, DUMMY_CONVERTER);
        assertEquals("GMT+02:00", tz.getID());
        assertEquals(2 * 60 * 60 * 1000, tz.getRawOffset());
    }

    /* -----------------------------------------------------------------------
     * toTimeZone() – negative offset (-05:30) -> "GMT-05:30".
     * ----------------------------------------------------------------------- */
    @Test
    public void testToTimeZone_NegativeOffset() {
        ZoneOffset offset = ZoneOffset.of("-05:30");
        TimeZone tz = ZoneOffsetConversions.toTimeZone(offset, DUMMY_CONVERTER);
        assertEquals("GMT-05:30", tz.getID());
        assertEquals(-5 * 60 * 60 * 1000 - 30 * 60 * 1000, tz.getRawOffset());
    }

    /* -----------------------------------------------------------------------
     * toTimeZone() – null argument must raise NPE.
     * ----------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testToTimeZone_NullArgument() {
        ZoneOffsetConversions.toTimeZone(null, DUMMY_CONVERTER);
    }

    /* -----------------------------------------------------------------------
     * Additional sanity check: the Map returned by toMap() must be a CompactMap
     * preserving insertion order (as requested by the builder).
     * ----------------------------------------------------------------------- */
    @Test
    public void testToMap_ReturnsCompactMapWithInsertionOrder() {
        ZoneOffset offset = ZoneOffset.ofHoursMinutesSeconds(1, 2, 3);
        Map<String, Object> map = ZoneOffsetConversions.toMap(offset, DUMMY_CONVERTER);
        assertTrue("Result should be an instance of CompactMap", map instanceof CompactMap);
        // Verify insertion order: HOURS, MINUTES, SECONDS
        String[] expectedOrder = {HOURS, MINUTES, SECONDS};
        int idx = 0;
        for (String key : map.keySet()) {
            assertEquals("Insertion order must be preserved", expectedOrder[idx++], key);
        }
    }
}
