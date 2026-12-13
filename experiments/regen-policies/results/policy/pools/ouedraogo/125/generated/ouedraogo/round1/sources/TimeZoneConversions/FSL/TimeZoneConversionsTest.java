package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import com.cedarsoftware.util.convert.TimeZoneConversions;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class TimeZoneConversionsTest {

    /** Helper to create a dummy Converter – the conversion methods do not use it. */
    private static Converter dummyConverter() {
        // Converter requires a ConverterOptions instance; use the default constructor.
        return new Converter(new ConverterOptions());
    }

    @Test
    public void toString_returnsTimeZoneId() {
        TimeZone tz = TimeZone.getTimeZone("America/Los_Angeles");
        String result = TimeZoneConversions.toString(tz, dummyConverter());
        assertEquals("America/Los_Angeles", result);
    }

    @Test
    public void toString_withGmtId() {
        TimeZone tz = TimeZone.getTimeZone("GMT");
        assertEquals("GMT", TimeZoneConversions.toString(tz, dummyConverter()));
    }

    @Test
    public void toZoneId_returnsCorrespondingZoneId() {
        TimeZone tz = TimeZone.getTimeZone("Europe/Paris");
        ZoneId zoneId = TimeZoneConversions.toZoneId(tz, dummyConverter());
        assertEquals(ZoneId.of("Europe/Paris"), zoneId);
    }

    @Test
    public void toZoneId_withFixedOffset() {
        // GMT+02:00 is a fixed‑offset zone; ZoneId should be the same offset.
        TimeZone tz = TimeZone.getTimeZone("GMT+02:00");
        ZoneId zoneId = TimeZoneConversions.toZoneId(tz, dummyConverter());
        assertEquals(ZoneId.ofOffset("GMT", ZoneOffset.ofHours(2)), zoneId);
    }

    @Test
    public void toMap_containsSingleEntryWithZoneKey() {
        TimeZone tz = TimeZone.getTimeZone("Asia/Tokyo");
        Map<String, Object> map = TimeZoneConversions.toMap(tz, dummyConverter());

        // Verify that the map is a CompactMap (implementation detail not required)
        assertTrue(map instanceof CompactMap);

        // The map should contain exactly one entry: key = MapConversions.ZONE, value = tz ID
        assertEquals(1, map.size());
        assertTrue(map.containsKey(MapConversions.ZONE));
        assertEquals("Asia/Tokyo", map.get(MapConversions.ZONE));
    }

    @Test
    public void toMap_withUnknownIdFallsBackToGMT() {
        // TimeZone.getTimeZone returns GMT for unknown IDs
        TimeZone tz = TimeZone.getTimeZone("non‑existent‑zone");
        Map<String, Object> map = TimeZoneConversions.toMap(tz, dummyConverter());

        assertEquals(1, map.size());
        assertEquals("GMT", map.get(MapConversions.ZONE));
    }

    @Test
    public void toZoneOffset_zeroOffset() {
        TimeZone tz = TimeZone.getTimeZone("GMT");
        ZoneOffset offset = TimeZoneConversions.toZoneOffset(tz, dummyConverter());
        assertEquals(ZoneOffset.UTC, offset);
    }

    @Test
    public void toZoneOffset_positiveHourAndMinute() {
        // GMT+05:30 => 5 * 3600 + 30 * 60 = 19800 seconds
        TimeZone tz = TimeZone.getTimeZone("GMT+05:30");
        ZoneOffset offset = TimeZoneConversions.toZoneOffset(tz, dummyConverter());
        assertEquals(ZoneOffset.ofHoursMinutes(5, 30), offset);
    }

    @Test
    public void toZoneOffset_negativeWholeHours() {
        // GMT-04:00 => -4 * 3600 = -14400 seconds
        TimeZone tz = TimeZone.getTimeZone("GMT-04:00");
        ZoneOffset offset = TimeZoneConversions.toZoneOffset(tz, dummyConverter());
        assertEquals(ZoneOffset.ofHours(-4), offset);
    }

    @Test
    public void toZoneOffset_withRegionId() {
        // America/New_York is UTC‑5 standard time (ignoring DST)
        TimeZone tz = TimeZone.getTimeZone("America/New_York");
        ZoneOffset offset = TimeZoneConversions.toZoneOffset(tz, dummyConverter());

        // The raw offset for New York is -5 hours = -18000 seconds
        assertEquals(ZoneOffset.ofHours(-5), offset);
    }

    @Test
    public void toZoneOffset_extremePositiveOffset() {
        // GMT+14:00 is the maximum positive offset used by some Pacific islands
        TimeZone tz = TimeZone.getTimeZone("GMT+14:00");
        ZoneOffset offset = TimeZoneConversions.toZoneOffset(tz, dummyConverter());
        assertEquals(ZoneOffset.ofHours(14), offset);
    }

    @Test
    public void toZoneOffset_extremeNegativeOffset() {
        // GMT-12:00 is the maximum negative offset
        TimeZone tz = TimeZone.getTimeZone("GMT-12:00");
        ZoneOffset offset = TimeZoneConversions.toZoneOffset(tz, dummyConverter());
        assertEquals(ZoneOffset.ofHours(-12), offset);
    }

    // -----------------------------------------------------------------------
    // Defensive tests – ensure that passing a null TimeZone results in NPE,
    // because the implementation casts without a null‑check.
    // -----------------------------------------------------------------------
    @Test(expected = NullPointerException.class)
    public void toString_nullArgument_throwsNPE() {
        TimeZoneConversions.toString(null, dummyConverter());
    }

    @Test(expected = NullPointerException.class)
    public void toZoneId_nullArgument_throwsNPE() {
        TimeZoneConversions.toZoneId(null, dummyConverter());
    }

    @Test(expected = NullPointerException.class)
    public void toMap_nullArgument_throwsNPE() {
        TimeZoneConversions.toMap(null, dummyConverter());
    }

    @Test(expected = NullPointerException.class)
    public void toZoneOffset_nullArgument_throwsNPE() {
        TimeZoneConversions.toZoneOffset(null, dummyConverter());
    }
}
