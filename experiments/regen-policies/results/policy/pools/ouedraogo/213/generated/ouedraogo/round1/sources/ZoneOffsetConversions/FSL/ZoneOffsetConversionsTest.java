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

    /** Helper to create a dummy Converter – the conversion methods under test never use it. */
    private static Converter dummyConverter() {
        // Converter has a constructor that takes ConverterOptions; we can safely pass a new instance.
        return new Converter(new ConverterOptions());
    }

    /* --------------------------------------------------------------
     * Tests for toMap(Object, Converter)
     * -------------------------------------------------------------- */
    @Test
    public void toMap_WithUtcOffset_ProducesZId() {
        ZoneOffset utc = ZoneOffset.UTC;
        Map<String, Object> result = ZoneOffsetConversions.toMap(utc, dummyConverter());

        assertNotNull("Result map must not be null", result);
        assertEquals("Map should contain exactly one entry", 1, result.size());
        assertTrue("Map must contain the ZONE_OFFSET key", result.containsKey(ZONE_OFFSET));
        assertEquals("UTC offset should be represented by 'Z'", "Z", result.get(ZONE_OFFSET));
    }

    @Test
    public void toMap_WithPositiveHourMinuteOffset_ProducesCorrectId() {
        ZoneOffset offset = ZoneOffset.ofHoursMinutes(5, 30); // +05:30
        Map<String, Object> result = ZoneOffsetConversions.toMap(offset, dummyConverter());

        assertEquals("+05:30", result.get(ZONE_OFFSET));
    }

    @Test
    public void toMap_WithNegativeHourMinuteSecondOffset_ProducesCorrectId() {
        ZoneOffset offset = ZoneOffset.ofHoursMinutesSeconds(-2, -15, -45); // -02:15:45
        Map<String, Object> result = ZoneOffsetConversions.toMap(offset, dummyConverter());

        assertEquals("-02:15:45", result.get(ZONE_OFFSET));
    }

    @Test
    public void toMap_WithZeroHourNonZeroMinute_ProducesCorrectId() {
        ZoneOffset offset = ZoneOffset.ofHoursMinutes(0, 45); // +00:45
        Map<String, Object> result = ZoneOffsetConversions.toMap(offset, dummyConverter());

        assertEquals("+00:45", result.get(ZONE_OFFSET));
    }

    /* --------------------------------------------------------------
     * Tests for toZoneId(Object, Converter)
     * -------------------------------------------------------------- */
    @Test
    public void toZoneId_ReturnsSameInstance_ForStandardZoneId() {
        ZoneId zoneId = ZoneId.of("America/New_York");
        ZoneId result = ZoneOffsetConversions.toZoneId(zoneId, dummyConverter());

        // The method simply casts; the returned reference must be the same object.
        assertSame("Returned ZoneId should be the same instance supplied", zoneId, result);
    }

    @Test
    public void toZoneId_ReturnsSameInstance_ForOffsetBasedZoneId() {
        ZoneId offsetBased = ZoneOffset.ofHoursMinutes(-4, 0); // -04:00
        ZoneId result = ZoneOffsetConversions.toZoneId(offsetBased, dummyConverter());

        assertSame(offsetBased, result);
    }

    /* --------------------------------------------------------------
     * Tests for toTimeZone(Object, Converter)
     * -------------------------------------------------------------- */
    @Test
    public void toTimeZone_UtcOffset_ReturnsGmtTimeZone() {
        ZoneOffset utc = ZoneOffset.UTC;
        TimeZone tz = ZoneOffsetConversions.toTimeZone(utc, dummyConverter());

        assertEquals("GMT", tz.getID());
        assertEquals(0, tz.getRawOffset());
    }

    @Test
    public void toTimeZone_PositiveOffset_ReturnsCorrectGmtId() {
        ZoneOffset offset = ZoneOffset.ofHoursMinutes(2, 0); // +02:00
        TimeZone tz = ZoneOffsetConversions.toTimeZone(offset, dummyConverter());

        assertEquals("GMT+02:00", tz.getID());
        assertEquals(offset.getTotalSeconds() * 1000L, tz.getRawOffset());
    }

    @Test
    public void toTimeZone_NegativeOffset_ReturnsCorrectGmtId() {
        ZoneOffset offset = ZoneOffset.ofHoursMinutes(-5, -30); // -05:30
        TimeZone tz = ZoneOffsetConversions.toTimeZone(offset, dummyConverter());

        assertEquals("GMT-05:30", tz.getID());
        assertEquals(offset.getTotalSeconds() * 1000L, tz.getRawOffset());
    }

    @Test
    public void toTimeZone_WithSecondsComponent_ReturnsExactGmtId() {
        ZoneOffset offset = ZoneOffset.ofHoursMinutesSeconds(1, 2, 3); // +01:02:03
        TimeZone tz = ZoneOffsetConversions.toTimeZone(offset, dummyConverter());

        assertEquals("GMT+01:02:03", tz.getID());
        assertEquals(offset.getTotalSeconds() * 1000L, tz.getRawOffset());
    }

    @Test
    public void toTimeZone_ZeroHourNonZeroMinute_ReturnsGmtWithMinute() {
        ZoneOffset offset = ZoneOffset.ofHoursMinutes(0, 45); // +00:45
        TimeZone tz = ZoneOffsetConversions.toTimeZone(offset, dummyConverter());

        assertEquals("GMT+00:45", tz.getID());
        assertEquals(offset.getTotalSeconds() * 1000L, tz.getRawOffset());
    }
}
