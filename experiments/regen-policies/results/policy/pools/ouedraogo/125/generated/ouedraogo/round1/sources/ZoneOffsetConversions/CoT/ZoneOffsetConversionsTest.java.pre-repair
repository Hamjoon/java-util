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

    // ------------------------------------------------------------------------
    // Helper – a dummy Converter instance (the methods under test do not use it)
    // ------------------------------------------------------------------------
    private static final Converter DUMMY_CONVERTER = new Converter(new ConverterOptions());

    // ------------------------------------------------------------------------
    // toMap() – basic functional tests
    // ------------------------------------------------------------------------

    @Test
    public void testToMap_UtcOffset_NoSecondsKey() {
        ZoneOffset utc = ZoneOffset.UTC; // +00:00
        Map<String, Object> map = ZoneOffsetConversions.toMap(utc, DUMMY_CONVERTER);

        assertEquals(0, map.get(HOURS));
        assertEquals(0, map.get(MINUTES));
        assertFalse("SECONDS key should be omitted when value is 0", map.containsKey(SECONDS));
    }

    @Test
    public void testToMap_PositiveOffset_NoSecondsKey() {
        ZoneOffset offset = ZoneOffset.ofHoursMinutes(5, 30); // +05:30
        Map<String, Object> map = ZoneOffsetConversions.toMap(offset, DUMMY_CONVERTER);

        assertEquals(5, map.get(HOURS));
        assertEquals(30, map.get(MINUTES));
        assertFalse("SECONDS key should be omitted when value is 0", map.containsKey(SECONDS));
    }

    @Test
    public void testToMap_WithSecondsKey() {
        ZoneOffset offset = ZoneOffset.ofHoursMinutesSeconds(2, 15, 45); // +02:15:45
        Map<String, Object> map = ZoneOffsetConversions.toMap(offset, DUMMY_CONVERTER);

        assertEquals(2, map.get(HOURS));
        assertEquals(15, map.get(MINUTES));
        assertEquals(45, map.get(SECONDS));
    }

    @Test
    public void testToMap_NegativeOffset_NoSecondsKey() {
        ZoneOffset offset = ZoneOffset.ofHours(-4); // -04:00
        Map<String, Object> map = ZoneOffsetConversions.toMap(offset, DUMMY_CONVERTER);

        assertEquals(-4, map.get(HOURS));
        assertEquals(0, map.get(MINUTES));
        assertFalse("SECONDS key should be omitted when value is 0", map.containsKey(SECONDS));
    }

    @Test(expected = NullPointerException.class)
    public void testToMap_NullFrom_ThrowsNPE() {
        ZoneOffsetConversions.toMap(null, DUMMY_CONVERTER);
    }

    // ------------------------------------------------------------------------
    // toZoneId() – basic functional tests
    // ------------------------------------------------------------------------

    @Test
    public void testToZoneId_ReturnsSameInstance() {
        ZoneOffset offset = ZoneOffset.ofHours(3);
        ZoneId result = ZoneOffsetConversions.toZoneId(offset, DUMMY_CONVERTER);
        assertSame("toZoneId should return the same ZoneId instance", offset, result);
    }

    @Test(expected = NullPointerException.class)
    public void testToZoneId_NullFrom_ThrowsNPE() {
        ZoneOffsetConversions.toZoneId(null, DUMMY_CONVERTER);
    }

    // ------------------------------------------------------------------------
    // toTimeZone() – basic functional tests and edge cases
    // ------------------------------------------------------------------------

    @Test
    public void testToTimeZone_Utc_ReturnsGMT() {
        TimeZone tz = ZoneOffsetConversions.toTimeZone(ZoneOffset.UTC, DUMMY_CONVERTER);
        assertEquals("GMT", tz.getID());
        assertEquals(0, tz.getRawOffset());
    }

    @Test
    public void testToTimeZone_PositiveOffset() {
        ZoneOffset offset = ZoneOffset.ofHours(2); // +02:00
        TimeZone tz = ZoneOffsetConversions.toTimeZone(offset, DUMMY_CONVERTER);
        assertEquals("GMT+02:00", tz.getID());
        assertEquals(2 * 60 * 60 * 1000, tz.getRawOffset());
    }

    @Test
    public void testToTimeZone_NegativeOffset() {
        ZoneOffset offset = ZoneOffset.ofHoursMinutes(-5, -30); // -05:30
        TimeZone tz = ZoneOffsetConversions.toTimeZone(offset, DUMMY_CONVERTER);
        assertEquals("GMT-05:30", tz.getID());
        assertEquals((-5 * 60 - 30) * 60 * 1000, tz.getRawOffset());
    }

    @Test
    public void testToTimeZone_WithSeconds() {
        ZoneOffset offset = ZoneOffset.ofHoursMinutesSeconds(1, 2, 3); // +01:02:03
        TimeZone tz = ZoneOffsetConversions.toTimeZone(offset, DUMMY_CONVERTER);
        assertEquals("GMT+01:02:03", tz.getID());
        int expectedMillis = (1 * 3600 + 2 * 60 + 3) * 1000;
        assertEquals(expectedMillis, tz.getRawOffset());
    }

    @Test(expected = NullPointerException.class)
    public void testToTimeZone_NullFrom_ThrowsNPE() {
        ZoneOffsetConversions.toTimeZone(null, DUMMY_CONVERTER);
    }

    // ------------------------------------------------------------------------
    // Additional edge‑case verification for toMap() – ensure map order is insertion
    // ------------------------------------------------------------------------
    @Test
    public void testToMap_InsertionOrderPreserved() {
        ZoneOffset offset = ZoneOffset.ofHoursMinutesSeconds(3, 4, 5);
        Map<String, Object> map = ZoneOffsetConversions.toMap(offset, DUMMY_CONVERTER);

        // CompactMap.builder().insertionOrder() guarantees iteration order:
        // HOURS, MINUTES, SECONDS (if present)
        String[] expectedKeys = {HOURS, MINUTES, SECONDS};
        int index = 0;
        for (String key : map.keySet()) {
            assertEquals("Key order should follow insertion order", expectedKeys[index++], key);
        }
        assertEquals("All expected keys should be present", expectedKeys.length, map.size());
    }
}
