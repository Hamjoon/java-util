package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZoneOffsetConversions;
import com.cedarsoftware.util.CompactMap;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.TimeZone;

/**
 * Unit tests for {@link ZoneOffsetConversions}.
 *
 * The tests cover:
 * <ul>
 *   <li>Conversion of a {@link ZoneOffset} to a {@link Map} with the expected {@code HOURS},
 *       {@code MINUTES} and optional {@code SECONDS} entries.</li>
 *   <li>Identity conversion of a {@link ZoneId} (including {@link ZoneOffset}) via {@code toZoneId}.</li>
 *   <li>Creation of a {@link TimeZone} with the correct GMT‑style ID for UTC and for
 *       non‑UTC offsets, including offsets with seconds.</li>
 * </ul>
 *
 * A minimal {@link Converter} instance is supplied because the conversion methods require it,
 * but the implementation does not use the converter, so a simple instance created with default
 * {@link ConverterOptions} is sufficient.
 */
public class ZoneOffsetConversionsTest {

    // Helper to create a dummy Converter – the conversion methods do not rely on its behaviour.
    private static Converter dummyConverter() {
        return new Converter(new ConverterOptions());
    }

    // -------------------------------------------------------------------------
    // toMap tests
    // -------------------------------------------------------------------------

    @Test
    public void toMap_withWholeHourOffset_returnsHoursAndZeroMinutes() {
        ZoneOffset offset = ZoneOffset.ofHours(5); // +05:00
        Map<String, Object> result = ZoneOffsetConversions.toMap(offset, dummyConverter());

        // Expected entries
        assertEquals(Integer.valueOf(5), result.get(MapConversions.HOURS));
        assertEquals(Integer.valueOf(0), result.get(MapConversions.MINUTES));
        // No seconds entry because seconds == 0
        assertFalse(result.containsKey(MapConversions.SECONDS));
    }

    @Test
    public void toMap_withHourAndMinuteOffset_returnsHoursAndMinutes() {
        ZoneOffset offset = ZoneOffset.ofHoursMinutes( -3, 45); // -03:45
        Map<String, Object> result = ZoneOffsetConversions.toMap(offset, dummyConverter());

        assertEquals(Integer.valueOf(-3), result.get(MapConversions.HOURS));
        assertEquals(Integer.valueOf(45), result.get(MapConversions.MINUTES));
        assertFalse(result.containsKey(MapConversions.SECONDS));
    }

    @Test
    public void toMap_withSecondsComponent_includesSecondsKey() {
        ZoneOffset offset = ZoneOffset.ofHoursMinutesSeconds(2, 30, 15); // +02:30:15
        Map<String, Object> result = ZoneOffsetConversions.toMap(offset, dummyConverter());

        assertEquals(Integer.valueOf(2), result.get(MapConversions.HOURS));
        assertEquals(Integer.valueOf(30), result.get(MapConversions.MINUTES));
        assertEquals(Integer.valueOf(15), result.get(MapConversions.SECONDS));
    }

    @Test
    public void toMap_withNegativeSecondsComponent_includesSecondsKey() {
        ZoneOffset offset = ZoneOffset.ofHoursMinutesSeconds(-5, -30, -45); // -05:30:45 (negative seconds are normalised)
        // Java normalises the sign, but getTotalSeconds will be negative.
        Map<String, Object> result = ZoneOffsetConversions.toMap(offset, dummyConverter());

        // The total seconds are negative, so hours/minutes/seconds are negative or zero as appropriate.
        // For -05:30:45 the calculation yields hours = -5, minutes = -30, seconds = -45.
        assertEquals(Integer.valueOf(-5), result.get(MapConversions.HOURS));
        assertEquals(Integer.valueOf(-30), result.get(MapConversions.MINUTES));
        assertEquals(Integer.valueOf(-45), result.get(MapConversions.SECONDS));
    }

