package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.convert.ZoneOffsetConversions;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Map;

import static com.cedarsoftware.util.convert.MapConversions.HOURS;
import static com.cedarsoftware.util.convert.MapConversions.MINUTES;
import static com.cedarsoftware.util.convert.MapConversions.SECONDS;
import static org.junit.Assert.*;

public class ZoneOffsetConversionsTest {

    /** Helper to create a dummy Converter – the methods under test ignore it. */
    private static Converter dummyConverter() {
        return new Converter(new ConverterOptions());
    }

    @Test
    public void toMap_WithZeroOffset_ShouldContainHoursAndMinutesOnly() {
        ZoneOffset offset = ZoneOffset.UTC; // total seconds = 0
        Map<String, Object> map = ZoneOffsetConversions.toMap(offset, dummyConverter());

        assertTrue("Result should be a CompactLinkedMap", map instanceof CompactLinkedMap);
        assertEquals("Hours should be 0", 0, map.get(HOURS));
        assertEquals("Minutes should be 0", 0, map.get(MINUTES));
        assertFalse("Seconds entry must be absent when zero", map.containsKey(SECONDS));
        assertEquals("Map size should be exactly 2", 2, map.size());
    }

    @Test
    public void toMap_WithPositiveOffset_NoSeconds_ShouldOmitSecondsKey() {
        // +02:30 (2 hours, 30 minutes, 0 seconds)
        ZoneOffset offset = ZoneOffset.ofHoursMinutes(2, 30);
        Map<String, Object> map = ZoneOffsetConversions.toMap(offset, dummyConverter());

        assertEquals("Hours should be 2", 2, map.get(HOURS));
        assertEquals("Minutes should be 30", 30, map.get(MINUTES));
        assertFalse("Seconds entry must be absent when zero", map.containsKey(SECONDS));
        assertEquals("Map size should be exactly 2", 2, map.size());
    }

    @Test
    public void toMap_WithPositiveOffset_WithSeconds_ShouldIncludeSecondsKey() {
        // +01:02:03 (1 hour, 2 minutes, 3 seconds)
        ZoneOffset offset = ZoneOffset.ofHoursMinutesSeconds(1, 2, 3);
        Map<String, Object> map = ZoneOffsetConversions.toMap(offset, dummyConverter());

        assertEquals("Hours should be 1", 1, map.get(HOURS));
        assertEquals("Minutes should be 2", 2, map.get(MINUTES));
        assertTrue("Seconds entry must be present when non‑zero", map.containsKey(SECONDS));
        assertEquals("Seconds should be 3", 3, map.get(SECONDS));
        assertEquals("Map size should be exactly 3", 3, map.size());
    }

    @Test
    public void toMap_WithNegativeOffset_ShouldPreserveSignInHoursAndMinutes() {
        // -02:45 (negative two hours, forty‑five minutes, zero seconds)
        ZoneOffset offset = ZoneOffset.ofHoursMinutes(-2, -45);
        Map<String, Object> map = ZoneOffsetConversions.toMap(offset, dummyConverter());

        // Total seconds = -9900
        // Expected calculation per implementation:
        // hours = -9900 / 3600 = -2
        // minutes = (-9900 % 3600) / 60 = -45
        // seconds = -9900 % 60 = 0 (not stored)
        assertEquals("Hours should be -2", -2, map.get(HOURS));
        assertEquals("Minutes should be -45", -45, map.get(MINUTES));
        assertFalse("Seconds entry must be absent when zero", map.containsKey(SECONDS));
        assertEquals("Map size should be exactly 2", 2, map.size());
    }

    @Test
    public void toMap_WithNegativeOffset_WithSeconds_ShouldIncludeSecondsKeyAndPreserveSign() {
        // -01:02:03 (negative one hour, two minutes, three seconds)
        // Java does not have a direct factory for negative minutes/seconds,
        // so we build via total seconds.
        int totalSeconds = - (1 * 3600 + 2 * 60 + 3);
        ZoneOffset offset = ZoneOffset.ofTotalSeconds(totalSeconds);
        Map<String, Object> map = ZoneOffsetConversions.toMap(offset, dummyConverter());

        // Expected:
        // hours = totalSeconds / 3600 = -1
        // minutes = (totalSeconds % 3600) / 60 = -2
        // seconds = totalSeconds % 60 = -3
        assertEquals("Hours should be -1", -1, map.get(HOURS));
        assertEquals("Minutes should be -2", -2, map.get(MINUTES));
        assertTrue("Seconds entry must be present when non‑zero", map.containsKey(SECONDS));
        assertEquals("Seconds should be -3", -3, map.get(SECONDS));
        assertEquals("Map size should be exactly 3", 3, map.size());
    }

    @Test
    public void toZoneId_ShouldReturnSameInstanceAsInput() {
        ZoneOffset offset = ZoneOffset.ofHours(5);
        ZoneId result = ZoneOffsetConversions.toZoneId(offset, dummyConverter());

        assertSame("toZoneId should return exactly the same instance", offset, result);
        assertTrue("Result should be an instance of ZoneOffset", result instanceof ZoneOffset);
    }

    @Test
    public void toZoneId_WithDifferentZoneIdImplementation_ShouldCastAndReturn() {
        ZoneId zoneId = ZoneId.of("America/New_York");
        ZoneId result = ZoneOffsetConversions.toZoneId(zoneId, dummyConverter());

        assertSame("toZoneId should return the same ZoneId instance", zoneId, result);
    }

    @Test(expected = ClassCastException.class)
    public void toMap_WithInvalidSource_ShouldThrowClassCastException() {
        // Pass an object that is not a ZoneOffset – the method casts without checking.
        Object notAnOffset = "not a zone offset";
        ZoneOffsetConversions.toMap(notAnOffset, dummyConverter());
    }

    @Test(expected = ClassCastException.class)
    public void toZoneId_WithInvalidSource_ShouldThrowClassCastException() {
        // Pass an object that is not a ZoneId.
        Object notAZoneId = Integer.valueOf(42);
        ZoneOffsetConversions.toZoneId(notAZoneId, dummyConverter());
    }
}
