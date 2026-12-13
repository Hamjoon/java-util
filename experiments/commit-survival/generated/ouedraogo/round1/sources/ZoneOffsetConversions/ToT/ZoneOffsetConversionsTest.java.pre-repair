package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ZoneOffsetConversionsTest {

    /** Helper to create a dummy Converter – the implementation is irrelevant for the current tests. */
    private static Converter dummyConverter() {
        return new Converter(new ConverterOptions());
    }

    /* -------------------------------------------------
     * Tests for ZoneOffsetConversions.toMap(...)
     * ------------------------------------------------- */

    @Test
    public void toMap_withPositiveOffsetIncludingSeconds() {
        // Offset +02:30:45  (2 hours, 30 minutes, 45 seconds)
        ZoneOffset offset = ZoneOffset.ofHoursMinutesSeconds(2, 30, 45);
        Map<String, Object> result = ZoneOffsetConversions.toMap(offset, dummyConverter());

        // Verify map type
        assertTrue(result instanceof CompactLinkedMap);

        // Expected values
        assertEquals(2, result.get(MapConversions.HOURS));
        assertEquals(30, result.get(MapConversions.MINUTES));
        assertEquals(45, result.get(MapConversions.SECONDS));

        // No extra keys
        assertThat(result.keySet(), containsInAnyOrder(
                MapConversions.HOURS,
                MapConversions.MINUTES,
                MapConversions.SECONDS));
    }

    @Test
    public void toMap_withPositiveOffsetWithoutSeconds() {
        // Offset +05:00:00  (5 hours, 0 minutes, 0 seconds)
        ZoneOffset offset = ZoneOffset.ofHours(5);
        Map<String, Object> result = ZoneOffsetConversions.toMap(offset, dummyConverter());

        // Seconds should be omitted when zero
        assertEquals(5, result.get(MapConversions.HOURS));
        assertEquals(0, result.get(MapConversions.MINUTES));
        assertFalse("SECONDS key must be absent when seconds are zero",
                result.containsKey(MapConversions.SECONDS));

        // Only HOURS and MINUTES present
        assertThat(result.keySet(), containsInAnyOrder(
                MapConversions.HOURS,
                MapConversions.MINUTES));
    }

    @Test
    public void toMap_withNegativeOffsetIncludingSeconds() {
        // Offset -03:15:20  (negative 3 hours, 15 minutes, 20 seconds)
        ZoneOffset offset = ZoneOffset.ofHoursMinutesSeconds(-3, -15, -20);
        Map<String, Object> result = ZoneOffsetConversions.toMap(offset, dummyConverter());

        // Expected values (the sign is retained for each component)
        assertEquals(-3, result.get(MapConversions.HOURS));
        assertEquals(-15, result.get(MapConversions.MINUTES));
        assertEquals(-20, result.get(MapConversions.SECONDS));

        assertThat(result.keySet(), containsInAnyOrder(
                MapConversions.HOURS,
                MapConversions.MINUTES,
                MapConversions.SECONDS));
    }

    @Test
    public void toMap_withZeroOffset() {
        // UTC offset (zero)
        ZoneOffset offset = ZoneOffset.UTC;
        Map<String, Object> result = ZoneOffsetConversions.toMap(offset, dummyConverter());

        assertEquals(0, result.get(MapConversions.HOURS));
        assertEquals(0, result.get(MapConversions.MINUTES));
        assertFalse("SECONDS key must be absent for zero total seconds",
                result.containsKey(MapConversions.SECONDS));

        assertThat(result.keySet(), containsInAnyOrder(
                MapConversions.HOURS,
                MapConversions.MINUTES));
    }

    @Test(expected = ClassCastException.class)
    public void toMap_withInvalidSourceObjectThrowsClassCastException() {
        // Pass an object that is not a ZoneOffset – the method casts without checking.
        Object notAnOffset = "not a ZoneOffset";
        ZoneOffsetConversions.toMap(notAnOffset, dummyConverter());
    }

    /* -------------------------------------------------
     * Tests for ZoneOffsetConversions.toZoneId(...)
     * ------------------------------------------------- */

    @Test
    public void toZoneId_returnsSameInstanceForZoneOffset() {
        ZoneOffset offset = ZoneOffset.ofHoursMinutesSeconds(1, 0, 0);
        ZoneId result = ZoneOffsetConversions.toZoneId(offset, dummyConverter());

        // The conversion should be identity – the same object is returned.
        assertSame(offset, result);
        assertTrue(result instanceof ZoneOffset);
    }

    @Test
    public void toZoneId_returnsSameInstanceForZoneId() {
        ZoneId zone = ZoneId.of("America/New_York");
        ZoneId result = ZoneOffsetConversions.toZoneId(zone, dummyConverter());

        assertSame(zone, result);
        assertEquals("America/New_York", result.getId());
    }

    @Test(expected = ClassCastException.class)
    public void toZoneId_withInvalidSourceObjectThrowsClassCastException() {
        // Pass an object that is not a ZoneId.
        Object notAZoneId = 12345;
        ZoneOffsetConversions.toZoneId(notAZoneId, dummyConverter());
    }
}