    @Test
    public void toMap_withZeroOffset_returnsAllZeroesAndNoSeconds() {
        ZoneOffset offset = ZoneOffset.UTC; // +00:00
        Map<String, Object> result = ZoneOffsetConversions.toMap(offset, dummyConverter());

        assertEquals(Integer.valueOf(0), result.get(MapConversions.HOURS));
        assertEquals(Integer.valueOf(0), result.get(MapConversions.MINUTES));
        assertFalse(result.containsKey(MapConversions.SECONDS));
    }

    // -------------------------------------------------------------------------
    // toZoneId tests
    // -------------------------------------------------------------------------

    @Test
    public void toZoneId_returnsSameInstance_forZoneOffset() {
        ZoneOffset offset = ZoneOffset.ofHours(2);
        ZoneId result = ZoneOffsetConversions.toZoneId(offset, dummyConverter());

        assertSame("The method should return the exact same ZoneId instance", offset, result);
    }

    @Test
    public void toZoneId_returnsSameInstance_forOtherZoneIdImplementation() {
        ZoneId zoneId = ZoneId.of("America/New_York");
        ZoneId result = ZoneOffsetConversions.toZoneId(zoneId, dummyConverter());

        assertSame("The method should return the exact same ZoneId instance", zoneId, result);
    }

    // -------------------------------------------------------------------------
    // toTimeZone tests
    // -------------------------------------------------------------------------

    @Test
    public void toTimeZone_utcOffset_returnsGMT() {
        ZoneOffset utc = ZoneOffset.UTC;
        TimeZone tz = ZoneOffsetConversions.toTimeZone(utc, dummyConverter());

        assertEquals("GMT", tz.getID());
    }

    @Test
    public void toTimeZone_positiveOffset_returnsGMTPlusId() {
        ZoneOffset offset = ZoneOffset.ofHoursMinutes(3, 30); // +03:30
        TimeZone tz = ZoneOffsetConversions.toTimeZone(offset, dummyConverter());

        assertEquals("GMT+03:30", tz.getID());
    }

    @Test
    public void toTimeZone_negativeOffset_returnsGMTMinusId() {
        ZoneOffset offset = ZoneOffset.ofHoursMinutes(-4, -15); // -04:15
        TimeZone tz = ZoneOffsetConversions.toTimeZone(offset, dummyConverter());

        assertEquals("GMT-04:15", tz.getID());
    }

    @Test
    public void toTimeZone_offsetWithSeconds_returnsFullId() {
        ZoneOffset offset = ZoneOffset.ofHoursMinutesSeconds(5, 45, 20); // +05:45:20
        TimeZone tz = ZoneOffsetConversions.toTimeZone(offset, dummyConverter());

        assertEquals("GMT+05:45:20", tz.getID());
    }

    @Test
    public void toTimeZone_offsetEqualsUtcButNotSameInstance_returnsGMT() {
        // Create a new ZoneOffset that is equal to UTC but not the same instance
        ZoneOffset offset = ZoneOffset.ofTotalSeconds(0);
        assertNotSame(ZoneOffset.UTC, offset);
        assertTrue(offset.equals(ZoneOffset.UTC));

        TimeZone tz = ZoneOffsetConversions.toTimeZone(offset, dummyConverter());
        assertEquals("GMT", tz.getID());
    }

    // -------------------------------------------------------------------------
    // Additional sanity checks for the Map implementation used by toMap
    // -------------------------------------------------------------------------

    @Test
    public void toMap_usesInsertionOrderBuilder() {
        // The underlying builder is requested with insertionOrder(); we verify that the
        // resulting map preserves the order of insertion for the known keys.
        ZoneOffset offset = ZoneOffset.ofHoursMinutesSeconds(1, 2, 3);
        Map<String, Object> map = ZoneOffsetConversions.toMap(offset, dummyConverter());

        // The expected iteration order is HOURS, MINUTES, SECONDS.
        // CompactMap implements java.util.Map, so we can inspect entrySet order.
        String[] expectedOrder = {MapConversions.HOURS, MapConversions.MINUTES, MapConversions.SECONDS};
        int index = 0;
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            assertEquals("Key order should follow insertion order", expectedOrder[index], entry.getKey());
            index++;
        }
        assertEquals("All expected keys should have been iterated", expectedOrder.length, index);
    }
}
